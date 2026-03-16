package org.jetbrains.plugins.miduCodeLineCounter.startup

import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

class MyProjectActivity : ProjectActivity {

    override suspend fun execute(project: Project) {
        thisLogger().info("Midu Code Line Counter plugin loaded for project: ${project.name}")
    }
}
