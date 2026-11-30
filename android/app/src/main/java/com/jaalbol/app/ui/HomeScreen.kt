YªçŠx-®éÜj×¢ëiºÚ+Š§j[h‘éÜ¢éí×®zÝ:-jZ.¶›­–)Þ³W6¶vR6öÒæ¦Æ&öÂæçV ¦–×÷'BæG&ö–G‚æ6ö×÷6Rææ–ÖF–öâææ–ÖFT6öÆ÷$57FFP¦–×÷'BæG&ö–G‚æ6ö×÷6Rææ–ÖF–öâæ6÷&Rå&WVDÖöFP¦–×÷'BæG&ö–G‚æ6ö×÷6Rææ–ÖF–öâæ6÷&Rææ–ÖFTfÆö@¦–×÷'BæG&ö–G‚æ6ö×÷6Rææ–ÖF–öâæ6÷&Ræ–æf–æ—FU&WVF&ÆP¦–×÷'BæG&ö–G‚æ6ö×÷6Rææ–ÖF–öâæ6÷&Rç&VÖVÖ&W$–æf–æ—FUG&ç6—F–öà¦–×÷'BæG&ö–G‚æ6ö×÷6Rææ–ÖF–öâæ6÷&RçGvVVà¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâä&÷&FW%7G&ö¶P¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæ&6¶w&÷Væ@¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBä'&ævVÖVç@¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBä&÷€¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBä6öÇVÖà¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBåFF–æufÇVW0¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBå&÷p¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBå76W ¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBæf–ÆÄÖ…6—¦P¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBæf–ÆÄÖ…v–GF€¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBæ†V–v‡@¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBçFF–æp¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBç6—¦P¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ–÷WBçv–GF€¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ§’äÆ§”6öÇVÖà¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâæÆ§’æ—FV×0¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâç6†Rä6—&6ÆU6†P¦–×÷'BæG&ö–G‚æ6ö×÷6Ræf÷VæFF–öâç6†Rå&÷VæFVD6÷&æW%6†P¦–×÷'BæG&ö–G‚æ6ö×÷6RæÖFW&–Âæ–6öç2ä–6öç0¦–×÷'BæG&ö–G‚æ6ö×÷6RæÖFW&–Âæ–6öç2æWFöÖ—'&÷&VBç&÷VæFVBä'&÷t&6°¦–×÷'BæG&ö–G‚æ6ö×÷6RæÖFW&–Âæ–6öç2ç&÷VæFVBä66÷VçD&Ææ6UvÆÆW@¦–×÷'BæG&ö–G‚æ6ö×÷6RæÖFW&–Âæ–6öç2ç&÷VæFVBä6†V6°¦–×ýyç­í¢G§²ÚîÆ­yÕ.nativeName}... Tap to stop"
                        isSpeaking -> "Speaking in ${language.nativeName}..."
                        else -> "Tap mic & speak in ${language.nativeName}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Box(contentAlignment = Alignment.Center) {
                Surface(
                    onClick = onMicClick,
                    shape = CircleShape,
                    color = micColor,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(72.dp)
                        .scale(scale)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(micColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isListening) "Stop listening" else "Start speaking",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }
    }
}
