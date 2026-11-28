import com.vanniktech.maven.publish.AndroidSingleVariantLibrary
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.detekt)
    alias(libs.plugins.vanniktech.maven.publish)
}

// Production stand-in for :sdk. Same public API (same package and declarations), no behavior:
// no recording, no database, no screens. Host apps use it in production builds only.
android {
    namespace = "pt.tiagodiasduarte.cabitools.sdk.noop"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }
    resourcePrefix = "cabitools_"

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testOptions {
        // The no-op only needs a Context instance, never its behavior.
        unitTests.isReturnDefaultValues = true
    }
}

kotlin {
    explicitApi()
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    autoCorrect = false
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
}

dependencies {
    // Host apps bring their own OkHttp through Retrofit; the no-op never picks its version.
    compileOnly(libs.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.okhttp)
    testImplementation(libs.okhttp.mockwebserver)
}

// Maven Central: coordinates and POM come from gradle.properties. Signed only when a key is given
// (CI release), so publishToMavenLocal works without secrets.
mavenPublishing {
    configure(AndroidSingleVariantLibrary(javadocJar = JavadocJar.Empty(), sourcesJar = SourcesJar.Sources(), variant = "release"))
    // Releases automatically unless -PcabitoolsAutomaticRelease=false (upload only, to check and drop in the portal).
    publishToMavenCentral(
        automaticRelease = providers.gradleProperty("cabitoolsAutomaticRelease").map(String::toBoolean).getOrElse(true),
    )
    if (providers.gradleProperty("signingInMemoryKey").isPresent) {
        signAllPublications()
    }
}
