const GREETINGS = {
  bn: "Hello, welcome to Jaal Bol. Tap the microphone to ask about sea safety, fish prices, or earnings.",
  ml: "Hello, welcome to Jaal Bol. Tap the microphone to ask about sea safety, fish prices, or earnings.",
  kn: "Hello, welcome to Jaal Bol. Tap the microphone to ask about sea safety, fish prices, or earnings.",
  ta: "Hello, welcome to Jaal Bol. Tap the microphone to ask about sea safety, fish prices, or earnings.",
  en: "Welcome to Jaal Bol. Tap the microphone button to check sea safety, fish prices, or log your catch."
};

const STORAGE_KEYS = {
  lang: "jaal_bol_lang",
  onboarded: "jaal_bol_onboarded",
  overviewCache: "jaal_bol_overview_cache",
  entriesCache: "jaal_bol_entries_cache"
};

const state = {
  lang: localStorage.getItem(STORAGE_KEYS.lang) || new URLSearchParams(window.location.search).get("lang") || "bn",
  onboarded: localStorage.getItem(STORAGE_KEYS.onboarded) === "true" || new URLSearchParams(window.location.search).get("lang") === "en",
  module: "HOME",
  offline: !navigator.onLine,
  simulatedOffline: false,
  overview: null,
  entriesData: { entries: [], total_earnings_inr: 0, pending_sync_count: 0 },
  activeCard: null,
  pendingCatch: null,
  isListening: false,
  recognition: null
};

const el = {
  onboardingView: document.getElementById("onboarding-view"),
  appView: document.getElementById("app-view"),
  onboardingLangList: document.getElementById("onboarding-lang-list"),
  onboardingEnBtn: document.getElementById("onboarding-en-btn"),
  backBtn: document.getElementById("back-btn"),
  headerTitle: document.getElementById("header-title"),
  offlineToggle: document.getElementById("offline-toggle"),
  langChip: document.getElementById("lang-chip"),
  responseSlot: document.getElementById("response-slot"),
  moduleSlot: document.getElementById("module-slot"),
  integrationFooter: document.getElementById("integration-footer"),
  voiceStatus: document.getElementById("voice-status"),
  micBtn: document.getElementById("mic-btn"),
  langModal: document.getElementById("lang-modal"),
  modalLangList: document.getElementById("modal-lang-list"),
  closeLangModal: document.getElementById("close-lang-modal")
};

function escapeHtml(text) {
  return String(text);
}
function isEffectivelyOffline() { return state.simulatedOffline || !navigator.onLine; }
function getSelectedLangObj() {
  return (state.overview?.languages || []).find((l) => l.code === state.lang) || {
    code: state.lang, locale_tag: `${state.lang}-IN`, native_name: state.lang.toUpperCase(), english_name: "Selected"
  };
}

function speakText(text) {
  if (!text || !("speechSynthesis" in window)) return;
  try {
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(text);
    utter.lang = getSelectedLangObj().locale_tag || "en-IN";
    utter.rate = 0.95;
    window.speechSynthesis.speak(utter);
  } catch (_) {}
}

async function fetchOverview() {
  try {
    const res = await fetch(`/api/overview?lang=${encodeURIComponent(state.lang)}`);
    if (res.ok) {
      state.overview = await res.json();
      localStorage.setItem(STORAGE_KEYS.overviewCache, JSON.stringify(state.overview));
      return;
    }
  } catch (_) {}
  const cached = localStorage.getItem(STORAGE_KEYS.overviewCache);
  if (cached) state.overview = JSON.parse(cached);
}

async function fetchEntries() {
  try {
    const res = await fetch("/api/entries");
    if (res.ok) {
      state.entriesData = await res.json();
      localStorage.setItem(STORAGE_KEYS.entriesCache, JSON.stringify(state.entriesData));
      return;
    }
  } catch (_) {}
  const cached = localStorage.getItem(STORAGE_KEYS.entriesCache);
  if (cached) state.entriesData = JSON.parse(cached);
}

function selectLanguage(langCode, fromOnboarding = false) {
  state.lang = langCode; state.onboarded = true;
  localStorage.setItem(STORAGE_KEYS.lang, langCode);
  localStorage.setItem(STORAGE_KEYS.onboarded, "true");
  el.langModal.classList.add("hidden");
  fetchOverview().then(() => {
    if (fromOnboarding) {
      const greeting = GREETINGS[langCode] || GREETINGS.en;
      state.activeCard = { type: "INFO", title: `Jaal Bol - ${getSelectedLangObj().native_name}`, body: greeting, is_warning: false };
      speakText(greeting);
    }
    render();
  });
}

async function handleVoiceTranscript(transcript) {
  el.voiceStatus.textContent = `Heard: "${transcript}"`;
  try {
    const res = await fetch("/api/voice/query", {
      method: "POST", headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ transcript, lang: state.lang, awaiting_confirmation: state.pendingCatch !== null })
    });
    if (!res.ok) throw new Error("Voice endpoint error");
    const data = await res.json();
    if (data.intent === "CONFIRM_YES" && state.pendingCatch) { await confirmPendingCatch(); return; }
    if (data.intent === "CONFIRM_NO" && state.pendingCatch) { cancelPendingCatch(); return; }
    if (data.intent === "SEA_SAFETY") state.module = "SAFETY";
    if (data.intent === "FISH_PRICE") state.module = "PRICES";
    if (data.intent === "LOG_CATCH") state.module = "EARNINGS";
    state.activeCard = data.card;
    state.pendingCatch = data.card?.type === "CATCH_CONFIRM" ? data.card.draft : null;
    if (data.spoken_message) speakText(data.spoken_message);
    render();
  } catch (_) {
    state.activeCard = { type: "INFO", title: "Offline voice fallback", body: "Could not reach the local parser. Cached harbour data remains visible below.", is_warning: true };
    render();
  }
}

async function confirmPendingCatch() {
  if (!state.pendingCatch) return;
  const draft = state.pendingCatch, offline = isEffectivelyOffline(), payload = { ...draft, is_synced: !offline };
  try {
    const res = await fetch("/api/entries", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(payload) });
    if (res.ok) await fetchEntries();
  } catch (_) {
    const entry = { id: Date.now(), ...payload, created_at_ms: Date.now(), is_synced: false };
    state.entriesData.entries.unshift(entry);
    state.entriesData.total_earnings_inr += entry.total_inr;
    state.entriesData.pending_sync_count += 1;
    localStorage.setItem(STORAGE_KEYS.entriesCache, JSON.stringify(state.entriesData));
  }
  const msg = offline ? `Saved Rs ${draft.total_inr} offline. It will sync when network returns.` : `Saved Rs ${draft.total_inr} to your daily earnings.`;
  state.pendingCatch = null;
  state.activeCard = { type: "INFO", title: offline ? "Saved Offline (Pending Sync)" : "Catch Saved", body: msg, is_warning: false };
  speakText(msg); render();
}

function cancelPendingCatch() {
  state.pendingCatch = null;
  state.activeCard = { type: "INFO", title: "Cancelled", body: "Entry was not saved. Tap the mic to speak again.", is_warning: false };
  render();
}

async function syncPendingEntries() {
  if (isEffectivelyOffline()) {
    state.activeCard = { type: "INFO", title: "Offline Mode", body: "Signal unavailable. Your catch records remain safely stored on this device.", is_warning: true };
    render(); return;
  }
  await fetch("/api/entries/sync", { method: "POST" }); await fetchEntries();
  state.activeCard = { type: "INFO", title: "Sync Complete", body: "All offline catch records are now synced.", is_warning: false };
  render();
}

async function deleteEntry(id) { await fetch(`/api/entries/${id}`, { method: "DELETE" }); await fetchEntries(); render(); }

function toggleMicrophone() {
  const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
  if (!SpeechRec) {
    state.activeCard = { type: "INFO", title: "Browser speech input unavailable", body: "Use Chrome, Edge or Android Chrome for live speech. Tap a sample phrase below to demonstrate the same voice flow.", is_warning: true };
    render(); return;
  }
  if (state.isListening && state.recognition) { state.recognition.stop(); state.isListening = false; renderVoiceDock(); return; }
  window.speechSynthesis?.cancel();
  const recognition = new SpeechRec();
  recognition.lang = getSelectedLangObj().locale_tag || "en-IN";
  recognition.interimResults = true; recognition.maxAlternatives = 1;
  state.recognition = recognition; state.isListening = true;
  el.voiceStatus.textContent = `Listening in ${getSelectedLangObj().native_name}...`; renderVoiceDock();
  let finalTranscript = "", receivedResult = false;
  recognition.onresult = (event) => {
    receivedResult = true; let interim = "";
    for (let i = event.resultIndex; i < event.results.length; i++) {
      const part = event.results[i][0].transcript;
      if (event.results[i].isFinal) finalTranscript += part; else interim += part;
    }
    el.voiceStatus.textContent = interim ? `"${interim}"` : el.voiceStatus.textContent;
  };
  recognition.onerror = (event) => {
    state.isListening = false; renderVoiceDock();
    const msg = event.error === "not-allowed" ? "Microphone permission was denied. Allow mic access and try again."
      : event.error === "language-not-supported" ? `This device has no speech recognition for ${getSelectedLangObj().english_name}. Select a supported language or try a sample phrase.`
      : event.error === "network" ? "This browser needs a network connection for speech recognition. Reconnect and try again."
      : "Could not hear clearly over noise. Move closer to the phone, speak one short sentence, and repeat.";
    state.activeCard = { type: "INFO", title: "Voice input", body: msg, is_warning: true }; render();
  };
  recognition.onend = () => {
    state.isListening = false; renderVoiceDock();
    if (finalTranscript.trim()) handleVoiceTranscript(finalTranscript.trim());
    else if (!receivedResult) {
      state.activeCard = { type: "INFO", title: "No speech detected", body: "Move closer to the microphone, reduce background noise if possible, and try again.", is_warning: true };
      render();
    }
  };
  try { recognition.start(); } catch (_) { state.isListening = false; renderVoiceDock(); }
}

function safetyBadgeClass(level) {
  if (level === "SAFE") return "badge-safe";
  if (level === "CAUTION") return "badge-caution";
  if (level === "DO_NOT_SAIL") return "badge-danger";
  return "badge-unavailable";
}
function safetyLabel(level) {
  if (level === "SAFE") return "SAFE TO SAIL";
  if (level === "CAUTION") return "CAUTION";
  if (level === "DO_NOT_SAIL") return "DO NOT SAIL";
  return "DATA UNAVAILABLE";
}

function renderOnboarding() {
  const langs = (state.overview?.languages || []).filter((l) => l.code !== "en");
  el.onboardingLangList.innerHTML = langs.map((l) => `
    <button class="lang-card" type="button" data-lang="${l.code}">
      <div><span class="lang-native">${l.native_name}</span><span class="lang-meta">${l.english_name} - ${l.region_hint}</span></div><span style="font-size:20px;">ÃƒÆ’Ã‚Â°Ãƒâ€¦Ã‚Â¸ÃƒÂ¢Ã¢â€šÂ¬Ã‚ÂÃƒâ€¦Ã‚Â </span>
    </button>`).join("");
  el.onboardingLangList.querySelectorAll("[data-lang]").forEach((btn) => btn.addEventListener("click", () => selectLanguage(btn.dataset.lang, true)));
}

function renderResponseCard() {
  const card = state.activeCard;
  if (!card) { el.responseSlot.innerHTML = ""; return; }
  if (card.type === "SAFETY") {
    const level = card.safety_level || "UNAVAILABLE";
    const tone = level === "SAFE" ? "response-safe" : level === "CAUTION" ? "response-caution" : level === "DO_NOT_SAIL" ? "response-danger" : "response-unavailable";
    const w = card.weather;
    el.responseSlot.innerHTML = `
      <div class="card response-card ${tone}">
        <div class="response-head"><span class="badge ${safetyBadgeClass(level)}">${safetyLabel(level)}</span><button id="replay-btn" class="icon-btn" type="button" title="Replay">Audio</button></div>
        <strong style="font-size:20px;">${w ? w.harbour_name : card.harbour_name}</strong>
        ${w ? `<div class="metrics-row"><div class="metric-box"><span>Wind</span><strong>${w.wind_speed_kmh} km/h</strong></div><div class="metric-box"><span>Waves</span><strong>${w.wave_height_m} m</strong></div><div class="metric-box"><span>Rain</span><strong>${w.rainfall_mm} mm</strong></div></div><div style="font-size:13px;">${w.warning_note} - ${w.updated_at}<br><strong>Sample bulletin only - not live official weather.</strong></div>` : `<p>${card.spoken_message}</p>`}
      </div>`;
  } else if (card.type === "PRICE") {
    const comp = card.comparison, p = comp.primary_quote, n = comp.best_nearby_quote;
    const nBetter = n && p && n.price_per_kg > p.price_per_kg;
    el.responseSlot.innerHTML = `
      <div class="card response-card response-ocean"><div class="response-head"><strong style="font-size:20px;color:#0B3C5D;">${comp.fish_name}</strong><button id="replay-btn" class="icon-btn" type="button" title="Replay">Audio</button></div>
      ${p ? `<div class="price-grid"><div class="price-tile ${!nBetter ? "best" : ""}"><div style="font-size:13px;font-weight:600;">${p.harbour_name}</div><div class="big-number">Rs ${p.price_per_kg}/kg</div><div style="font-size:11px;color:#475569;">${p.updated_at} - sample</div></div>${n ? `<div class="price-tile ${nBetter ? "best" : ""}"><div style="font-size:13px;font-weight:600;">${n.harbour_name}</div><div class="big-number">Rs ${n.price_per_kg}/kg</div><div style="font-size:11px;color:#475569;">${n.updated_at} - sample</div></div>` : ""}</div>` : ""}
      <div style="font-size:14px;color:#334155;">${card.spoken_message}</div><div style="margin-top:8px;font-size:12px;color:#475569;"><strong>Sample market data - not a live feed.</strong></div></div>`;
  } else if (card.type === "CATCH_CONFIRM") {
    const d = card.draft;
    el.responseSlot.innerHTML = `
      <div class="card response-card response-ocean"><div class="response-head"><strong style="color:#0B3C5D;">Confirm Catch Entry</strong><button id="replay-btn" class="icon-btn" type="button" title="Replay">Audio</button></div>
      <div class="big-number">Rs ${d.total_inr}</div><div>${d.quantity_kg} kg ${d.fish_name} x Rs ${d.price_per_kg}/kg - ${d.harbour_name}</div>
      <div class="btn-row"><button id="cancel-catch-btn" class="btn" type="button">Cancel</button><button id="confirm-catch-btn" class="btn btn-primary" type="button">Save</button></div></div>`;
    document.getElementById("confirm-catch-btn")?.addEventListener("click", confirmPendingCatch);
    document.getElementById("cancel-catch-btn")?.addEventListener("click", cancelPendingCatch);
  } else {
    el.responseSlot.innerHTML = `<div class="card response-card ${card.is_warning ? "response-caution" : "response-ocean"}"><div class="response-head"><strong>${escapeHtml(card.title)}</strong><button id="dismiss-card-btn" class="icon-btn" type="button">ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Â</button></div><div style="font-size:14px;white-space:pre-line;">${escapeHtml(card.body)}</div></div>`;
    document.getElementById("dismiss-card-btn")?.addEventListener("click", () => { state.activeCard = null; render(); });
  }
  document.getElementById("replay-btn")?.addEventListener("click", () => speakText(card.spoken_message || card.body || ""));
}

function renderExamples(title, phrases) {
  return `<div class="examples-box"><div class="examples-label">${title}</div>${phrases.map((phrase) => `<button class="example-pill" type="button" data-phrase="${phrase.replace(/"/g, "&quot;")}"><span>"${phrase}"</span><span>Audio</span></button>`).join("")}</div>`;
}

function renderModuleBody() {
  const ov = state.overview;
  if (!ov) { el.moduleSlot.innerHTML = `<div class="card">Loading coastal data...</div>`; return; }
  if (state.module === "HOME") {
    const defWeather = ov.default_weather, safetyLvl = defWeather ? defWeather.safety_level : "UNAVAILABLE";
    const defPrice = ov.default_price?.primary_quote, total = state.entriesData.total_earnings_inr || 0, pending = state.entriesData.pending_sync_count || 0;
    el.moduleSlot.innerHTML = `
      <button class="card module-card" type="button" data-nav="SAFETY"><div class="module-icon">SEA</div><div class="module-body"><div class="module-title">Sea & Weather Safety</div><div class="module-sub">${ov.default_harbour_name} - ask about sea conditions</div><span class="badge ${safetyBadgeClass(safetyLvl)}">${safetyLabel(safetyLvl)}</span></div><span>Open</span></button>
      <button class="card module-card" type="button" data-nav="PRICES"><div class="module-icon">FISH</div><div class="module-body"><div class="module-title">Daily Fish Prices</div><div class="module-sub">Compare rates across nearby harbours</div><span class="badge badge-ocean">${defPrice ? `Rs ${defPrice.price_per_kg}/kg` : "Check rates"}</span></div><span>Open</span></button>
      <button class="card module-card" type="button" data-nav="EARNINGS"><div class="module-icon">LOG</div><div class="module-body"><div class="module-title">Catch & Earnings</div><div class="module-sub">Speak your catch to log daily total</div><span class="badge badge-ocean">Rs ${total}${pending > 0 ? ` - ${pending} offline` : ""}</span></div><span>Open</span></button>
      ${renderExamples("Try saying (or tap to demonstrate)", ["Aaj Malpe-te samudra kemon?", "Aaj Digha-y ilish-er dam koto?", "Aaj Hilsa ka market price koto?", "I caught 20 kg of Hilsa and sold it for 600 rupees per kg"])}
    `;
    el.moduleSlot.querySelectorAll("[data-nav]").forEach((btn) => btn.addEventListener("click", () => { state.module = btn.dataset.nav; render(); }));
  } else if (state.module === "SAFETY") {
    el.moduleSlot.innerHTML = `${renderExamples("Ask about any harbour", ["How is the sea today near Malpe?", "Aaj Digha-y samudra kemon?", "Nagapattinam sea weather"])}${ov.harbours.map((h) => {
      const w = h.weather, level = w ? w.safety_level : "UNAVAILABLE";
      return `<button class="card list-row" style="width:100%;text-align:left;cursor:pointer;" type="button" data-phrase="How is the sea today near ${h.name}?"><div><strong style="color:#0B3C5D;">${h.name}</strong><div style="font-size:13px;color:#475569;">${w ? `${h.state} - Wind ${w.wind_speed_kmh} km/h - Waves ${w.wave_height_m} m` : `${h.state} - Weather unavailable`}</div></div><span class="badge ${safetyBadgeClass(level)}">${safetyLabel(level)}</span></button>`;
    }).join("")}`;
  } else if (state.module === "PRICES") {
    el.moduleSlot.innerHTML = `${renderExamples("Ask for market prices", ["What is today's price of Hilsa in Digha?", "Aaj Hilsa ka market price koto?", "Sardine price in Kochi"])}${ov.fishes.map((fish) => {
      const best = fish.comparison.all_quotes[0];
      return `<button class="card list-row" style="width:100%;text-align:left;cursor:pointer;" type="button" data-phrase="What is today's price of ${fish.display_name} in ${ov.default_harbour_name}?"><div><strong style="color:#0B3C5D;">${fish.display_name}</strong><div style="font-size:14px;font-weight:700;color:#15803D;">${best ? `Best: Rs ${best.price_per_kg}/kg at ${best.harbour_name}` : "Unavailable"}</div><div style="font-size:12px;color:#475569;">Updated ${best ? best.updated_at : "-"} - sample data</div></div><span>ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Âº</span></button>`;
    }).join("")}`;
  } else if (state.module === "EARNINGS") {
    const entries = state.entriesData.entries || [], total = state.entriesData.total_earnings_inr || 0, pending = state.entriesData.pending_sync_count || 0;
    el.moduleSlot.innerHTML = `
      <div class="card earnings-banner"><div><div style="font-size:13px;opacity:0.85;">Total Earnings</div><div class="big-number">Rs ${total}</div><div style="font-size:13px;opacity:0.9;">${entries.length} entries - ${pending} pending sync</div></div>${pending > 0 ? `<button id="sync-btn" class="sync-btn" type="button">Sync Now</button>` : ""}</div>
      ${renderExamples("Speak to log a sale", ["I caught 20 kg of Hilsa and sold it for 600 rupees per kg", "Sold 15 kg Mackerel at 240 rupees per kg"])}
      ${entries.length === 0 ? `<div class="card" style="color:#475569;">No catch logged yet. Tap the mic and speak your catch weight and price.</div>` : entries.map((entry) => `<div class="card list-row"><div><strong style="color:#0B3C5D;">${entry.fish_name} - Rs ${entry.total_inr}</strong><div style="font-size:13px;color:#475569;">${entry.quantity_kg} kg @ Rs ${entry.price_per_kg}/kg - ${entry.harbour_name}</div><div style="font-size:12px;font-weight:600;color:${entry.is_synced ? "#15803D" : "#B45309"};">${entry.is_synced ? "Synced" : "Saved Offline"}</div></div><button class="icon-btn" type="button" data-del="${entry.id}" aria-label="Delete">ÃƒÆ’Ã‚Â°Ãƒâ€¦Ã‚Â¸ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬ÂÃƒÂ¢Ã¢â€šÂ¬Ã‹Å“ÃƒÆ’Ã‚Â¯Ãƒâ€šÃ‚Â¸Ãƒâ€šÃ‚Â</button></div>`).join("")}
    `;
    document.getElementById("sync-btn")?.addEventListener("click", syncPendingEntries);
    el.moduleSlot.querySelectorAll("[data-del]").forEach((btn) => btn.addEventListener("click", () => deleteEntry(Number(btn.dataset.del))));
  }
  el.moduleSlot.querySelectorAll("[data-phrase]").forEach((btn) => btn.addEventListener("click", () => handleVoiceTranscript(btn.dataset.phrase)));
}

function renderVoiceDock() {
  const langObj = getSelectedLangObj();
  el.micBtn.classList.toggle("listening", state.isListening);
  el.micBtn.textContent = state.isListening ? "Stop" : "Mic";
  if (!state.isListening) el.voiceStatus.textContent = `Tap mic & speak in ${langObj.native_name}`;
}

function render() {
  if (!state.onboarded) { el.onboardingView.classList.remove("hidden"); el.appView.classList.add("hidden"); renderOnboarding(); return; }
  el.onboardingView.classList.add("hidden"); el.appView.classList.remove("hidden");
  el.backBtn.classList.toggle("hidden", state.module === "HOME");
  el.headerTitle.textContent = state.module === "HOME" ? "Jaal Bol" : state.module === "SAFETY" ? "Sea Safety" : state.module === "PRICES" ? "Fish Prices" : "Catch & Earnings";
  const offline = isEffectivelyOffline();
  el.offlineToggle.textContent = offline ? "Offline" : "Cached";
  el.offlineToggle.classList.toggle("offline", offline);
  el.langChip.textContent = getSelectedLangObj().native_name;
  renderResponseCard(); renderModuleBody(); renderVoiceDock();
  const integ = state.overview?.integrations;
  if (integ) el.integrationFooter.textContent = `Demo data only - Cloud AI: ${integ.gemini_ai} - Weather API: ${integ.openweather}`;
}

function openLangModal() {
  const langs = state.overview?.languages || [];
  el.modalLangList.innerHTML = langs.map((l) => `<button class="lang-card" type="button" data-modal-lang="${l.code}"><div><span class="lang-native" style="font-size:18px;">${l.native_name}</span><span class="lang-meta">${l.english_name} - ${l.region_hint}</span></div><span>${l.code === state.lang ? "Selected" : ""}</span></button>`).join("");
  el.modalLangList.querySelectorAll("[data-modal-lang]").forEach((btn) => btn.addEventListener("click", () => selectLanguage(btn.dataset.modalLang, false)));
  el.langModal.classList.remove("hidden");
}

function bindEvents() {
  el.onboardingEnBtn.addEventListener("click", () => selectLanguage("en", true));
  el.backBtn.addEventListener("click", () => { state.module = "HOME"; render(); });
  el.offlineToggle.addEventListener("click", () => { state.simulatedOffline = !state.simulatedOffline; render(); });
  el.langChip.addEventListener("click", openLangModal);
  el.closeLangModal.addEventListener("click", () => el.langModal.classList.add("hidden"));
  el.micBtn.addEventListener("click", toggleMicrophone);
  window.addEventListener("online", render); window.addEventListener("offline", render);
}

async function init() {
  bindEvents();
  if ("serviceWorker" in navigator) navigator.serviceWorker.register("/sw.js").catch(() => null);
  await Promise.all([fetchOverview(), fetchEntries()]);
  render();
}
init();
