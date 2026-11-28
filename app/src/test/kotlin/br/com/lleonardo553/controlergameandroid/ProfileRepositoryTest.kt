package br.com.lleonardo553.controlergameandroid

import br.com.lleonardo553.controlergameandroid.data.model.AppMetadata
import br.com.lleonardo553.controlergameandroid.data.repository.DefaultProfiles
import br.com.lleonardo553.controlergameandroid.data.repository.ProfileStorePayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileRepositoryTest {

    @Test
    fun `metadados do projeto conferem com especificacao oficial`() {
        assertEquals("ControlerGameAndroid", AppMetadata.PROJECT_NAME)
        assertEquals("Leonardo Marcelino e Inteligência artificial", AppMetadata.DEVELOPER)
        assertEquals("27/11/2026", AppMetadata.START_DATE)
        assertEquals("https://github.com/lleonardo553/ControlerGameAndroid", AppMetadata.OFFICIAL_REPO_URL)
        assertEquals("https://lleonardo553.netlify.app/", AppMetadata.CREATOR_SITE_URL)
    }

    @Test
    fun `presets padrao incluem PS4 Xbox FPS Midia e Overlay`() {
        val presets = DefaultProfiles.builtInPresets()
        assertEquals(5, presets.size)
        assertTrue(presets.all { it.isPreset })
    }

    @Test
    fun `serializacao e desserializacao JSON de perfis preserva dados`() {
        val presets = DefaultProfiles.builtInPresets()
        val store = ProfileStorePayload(
            activeProfileId = presets.first().id,
            profiles = presets,
        )

        val encoded = DefaultProfiles.encodeStore(store)
        val decoded = DefaultProfiles.decodeStore(encoded)

        assertNotNull(decoded)
        assertEquals(store.activeProfileId, decoded!!.activeProfileId)
        assertEquals(store.profiles.size, decoded.profiles.size)
        assertEquals(store.profiles.last().mappings.size, decoded.profiles.last().mappings.size)
    }

    @Test
    fun `json invalido retorna nulo sem lancar excecao`() {
        assertNull(DefaultProfiles.decodeProfile("{invalido"))
        assertNull(DefaultProfiles.decodeStore("nao-e-json"))
    }
}
