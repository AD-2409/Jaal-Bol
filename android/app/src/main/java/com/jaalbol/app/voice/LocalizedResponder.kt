package com.jaalbol.app.voice

import com.jaalbol.app.model.AppLanguage
import com.jaalbol.app.model.CatchDraft
import com.jaalbol.app.model.HarbourWeather
import com.jaalbol.app.model.PriceComparisonResult
import com.jaalbol.app.model.SafetyLevel

object LocalizedResponder {

    fun welcomeGreeting(language: AppLanguage): String = when (language) {
        AppLanguage.BENGALI -> "নমস্কার, জাল বল-এ স্বাগতম। সমুদ্রের খবর, মাছের দাম বা আপনার রোজগার জানতে মাইক্রোফোন বোতামে চাপ দিন।"
        AppLanguage.MALAYALAM -> "നമസ്കാരം, ജാൽ ബോലിലേക്ക് സ്വാഗതം. കടൽ വിവരങ്ങൾക്കും മീൻ വിലയ്ക്കും വരുമാനം രേഖപ്പെടുത്താനും മൈക്ക് ബട്ടൺ അമർത്തുക."
        AppLanguage.KANNADA -> "ನಮಸ್ಕಾರ, ಜಾಲ್ ಬೋಲ್‌ಗೆ ಸ್ವಾಗತ. ಸಮುದ್ರದ ಸ್ಥಿತಿ, ಮೀನಿನ ಬೆಲೆ ಅಥವಾ ಗಳಿಕೆ ದಾಖಲಿಸಲು ಮೈಕ್ ಒತ್ತಿ ಮಾತನಾಡಿ."
        AppLanguage.TAMIL -> "வணக்கம், ஜால் போல் செயலிக்கு வரவேற்கிறோம். கடல் நிலை, மீன் விலை அல்லது வருமானம் அறிய மைக் பொத்தானை அழுத்தவும்."
        AppLanguage.ENGLISH -> "Welcome to Jaal Bol. Tap the microphone button to check sea safety, harbour fish prices, or log your catch."
    }

    fun safetyResponse(
        language: AppLanguage,
        weather: HarbourWeather?,
        harbourName: String
    ): String {
        if (weather == null || weather.safetyLevel == SafetyLevel.UNAVAILABLE) {
            return when (language) {
                AppLanguage.BENGALI -> "$harbourName-র নির্ভরযোগ্য আবহাওয়ার তথ্য এখন পাওয়া যাচ্ছে না। দয়া করে যাচাই না করে সমুদ্রে যাবেন না।"
                AppLanguage.MALAYALAM -> "$harbourName പ്രദേശത്തെ കൃത്യമായ കാലാവസ്ഥാ വിവരം ഇപ്പോൾ ലഭ്യമല്ല. ഉറപ്പില്ലാതെ കടലിൽ പോകരുത്."
                AppLanguage.KANNADA -> "$harbourName ಪ್ರದೇಶದ ನಿಖರ ಹವಾಮಾನ ಮಾಹಿತಿ ಲಭ್ಯವಿಲ್ಲ. ದಯವಿಟ್ಟು ಖಚಿತವಿಲ್ಲದೆ ಸಮುದ್ರಕ್ಕೆ ಹೋಗಬೇಡಿ."
                AppLanguage.TAMIL -> "$harbourName பகுதிக்கான நம்பகமான வானிலை தகவல் தற்போது இல்லை. உறுதி செய்யாமல் கடலுக்கு செல்ல வேண்டாம்."
                AppLanguage.ENGLISH -> "Reliable weather data is unavailable for $harbourName right now. Do not assume it is safe to sail."
            }
        }

        return when (language) {
            AppLanguage.BENGALI -> when (weather.safetyLevel) {
                SafetyLevel.DO_NOT_SAIL -> "${weather.harbourName}-তে আজ ঝোড়ো হাওয়া ${weather.windSpeedKmh} কিমি এবং ঢেউ ${weather.waveHeightMeters} মিটার। সতর্কতা জারি আছে, দয়া করে সমুদ্রে যাবেন না।"
                SafetyLevel.CAUTION -> "${weather.harbourName}-তে বাতাস ${weather.windSpeedKmh} কিমি ও ঢেউ ${weather.waveHeightMeters} মিটার। সাবধানে উপকূলের কাছে থাকুন।"
                SafetyLevel.SAFE -> "${weather.harbourName}-তে সমুদ্র শান্ত আছে। বাতাস ${weather.windSpeedKmh} কিমি এবং ঢেউ ${weather.waveHeightMeters} মিটার।"
                SafetyLevel.UNAVAILABLE -> ""
            }
            AppLanguage.MALAYALAM -> when (weather.safetyLevel) {
                SafetyLevel.DO_NOT_SAIL -> "${weather.harbourName}-ൽ കാറ്റ് ${weather.windSpeedKmh} കിലോമീറ്ററും തിരമാല ${weather.waveHeightMeters} മീറ്ററുമാണ്. മുന്നറിയിപ്പുണ്ട്, കടലിൽ പോകരുത്."
                SafetyLevel.CAUTION -> "${weather.harbourName}-ൽ കാറ്റ് ${weather.windSpeedKmh} കിലോമീറ്ററും തിര ${weather.waveHeightMeters} മീറ്ററുമാണ്. ജാഗ്രത പാലിക്കുക."
                SafetyLevel.SAFE -> "${weather.harbourName}-ൽ കടൽ ശാന്തമാണ്. കാറ്റ് ${weather.windSpeedKmh} കിലോമീറ്റർ, തിര ${weather.waveHeightMeters} മീറ്റർ."
                SafetyLevel.UNAVAILABLE -> ""
            }
            AppLanguage.KANNADA -> when (weather.safetyLevel) {
                SafetyLevel.DO_NOT_SAIL -> "${weather.harbourName} ಬಳಿ ಗಾಳಿ ${weather.windSpeedKmh} ಕಿ.ಮೀ ಮತ್ತು ಅಲೆ ${weather.waveHeightMeters} ಮೀಟರ್ ಇದೆ. ಎಚ್ಚರಿಕೆ ಇದೆ, ದಯವಿಟ್ಟು ಸಮುದ್ರಕ್ಕೆ ಹೋಗಬೇಡಿ."
                SafetyLevel.CAUTION -> "${weather.harbourName} ಬಳಿ ಗಾಳಿ ${weather.windSpeedKmh} ಕಿ.ಮೀ, ಅಲೆ ${weather.waveHeightMeters} ಮೀಟರ್ ಇದೆ. ಎಚ್ಚರಿಕೆಯಿಂದಿರಿ."
                SafetyLevel.SAFE -> "${weather.harbourName} ಬಳಿ ಸಮುದ್ರ ಶಾಂತವಾಗಿದೆ. ಗಾಳಿ ${weather.windSpeedKmh} ಕಿ.ಮೀ, ಅಲೆ ${weather.waveHeightMeters} ಮೀಟರ್."
                SafetyLevel.UNAVAILABLE -> ""
            }
            AppLanguage.TAMIL -> when (weather.safetyLevel) {
                SafetyLevel.DO_NOT_SAIL -> "${weather.harbourName} அருகே காற்று ${weather.windSpeedKmh} கி.மீ, அலை ${weather.waveHeightMeters} மீட்டர் உள்ளது. எச்சரிக்கை உள்ளது, கடலுக்கு செல்ல வேண்டாம்."
                SafetyLevel.CAUTION -> "${weather.harbourName} அருகே காற்று ${weather.windSpeedKmh} கி.மீ, அலை ${weather.waveHeightMeters} மீட்டர். கவனமாக இருக்கவும்."
                SafetyLevel.SAFE -> "${weather.harbourName} அருகே கடல் அமைதியாக உள்ளது. காற்று ${weather.windSpeedKmh} கி.மீ, அலை ${weather.waveHeightMeters} மீட்டர்."
                SafetyLevel.UNAVAILABLE -> ""
            }
            AppLanguage.ENGLISH -> when (weather.safetyLevel) {
                SafetyLevel.DO_NOT_SAIL -> "Strong winds of ${weather.windSpeedKmh} km/h and ${weather.waveHeightMeters} meter waves near ${weather.harbourName}. A fishing warning is active. Please do not sail."
                SafetyLevel.CAUTION -> "Moderate wind of ${weather.windSpeedKmh} km/h and ${weather.waveHeightMeters} meter waves near ${weather.harbourName}. Sail with caution."
                SafetyLevel.SAFE -> "Sea is calm near ${weather.harbourName}. Wind ${weather.windSpeedKmh} km/h, waves ${weather.waveHeightMeters} meters. Safe to sail."
                SafetyLevel.UNAVAILABLE -> ""
            }
        }
    }

    fun priceResponse(
        language: AppLanguage,
        comparison: PriceComparisonResult
    ): String {
        val primary = comparison.primaryQuote
        if (primary == null) {
            return when (language) {
                AppLanguage.BENGALI -> "${comparison.fishName}-এর আজকের বাজার দর এখন পাওয়া যাচ্ছে না।"
                AppLanguage.MALAYALAM -> "${comparison.fishName} വില ഇപ്പോൾ ലഭ്യമല്ല."
                AppLanguage.KANNADA -> "${comparison.fishName} ಬೆಲೆ ಮಾಹಿತಿ ಈಗ ಲಭ್ಯವಿಲ್ಲ."
                AppLanguage.TAMIL -> "${comparison.fishName} விலை விவரம் தற்போது இல்லை."
                AppLanguage.ENGLISH -> "Market price data for ${comparison.fishName} is currently unavailable."
            }
        }

        val nearby = comparison.bestNearbyQuote
        val nearbyPaysBetter = nearby != null && nearby.pricePerKgInr > primary.pricePerKgInr

        return when (language) {
            AppLanguage.BENGALI -> if (nearbyPaysBetter && nearby != null) {
                "${primary.harbourName}-তে ${comparison.fishName} কেজি প্রতি ${primary.pricePerKgInr} টাকা, এবং পাশের ${nearby.harbourName}-তে ${nearby.pricePerKgInr} টাকা। ${nearby.harbourName}-তে বেশি দাম পাবেন।"
            } else {
                "${primary.harbourName}-তে ${comparison.fishName} কেজি প্রতি ${primary.pricePerKgInr} টাকা চলছে।"
            }
            AppLanguage.MALAYALAM -> if (nearbyPaysBetter && nearby != null) {
                "${primary.harbourName}-ൽ ${comparison.fishName} കിലോയ്ക്ക് ${primary.pricePerKgInr} രൂപയും, അടുത്തുള്ള ${nearby.harbourName}-ൽ ${nearby.pricePerKgInr} രൂപയുമാണ്. ${nearby.harbourName}-ൽ കൂടുതൽ വില ലഭിക്കും."
            } else {
                "${primary.harbourName}-ൽ ${comparison.fishName} കിലോയ്ക്ക് ${primary.pricePerKgInr} രൂപയാണ്."
            }
            AppLanguage.KANNADA -> if (nearbyPaysBetter && nearby != null) {
                "${primary.harbourName} ನಲ್ಲಿ ${comparison.fishName} ಕೆಜಿಗೆ ₹${primary.pricePerKgInr}, ಪಕ್ಕದ ${nearby.harbourName} ನಲ್ಲಿ ₹${nearby.pricePerKgInr} ಇದೆ. ${nearby.harbourName} ನಲ್ಲಿ ಹೆಚ್ಚು ಬೆಲೆ ಸಿಗುತ್ತದೆ."
            } else {
                "${primary.harbourName} ನಲ್ಲಿ ${comparison.fishName} ಕೆಜಿಗೆ ₹${primary.pricePerKgInr} ಇದೆ."
            }
            AppLanguage.TAMIL -> if (nearbyPaysBetter && nearby != null) {
                "${primary.harbourName}-ல் ${comparison.fishName} கிலோ ₹${primary.pricePerKgInr}, அருகிலுள்ள ${nearby.harbourName}-ல் ₹${nearby.pricePerKgInr}. ${nearby.harbourName}-ல் நல்ல விலை கிடைக்கும்."
            } else {
                "${primary.harbourName}-ல் ${comparison.fishName} கிலோ ₹${primary.pricePerKgInr} ஆகும்."
            }
            AppLanguage.ENGLISH -> if (nearbyPaysBetter && nearby != null) {
                "${comparison.fishName} is ₹${primary.pricePerKgInr} per kg in ${primary.harbourName} and ₹${nearby.pricePerKgInr} per kg in ${nearby.harbourName}. ${nearby.harbourName} offers a better price."
            } else {
                "${comparison.fishName} is selling at ₹${primary.pricePerKgInr} per kg in ${primary.harbourName}. Updated ${primary.updatedAtLabel}."
            }
        }
    }

    fun catchConfirmPrompt(language: AppLanguage, draft: CatchDraft): String {
        val qtyStr = if (draft.quantityKg % 1.0 == 0.0) draft.quantityKg.toInt().toString() else draft.quantityKg.toString()
        return when (language) {
            AppLanguage.BENGALI -> "আপনি $qtyStr কেজি ${draft.fishName} ${draft.pricePerKgInr} টাকা কেজিতে বিক্রি করেছেন। মোট ${draft.totalInr} টাকা। এটা কি সেভ করব?"
            AppLanguage.MALAYALAM -> "നിങ്ങൾ $qtyStr കിലോ ${draft.fishName} കിലോയ്ക്ക് ₹${draft.pricePerKgInr} നിരക്കിൽ വിറ്റു. ആകെ ₹${draft.totalInr}. ഇത് സേവ് ചെയ്യട്ടെ?"
            AppLanguage.KANNADA -> "ನೀವು $qtyStr ಕೆಜಿ ${draft.fishName} ಅನ್ನು ಕೆಜಿಗೆ ₹${draft.pricePerKgInr} ರಂತೆ ಮಾರಿದ್ದೀರಿ. ಒಟ್ಟು ₹${draft.totalInr}. ಇದನ್ನು ಸೇವ್ ಮಾಡಲೇ?"
            AppLanguage.TAMIL -> "நீங்கள் $qtyStr கிலோ ${draft.fishName} கிலோ ₹${draft.pricePerKgInr}-க்கு விற்றீர்கள். மொத்தம் ₹${draft.totalInr}. இதை சேமிக்கலாமா?"
            AppLanguage.ENGLISH -> "You sold $qtyStr kg of ${draft.fishName} at ₹${draft.pricePerKgInr} per kg. Total earnings are ₹${draft.totalInr}. Shall I save this entry?"
        }
    }

    fun repeatPrompt(language: AppLanguage): String = when (language) {
        AppLanguage.BENGALI -> "ঠিকমতো শুনতে পাইনি। দয়া করে আবার পরিষ্কার করে বলুন।"
        AppLanguage.MALAYALAM -> "വ്യക്തമായി കേട്ടില്ല. ദയവായി വീണ്ടും പറയൂ."
        AppLanguage.KANNADA -> "ಸ್ಪಷ್ಟವಾಗಿ ಕೇಳಿಸಲಿಲ್ಲ. ದಯವಿಟ್ಟು ಮತ್ತೊಮ್ಮೆ ಹೇಳಿ."
        AppLanguage.TAMIL -> "தெளிவாக கேட்கவில்லை. தயவுசெய்து மீண்டும் சொல்லவும்."
        AppLanguage.ENGLISH -> "I could not hear that clearly over the background noise. Please repeat slowly."
    }

    fun savedMessage(language: AppLanguage, totalInr: Int, isOffline: Boolean): String = when (language) {
        AppLanguage.BENGALI -> if (isOffline) "₹$totalInr অফলাইনে সেভ হয়েছে। নেটওয়ার্ক এলে সিঙ্ক হবে।" else "₹$totalInr সেভ করা হয়েছে।"
        AppLanguage.MALAYALAM -> if (isOffline) "₹$totalInr ഓഫ്‌ലൈനായി സേവ് ചെയ്തു. നെറ്റ്‌വർക്ക് വരുമ്പോൾ സിങ്ക് ആകും." else "₹$totalInr സേവ് ചെയ്തു."
        AppLanguage.KANNADA -> if (isOffline) "₹$totalInr ಆಫ್‌ಲೈನ್‌ನಲ್ಲಿ ಸೇವ್ ಆಗಿದೆ. ನೆಟ್‌ವರ್ಕ್ ಬಂದಾಗ ಸಿಂಕ್ ಆಗುತ್ತದೆ." else "₹$totalInr ಸೇವ್ ಮಾಡಲಾಗಿದೆ."
        AppLanguage.TAMIL -> if (isOffline) "₹$totalInr ஆஃப்லைனில் சேமிக்கப்பட்டது. நெட்வொர்க் வந்ததும் சிங்க் ஆகும்." else "₹$totalInr சேமிக்கப்பட்டது."
        AppLanguage.ENGLISH -> if (isOffline) "Saved ₹$totalInr offline. It will sync automatically when network returns." else "Saved ₹$totalInr to your daily earnings."
    }
}
