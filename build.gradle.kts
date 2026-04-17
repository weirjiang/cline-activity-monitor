plugins {
    java
    kotlin("jvm") version "2.1.0"
    id("org.jetbrains.intellij") version "1.17.4"
}

group = "com.cline"
version = "1.0.0"

repositories {
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    // JSON 解析
    implementation("com.google.code.gson:gson:2.10.1")
    
    // Git 操作
    implementation("org.eclipse.jgit:org.eclipse.jgit:6.8.0.202311291450-r")
    
    // 日志
    implementation("org.slf4j:slf4j-api:2.0.9")
    runtimeOnly("ch.qos.logback:logback-classic:1.4.14")
}

// 配置 IntelliJ Plugin
intellij {
    pluginName = "Cline Activity Monitor"
    version = "2025.1"
    type = "IC"
    
    downloadSources.set(true)
}

// 配置打包
tasks {
    patchPluginXml {
        pluginDescription.set("""
            Cline Activity Monitor - 监控 Cline AI 代码写入活动
        """.trimIndent())
    }
}
