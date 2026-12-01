plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.5.0"
}
group = "com.abhisekp"
version = providers.gradleProperty("pluginVersion").get()
repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}
dependencies {
    intellijPlatform { intellijIdeaCommunity("2024.3.5") }
}
java { toolchain { languageVersion.set(JavaLanguageVersion.of(21)) } }
intellijPlatform {
    publishing { token.set(providers.environmentVariable("PUBLISH_TOKEN")) }
    pluginConfiguration { ideaVersion { sinceBuild.set("243"); untilBuild.set(provider { null }) } }
}
