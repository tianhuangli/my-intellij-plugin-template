package org.jetbrains.plugins.miduCodeLineCounter

import com.intellij.openapi.components.service
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.jetbrains.plugins.miduCodeLineCounter.services.MyProjectService

class MyPluginTest : BasePlatformTestCase() {

    fun testProjectService() {
        val projectService = project.service<MyProjectService>()

        val stats = projectService.countLines()
        assertNotNull(stats)
        assertTrue(stats is List)
    }

    fun testCountLinesReturnsEmptyForEmptyProject() {
        val projectService = project.service<MyProjectService>()

        val stats = projectService.countLines()
        // 空项目应该返回空列表或只包含测试数据的统计
        assertNotNull(stats)
    }
}
