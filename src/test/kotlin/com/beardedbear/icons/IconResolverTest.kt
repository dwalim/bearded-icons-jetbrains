package com.beardedbear.icons

import com.google.gson.Gson
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IconResolverTest {
    @Test
    fun `file name mapping takes precedence over extension`() {
        val mappings = IconMappings(
            fileNames = mapOf("package.json" to "npm"),
            fileExtensions = mapOf("json" to "json"),
        )

        assertEquals("npm", IconResolver.resolve("package.json", false, "JSON", mappings))
    }

    @Test
    fun `longest compound extension takes precedence`() {
        val mappings = IconMappings(
            fileExtensions = mapOf(
                "ts" to "typescript",
                "spec.ts" to "test-typescript",
            ),
        )

        assertEquals("test-typescript", IconResolver.resolve("example.spec.ts", false, "TypeScript", mappings))
    }

    @Test
    fun `directory mapping takes precedence over file mappings`() {
        val mappings = IconMappings(folders = mapOf(".git" to "git"))

        assertEquals("git", IconResolver.resolve(".git", true, "Directory", mappings))
    }

    @Test
    fun `generated directory mappings reference bundled SVGs`() {
        val mappings = javaClass.getResourceAsStream("/bearded-icons-mappings.json")!!.use { stream ->
            InputStreamReader(stream, StandardCharsets.UTF_8).use {
                Gson().fromJson(it, IconMappings::class.java)
            }
        }

        assertTrue(mappings.folders.isNotEmpty())
        val iconName = IconResolver.resolve(".git", true, "Directory", mappings)
        assertEquals("git", iconName)
        assertNotNull(javaClass.getResource("/icons/$iconName.svg"))
    }
}
