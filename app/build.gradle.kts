plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    jacoco
}

android {
    namespace = "cl.duoc.mastermartini"
    compileSdk = 37

    defaultConfig {
        applicationId = "cl.duoc.mastermartini"
        minSdk = 33 // Guías 11–13 piden API 33 o superior
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        // Dirección del servidor de los microservicios. 10.0.2.2 es el computador visto desde el emulador.
        buildConfigField("String", "API_URL", "\"http://10.0.2.2\"")
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        // Guía 15: JUnit 5 para Kotest; el motor vintage mantiene funcionando las pruebas JUnit 4 existentes.
        unitTests.all { it.useJUnitPlatform() }
    }
}

// Cobertura de las pruebas unitarias con JaCoCo: "gradlew verificarCobertura" falla bajo el 80 %.
// Se mide la lógica (ViewModel, repositorios, validaciones y conexión a la API); las pantallas de Compose
// no se pueden ejecutar en pruebas unitarias y se verifican con pruebas de interfaz.
val excluidosDeCobertura = listOf(
    "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
    "**/MainActivity*", "**/*ComposableSingletons*",
    "**/ui/screens/**", "**/ui/components/**", "**/ui/theme/**", "**/ui/utils/**", "**/navigation/**",
)
val clasesMedidas = fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
    exclude(excluidosDeCobertura)
}
val datosDeCobertura = layout.buildDirectory.file("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")

val reporteCobertura = tasks.register<JacocoReport>("reporteCobertura") {
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(clasesMedidas)
    sourceDirectories.setFrom("src/main/java")
    executionData.setFrom(datosDeCobertura)
    reports {
        xml.required = true
        html.required = true
    }
}

tasks.register<JacocoCoverageVerification>("verificarCobertura") {
    dependsOn(reporteCobertura)
    classDirectories.setFrom(clasesMedidas)
    executionData.setFrom(datosDeCobertura)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.core)
    implementation(libs.androidx.material3.windowsize)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.datastore.preferences)
    debugImplementation(libs.androidx.ui.tooling)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    testImplementation(libs.junit)
    testRuntimeOnly(libs.junit.vintage.engine)
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}
