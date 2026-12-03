plugins {
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp)
    alias(libs.plugins.ksp)
}

kotlin {
    android {
        namespace = "com.example.memoapp.shared"
        compileSdk = 36
        minSdk = 26
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "MemoShared"
            isStatic = true
        }
    }
    sourceSets.iosMain.dependencies {
        implementation(libs.androidx.sqlite.bundled)
    }

    sourceSets.commonMain.dependencies {
        api(libs.cmp.material)
        implementation(libs.cmp.icons)
        implementation(libs.cmp.preview)
        api(libs.androidx.room.runtime)
        api(libs.kotlinx.coroutines.core)
    }
}

dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
}
