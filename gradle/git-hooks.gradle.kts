tasks.register("verifyAll") {
    group = "verification"
    description = "Runs all code quality checks, linter checks, unit tests, and Android lint."

    dependsOn(
        provider {
            allprojects.flatMap { proj ->
                proj.tasks.matching { task ->
                    task.name == "ktlintCheck" || task.name == "testDebugUnitTest" || task.name == "lintDebug"
                }
            }
        }
    )
}

tasks.register("installGitHooks") {
    group = "git hooks"
    description = "Installs Git pre-push hook that runs verifyAll before pushing."

    val rootDirFile = rootDir
    doLast {
        val hooksDir = File(rootDirFile, ".git/hooks")
        if (!hooksDir.exists()) {
            hooksDir.mkdirs()
        }
        val prePushHook = File(hooksDir, "pre-push")
        prePushHook.writeText(
            """
            #!/usr/bin/env bash
            echo "Running pre-push git hook (verifyAll)..."
            ./gradlew verifyAll --daemon
            if [ $? -ne 0 ]; then
                echo "verifyAll failed. Push aborted."
                exit 1
            fi
            """.trimIndent()
        )
        prePushHook.setExecutable(true)
        println("Git pre-push hook installed successfully at ${prePushHook.path}")
    }
}
