package com.phoneuse.app

import androidx.datastore.preferences.core.mutablePreferencesOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelProvidersTest {
    @Test fun fastModeIsForTheChatGptPlanAndAnOpenAiApiKey() {
        assertEquals(listOf(AuthMode.CHATGPT, AuthMode.API_KEY), AuthMode.entries.filter { ModelProviders.supportsFast(it) })
    }

    @Test fun chatGptPlanHasNoBakedInModelsButApiKeyPresetsRemain() {
        assertTrue(ModelProviders.presets(AuthMode.CHATGPT).isEmpty())
        assertTrue(ModelProviders.presets(AuthMode.API_KEY).contains("gpt-6-astra"))
        assertEquals("gpt-6.2-sol", ModelProviders.presets(AuthMode.API_KEY).first())
    }

    @Test fun chatGptUsesOnlyModelsInTheLatestAccountCatalog() {
        val prefs = mutablePreferencesOf()
        assertEquals("", ModelProviders.chosenModel(prefs, AuthMode.CHATGPT))
        val catalog = listOf("new-model-from-server", "second-model")
        prefs[ModelProviders.chatGptCatalogPref()] = catalog.joinToString("\n")
        prefs[ModelProviders.autoPref(AuthMode.CHATGPT)] = catalog.first()
        assertEquals("new-model-from-server", ModelProviders.chosenModel(prefs, AuthMode.CHATGPT))
        prefs[ModelProviders.modelPref(AuthMode.CHATGPT)] = "second-model"
        assertEquals("second-model", ModelProviders.chosenModel(prefs, AuthMode.CHATGPT))
        prefs[ModelProviders.modelPref(AuthMode.CHATGPT)] = "retired-model"
        assertEquals("new-model-from-server", ModelProviders.chosenModel(prefs, AuthMode.CHATGPT))
    }

    @Test fun chatGptHelperUsesOnlyTheMeasuredWinnerFromTheCurrentCatalog() {
        val prefs = mutablePreferencesOf()
        assertEquals(null, ModelProviders.lightModel(AuthMode.CHATGPT))
        assertEquals(null, ModelProviders.lightModel(prefs, AuthMode.CHATGPT))

        val catalog = listOf("main-from-server", "helper-from-server", "third-from-server")
        prefs[ModelProviders.chatGptCatalogPref()] = catalog.joinToString("\\n")
        // An unmeasured catalog must never guess that the first alternative is fastest.
        assertEquals(null, ModelProviders.lightModel(prefs, AuthMode.CHATGPT))

        prefs[ModelProviders.chatGptSpeedTestedCatalogPref()] = catalog.joinToString("\\n")
        prefs[ModelProviders.chatGptSpeedWinnerPref()] = "third-from-server"
        assertEquals("third-from-server", ModelProviders.lightModel(prefs, AuthMode.CHATGPT))
        assertEquals("third-from-server", ModelProviders.routineModel(prefs, AuthMode.CHATGPT, light = true))

        prefs[ModelProviders.modelPref(AuthMode.CHATGPT)] = "third-from-server"
        assertEquals(null, ModelProviders.lightModel(prefs, AuthMode.CHATGPT))
        assertEquals("third-from-server", ModelProviders.routineModel(prefs, AuthMode.CHATGPT, light = true))
    }

    @Test fun measuredWinnerIsIgnoredWhenTheLiveCatalogChangesOrRemovesIt() {
        val prefs = mutablePreferencesOf()
        prefs[ModelProviders.chatGptCatalogPref()] = "main-from-server\\nhelper-from-server"
        prefs[ModelProviders.chatGptSpeedTestedCatalogPref()] = "main-from-server\\nhelper-from-server"
        prefs[ModelProviders.chatGptSpeedWinnerPref()] = "helper-from-server"
        assertEquals("helper-from-server", ModelProviders.lightModel(prefs, AuthMode.CHATGPT))
        prefs[ModelProviders.chatGptCatalogPref()] = "main-from-server"
        assertEquals(null, ModelProviders.lightModel(prefs, AuthMode.CHATGPT))
        assertEquals("main-from-server", ModelProviders.routineModel(prefs, AuthMode.CHATGPT, light = true))
    }

    @Test fun aNewerListedModelBecomesTheDefaultUnlessOneWasPicked() {
        val prefs = mutablePreferencesOf()
        assertEquals("gpt-6.2-sol", ModelProviders.chosenModel(prefs, AuthMode.API_KEY))
        val (default, light) = ModelProviders.upgrades(AuthMode.API_KEY, listOf("gpt-6.2-sol", "gpt-6.3-sol", "gpt-6.2-terra", "gpt-6-luna", "gpt-7-luna"))
        assertEquals("gpt-6.3-sol", default)
        assertEquals("gpt-7-luna", light)
        prefs[ModelProviders.autoPref(AuthMode.API_KEY)] = default!!
        prefs[ModelProviders.autoLightPref(AuthMode.API_KEY)] = light!!
        assertEquals("gpt-6.3-sol", ModelProviders.chosenModel(prefs, AuthMode.API_KEY))
        assertEquals("gpt-7-luna", ModelProviders.routineModel(prefs, AuthMode.API_KEY, light = true))
        prefs[ModelProviders.modelPref(AuthMode.API_KEY)] = "gpt-6-astra"
        assertEquals("gpt-6-astra", ModelProviders.chosenModel(prefs, AuthMode.API_KEY))
    }

    // The default moved from Terra to Sol: a Terra upgrade saved by an older version must not keep people on Terra.
    @Test fun aSavedUpgradeFromAnotherFamilyIsIgnored() {
        val prefs = mutablePreferencesOf()
        prefs[ModelProviders.autoPref(AuthMode.API_KEY)] = "gpt-6.2-terra"
        assertEquals("gpt-6.2-sol", ModelProviders.chosenModel(prefs, AuthMode.API_KEY))
        prefs[ModelProviders.autoPref(AuthMode.API_KEY)] = "gpt-6.1-sol"
        assertEquals("gpt-6.2-sol", ModelProviders.chosenModel(prefs, AuthMode.API_KEY))
        prefs[ModelProviders.autoLightPref(AuthMode.API_KEY)] = "gpt-7-terra"
        assertEquals(SettingsStore.ROUTINE_LIGHT_MODEL, ModelProviders.routineModel(prefs, AuthMode.API_KEY, light = true))
    }

    @Test fun aModelPickedByHandStaysEvenIfItIsTerra() {
        val prefs = mutablePreferencesOf()
        prefs[ModelProviders.modelPref(AuthMode.API_KEY)] = "gpt-6.1-terra"
        assertEquals("gpt-6.1-terra", ModelProviders.chosenModel(prefs, AuthMode.API_KEY))
    }

    @Test fun grokAndGeminiHaveNoLightModel() {
        assertEquals(null, ModelProviders.lightModel(mutablePreferencesOf(), AuthMode.GROK))
        assertEquals(null, ModelProviders.lightModel(mutablePreferencesOf(), AuthMode.GEMINI))
    }

    @Test fun anOpenAiKeyListsTheGptChatgptAndOFamiliesOnly() {
        for (id in listOf("gpt-6.1-terra", "chatgpt-6-latest", "o5", "o4-mini")) assertTrue(id, ModelProviders.openAiChatModel(id))
        for (id in listOf("text-embedding-3-large", "whisper-1", "dall-e-3", "gpt-6-transcribe", "gpt-6-realtime", "omni-moderation-latest", "gpt-image-2", "gpt-6-tts"))
            assertFalse(id, ModelProviders.openAiChatModel(id))
    }
}
