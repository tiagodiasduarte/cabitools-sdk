import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar
import com.vanniktech.maven.publish.KotlinJvm
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Domain layer: models, repository interfaces and use cases. Pure Kotlin, so the build
// itself forbids Android dependencies here.
plugins {
    alias(libs.plugins.detekt)
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kover)
    alias(libs.plugins.vanniktech.maven.publish)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    explicitApi()
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    autoCorrect = false
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
}

dependencies {
    // IHttpLogsRepository exposes a Flow.
    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
}

// Maven Central: coordinates and POM come from gradle.properties. Signed only when a key is given
// (CI release), so publishToMavenLocal works without secrets.
mavenPublishing {
    configure(KotlinJvm(javadocJar = JavadocJar.Empty(), sourcesJar = SourcesJar.Sources()))
    // Releases automatically unless -PcabitoolsAutomaticRelease=false (upload only, to check and drop in the portal).
    publishToMavenCentral(
        automaticRelease = providers.gradleProperty("cabitoolsAutomaticRelease").map(String::toBoolean).getOrElse(true),
    )
    if (providers.gradleProperty("signingInMemoryKey").isPresent) {
        signAllPublications()
    }
}
