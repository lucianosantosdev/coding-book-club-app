import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    jacoco
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    android {
        namespace = "dev.lssoftware.bookclub.shared"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.gitlive.firebase.app)
            implementation(libs.gitlive.firebase.auth)
            implementation(libs.gitlive.firebase.firestore)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.koin.test)
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.testRunner)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}

compose.resources {
    publicResClass = false
    packageOfResClass = "dev.lssoftware.bookclub.resources"
    generateResClass = auto
}

// ---------------------------------------------------------------------------
// Test coverage (JaCoCo). Measured on the JVM build of the shared code
// (commonMain + androidMain) through the Android host tests. Kotlin/Native
// (iOS) code can't be instrumented by JaCoCo. The XML report is what
// SonarCloud imports (see sonar-project.properties).
//
//   ./gradlew :shared:jacocoTestReport                 # HTML + XML report
//   ./gradlew :shared:jacocoTestCoverageVerification   # fails below 80%
// ---------------------------------------------------------------------------
jacoco {
    toolVersion = libs.versions.jacoco.get()
}

// Excluded from coverage: UI (composables), platform entry points and
// generated code. Keep in sync with sonar.coverage.exclusions.
val coverageExclusions = listOf(
    "**/AppKt*.class",               // App() composable
    "**/ComposableSingletons*.class", // compiler-generated composable lambdas
    "**/*Screen*Kt*.class",          // stateless screens
    "**/*Platform_android*.class",
    "**/AndroidPlatform*.class",
    "**/resources/**",               // generated Compose resources (Res)
    "**/di/**",                      // DI wiring (Koin modules, startKoin)
)

val coverageClasses = fileTree(layout.buildDirectory.dir("classes/kotlin/android/main")) {
    exclude(coverageExclusions)
}
val coverageSources = files("src/commonMain/kotlin", "src/androidMain/kotlin")
val coverageExecutionData = fileTree(layout.buildDirectory) {
    include("jacoco/testAndroidHostTest.exec")
}

val jacocoTestReport by tasks.registering(JacocoReport::class) {
    group = "verification"
    description = "Generates the JaCoCo coverage report for the shared module."
    dependsOn("testAndroidHostTest")
    classDirectories.setFrom(coverageClasses)
    sourceDirectories.setFrom(coverageSources)
    executionData.setFrom(coverageExecutionData)
    reports {
        xml.required = true
        html.required = true
    }
}

val jacocoTestCoverageVerification by tasks.registering(JacocoCoverageVerification::class) {
    group = "verification"
    description = "Fails the build when line coverage is below 80%."
    dependsOn(jacocoTestReport)
    classDirectories.setFrom(coverageClasses)
    sourceDirectories.setFrom(coverageSources)
    executionData.setFrom(coverageExecutionData)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

tasks.named("check") {
    dependsOn(jacocoTestCoverageVerification)
}
