plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}
dependencies {
    implementation(projects.shared)
    implementation(compose.desktop.currentOs)
    implementation("net.jthink:jaudiotagger:3.0.1")
    implementation(libs.jna)
}
compose.desktop {
    application {
        mainClass = "com.echox.desktop.MainKt"
        nativeDistributions {
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi)
            packageName = "EchoX"
            packageVersion = "0.1.0"
        }
    }
}
