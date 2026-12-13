package com.beardedbear.icons

import com.google.gson.Gson
import com.intellij.ide.FileIconProvider
import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.IconLoader
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.JBColor
import java.util.WeakHashMap
import java.util.Locale
import javax.swing.Icon

internal data class IconMappings(
    val fileNames: Map<String, String> = emptyMap(),
    val fileExtensions: Map<String, String> = emptyMap(),
    val fileTypes: Map<String, String> = emptyMap(),
    val folders: Map<String, String> = emptyMap(),
)

internal object IconResolver {
    private val extensionCache = WeakHashMap<Map<String, String>, List<Map.Entry<String, String>>>()

    fun resolve(
        name: String,
        isDirectory: Boolean,
        fileTypeName: String,
        mappings: IconMappings,
    ): String {
        val normalizedName = name.lowercase(Locale.ROOT)
        if (isDirectory) {
            return mappings.folders[name]
                ?: mappings.folders[normalizedName]
                ?: "folder"
        }

        mappings.fileNames[name]?.let { return it }
        mappings.fileNames[normalizedName]?.let { return it }

        getExtensionsBySpecificity(mappings.fileExtensions)
            .firstOrNull { (extension, _) ->
                val suffix = if (extension.startsWith(".")) extension else ".$extension"
                normalizedName.endsWith(suffix)
            }
            ?.value
            ?.let { return it }

        mappings.fileTypes[fileTypeName.lowercase(Locale.ROOT)]?.let { return it }
        return if (JBColor.isBright()) "file_light" else "file"
    }

    private fun getExtensionsBySpecificity(extensions: Map<String, String>): List<Map.Entry<String, String>> =
        synchronized(extensionCache) {
            extensionCache.getOrPut(extensions) {
                extensions.entries.sortedByDescending { it.key.length }
            }
        }
}

class BeardedFileIconProvider : FileIconProvider {
    override fun getIcon(file: VirtualFile, flags: Int, project: Project?): Icon {
        val mappings = loadMappings()
        val fileTypeName = FileTypeManager.getInstance().getFileTypeByFile(file).name
        val iconName = IconResolver.resolve(file.name, file.isDirectory, fileTypeName, mappings)
        val resourceName = when (iconName) {
            "_file" -> "file"
            "_file_light" -> "file_light"
            "_folder" -> "folder"
            "_folder_open" -> "folder_open"
            else -> iconName
        }
        return IconLoader.getIcon("/icons/$resourceName.svg", javaClass)
    }

    private fun loadMappings(): IconMappings =
        mappings ?: synchronized(this) {
            mappings ?: javaClass.getResourceAsStream("/bearded-icons-mappings.json")
                ?.bufferedReader()
                ?.use { Gson().fromJson(it, IconMappings::class.java) }
                ?.also { mappings = it }
                ?: error("Unable to load Bearded Icons mappings")
        }

    companion object {
        @Volatile
        private var mappings: IconMappings? = null
    }
}
