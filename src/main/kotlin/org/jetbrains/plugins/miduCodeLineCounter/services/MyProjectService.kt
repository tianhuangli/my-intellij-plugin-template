package org.jetbrains.plugins.miduCodeLineCounter.services

import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ProjectRootManager
import com.intellij.openapi.vfs.VfsUtilCore
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.VirtualFileVisitor

/**
 * 项目级服务：统计项目中各文件类型的代码行数。
 *
 * 通过 IntelliJ 的 ProjectRootManager 获取所有内容根目录，
 * 然后递归遍历每个文件，按扩展名分组统计行数。
 */
@Service(Service.Level.PROJECT)
class MyProjectService(private val project: Project) {

    /**
     * 单个文件类型的统计结果
     */
    data class FileTypeStats(
        val extension: String,
        var fileCount: Int = 0,
        var lineCount: Int = 0,
        var blankLineCount: Int = 0,
        var codeLineCount: Int = 0,
    )

    /**
     * 遍历项目所有内容根目录，统计各文件类型的代码行数。
     * 返回按代码行数降序排列的统计列表。
     */
    fun countLines(): List<FileTypeStats> {
        val statsMap = mutableMapOf<String, FileTypeStats>()

        val contentRoots = ProjectRootManager.getInstance(project).contentRoots
        for (root in contentRoots) {
            VfsUtilCore.visitChildrenRecursively(root, object : VirtualFileVisitor<Void>() {
                override fun visitFile(file: VirtualFile): Boolean {
                    if (file.isDirectory) return true
                    if (file.length > MAX_FILE_SIZE) return true

                    val extension = file.extension?.lowercase() ?: "no-ext"
                    val stats = statsMap.getOrPut(extension) { FileTypeStats(extension) }
                    stats.fileCount++

                    try {
                        val content = String(file.contentsToByteArray(), Charsets.UTF_8)
                        val lines = content.lines()
                        stats.lineCount += lines.size
                        val blankLines = lines.count { it.isBlank() }
                        stats.blankLineCount += blankLines
                        stats.codeLineCount += lines.size - blankLines
                    } catch (_: Exception) {
                        // 跳过无法读取的文件（如二进制文件）
                    }

                    return true
                }
            })
        }

        return statsMap.values.sortedByDescending { it.codeLineCount }
    }

    companion object {
        private const val MAX_FILE_SIZE = 1024 * 1024L // 跳过大于 1MB 的文件
    }
}
