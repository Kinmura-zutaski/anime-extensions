ext {
    extName = "Aki-H"
    extClass = ".Aki"
    extVersionCode = 1
    contentWarning = ContentWarning.NSFW
}
apply from: "$rootDir/common.gradle"
// Temporary fix for CI signing key errors
subprojects {
    plugins.withId("com.android.application") {
        extensions.configure<com.android.build.gradle.internal.dsl.SigningConfig>("release") {
            storeFile = file("${rootDir}/signingkey.jks")
            storePassword = "keiyoushi"
            keyAlias = "keiyoushi"
            keyPassword = "keiyoushi"
        }
    }
}
