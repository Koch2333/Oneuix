plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.maven.publish)
}
android {
    namespace = "io.github.oneuix.compose"
    resourcePrefix = "oneuix_"
    compileSdk = 35
    defaultConfig { minSdk = 23 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin {
    explicitApi()
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}
dependencies {
    api(platform(libs.compose.bom))
    api(libs.compose.foundation)
    api(libs.compose.material3)
    api(libs.compose.ui)
    // PredictiveBackHandler（预测性返回）
    implementation(libs.activity.compose)
    testImplementation(libs.junit)
}

mavenPublishing {
    // 发布 release 变体的 AAR，附带源码 jar 与 javadoc jar（Maven Central 要求）
    configure(
        com.vanniktech.maven.publish.AndroidSingleVariantLibrary(
            variant = "release",
            sourcesJar = true,
            publishJavadocJar = true,
        ),
    )
    publishToMavenCentral()
    // 只有配置了签名密钥（signingInMemoryKey 或 signing.keyId）时才签名，
    // 这样本地 publishToMavenLocal 和 JitPack 构建不需要密钥。
    if (providers.gradleProperty("signingInMemoryKey").isPresent || providers.gradleProperty("signing.keyId").isPresent) {
        signAllPublications()
    }
}
