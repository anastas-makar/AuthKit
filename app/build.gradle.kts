plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("maven-publish")
}

android {
    namespace = "pro.progr.authkit"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    publishing { singleVariant("release") { withSourcesJar() } }
}

dependencies {
    api("pro.progr:auth-api:0.0.3-alpha")
    api("pro.progr:diagnostics:0.1.0-alpha")
    api("pro.progr:personal-crypto:0.0.1-alpha")
    api("com.squareup.retrofit2:retrofit:3.0.0")
    api("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation(platform("com.squareup.okhttp3:okhttp-bom:5.3.2"))
    implementation("com.squareup.okhttp3:okhttp")
    implementation("com.google.crypto.tink:tink-android:1.19.0")
}

publishing {
    publications {
        create<MavenPublication>("release") {
            groupId = "pro.progr"
            artifactId = "auth-kit"
            version = "0.1.0-alpha"
            afterEvaluate { from(components["release"]) }
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/anastas-makar/AuthKit")
            credentials {
                username = (findProperty("gpr.user") ?: System.getenv("GITHUB_USERNAME")).toString()
                password = (findProperty("gpr.token") ?: System.getenv("GITHUB_TOKEN")).toString()
            }
        }
    }
}
