val gitCommitCountProvider = providers.exec {
    commandLine("git", "rev-list", "--count", "HEAD")
}.standardOutput.asText.map { out ->
    out.trim().toIntOrNull() ?: 1
}.orElse(1)

val ciBuildNumberProvider = providers.environmentVariable("BUILD_NUMBER")
    .map { it.toIntOrNull() ?: 1 }
    .orElse(gitCommitCountProvider)

val gitShortShaProvider = providers.exec {
    commandLine("git", "rev-parse", "--short", "HEAD")
}.standardOutput.asText.map { out ->
    out.trim().ifEmpty { "local" }
}.orElse("local")

val gitVersionNameProvider = gitCommitCountProvider.zip(gitShortShaProvider) { count, sha ->
    "1.0.$count-$sha"
}

extra["gitVersionCode"] = ciBuildNumberProvider.get()
extra["gitVersionName"] = gitVersionNameProvider.get()
