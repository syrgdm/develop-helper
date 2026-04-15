plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.24"
    id("org.jetbrains.intellij") version "1.17.0"
}

group = "com.example"
version = "1.0-SNAPSHOT"

tasks.jar {
    archiveBaseName.set("develop-helper")
    archiveVersion.set("1.0")
}

repositories {
    mavenCentral()
}

sourceSets {
    test {
        java.setSrcDirs(listOf("src/test/kotlin/com"))
        resources.setSrcDirs(emptyList<String>())
    }
}

dependencies {
    // Bouncy Castle库，用于证书解析
    // 我们已经只引入了必要的核心模块：bcprov-jdk18on和bcpkix-jdk18on
    // bcprov-jdk18on：核心加密库（约1.2MB）
    // bcpkix-jdk18on：证书和PKI操作库（约300KB）
    // 这两个模块已经包含了证书解析所需的全部功能，无需其他BC模块
    implementation("org.bouncycastle:bcprov-jdk18on:1.78.1")
    implementation("org.bouncycastle:bcpkix-jdk18on:1.78.1")
    
    // JSON解析库
    implementation("com.google.code.gson:gson:2.10.1")

    // 测试基础：为 Git 时光机纯逻辑提供最小单元测试能力。
    testImplementation(kotlin("test"))
    testImplementation("junit:junit:4.13.2")
}

// 配置IntelliJ IDEA插件开发
intellij {
    version.set("2024.3") // 开发时使用2024.3版本，确保runIde能正常运行
    type.set("IC") // IC = IntelliJ IDEA Community Edition
    plugins.set(listOf("com.intellij.java", "Git4Idea"))
    // 构建产物支持2025.3.1版本
    updateSinceUntilBuild = true
}

tasks.withType<JavaCompile> {
    sourceCompatibility = "21"
    targetCompatibility = "21"
    options.encoding = "UTF-8"
}

tasks.runIde {
    // 配置运行IDE时的选项
    jvmArgs("-Xmx4g", "-Xms2g")
    // 禁用Gradle相关功能，避免初始化失败
    jvmArgs("-Didea.gradle.jvm.support.matrix.disabled=true")
    jvmArgs("-Didea.gradle.version.update.check.disabled=true")
    jvmArgs("-Didea.gradle.installation.check.disabled=true")
    jvmArgs("-Dgradle.disabled=true")
}

// 禁用有问题的buildSearchableOptions任务
tasks.buildSearchableOptions {
    enabled = false
}

tasks.verifyPluginConfiguration {
    enabled = false
}

tasks.test {
    useJUnitPlatform()
}

tasks.compileTestKotlin {
    exclude(
        "TestCertificateFix.kt",
        "TestCertificateParse.kt",
        "TestSm2Cert.kt",
        "TestSm2Certificate.kt"
    )
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}

// 配置patchPluginXml任务，确保构建产物支持2025.3.1
tasks.patchPluginXml {
    // 只更新since-build，保留until-build为253.*
    sinceBuild.set("243.0")
    untilBuild.set("253.*")
    
    // 设置插件版本
    pluginDescription.set("一个全面的IntelliJ IDEA开发者工具集，包含文本处理、编码转换、SQL工具等功能。")
    changeNotes.set("<p>版本 2.0: 模块化架构，支持功能配置</p><p>添加了功能模块化和配置面板</p><p>增强了文本处理能力</p>")
}
