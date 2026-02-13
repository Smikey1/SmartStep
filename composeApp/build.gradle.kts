import com.android.build.gradle.ProguardFiles.getDefaultProguardFile
import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import com.codingfeline.buildkonfig.compiler.FieldSpec.Type
import com.codingfeline.buildkonfig.gradle.BuildKonfigExtension

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.hot.reload)

    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.buildkonfig)
}

kotlin {
    androidLibrary {
        compileSdk = 36
        minSdk = 26
        namespace = "com.twugteam.admin.smartstep.composeapp"
        experimentalProperties["android.experimental.kmp.enableAndroidResources"] = true

        androidResources {
            enable = true
        }

    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    jvm()

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.jetbrains.compose.uiTooling)

        }
        commonMain.dependencies {
            implementation(libs.jetbrains.compose.runtime)
            implementation(libs.jetbrains.compose.foundation)
            implementation(libs.jetbrains.compose.material3)
            implementation(libs.jetbrains.compose.ui)
            implementation(libs.jetbrains.compose.uiToolingPreview)
            implementation(libs.jetbrains.compose.components.resources)

            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)

        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }

}

dependencies {
    kspAndroid(libs.androidx.room.compiler)
}

room {
    schemaDirectory("$projectDir/schema")
}

buildkonfig {
    packageName = "com.twugteam.admin.smartstep"
    val apiKey = gradleLocalProperties(rootDir, rootProject.providers)
        .getProperty("API_KEY")
        ?: throw IllegalStateException(
            "Missing API_KEY property in local.properties"
        )
    defaultConfigs {
        buildConfigField(Type.STRING, "API_KEY", apiKey)
    }

    defaultConfigs("dev") {
        buildConfigField(Type.STRING, "API_KEY", apiKey)
    }

    defaultConfigs("testing") {
        buildConfigField(Type.STRING, "API_KEY", apiKey)
    }

}

compose.resources {
    packageOfResClass = "com.twugteam.admin.smartstep"
}

compose.desktop {
    application {
        mainClass = "com.twugteam.admin.smartstep.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.twugteam.admin.smartstep"
            packageVersion = "1.0.0"
        }
    }
}