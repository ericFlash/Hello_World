import org.gradle.api.tasks.compile.JavaCompile

plugins {
    id("com.android.application")
}

android {
    namespace = "dev.wriskit.probe"
    compileSdk = 34

    defaultConfig {
        applicationId = "dev.wriskit.probe"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

// 源码里有中文字符串（通知标题/正文）与中文注释，必须显式钉死 UTF-8，
// 否则在默认编码不是 UTF-8 的机器上会编译出乱码。
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

// 故意不引入任何依赖（无 AndroidX、无 Kotlin），
// 这样构建只需要 JDK + Android SDK，不需要联网拉第三方依赖，出问题的面最小。
