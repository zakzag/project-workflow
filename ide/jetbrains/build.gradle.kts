import org.gradle.api.tasks.Sync

plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.10.5"
}

group = "com.projectworkflow"
version = "0.0.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        webstorm("2024.3")
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

val syncWebAssets by tasks.registering(Sync::class) {
    from(rootProject.file("../../packages/web/dist"))
    into(layout.buildDirectory.dir("generated/web-resources/web"))
}

sourceSets {
    main {
        resources {
            srcDir(layout.buildDirectory.dir("generated/web-resources"))
        }
    }
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(syncWebAssets)
}

intellijPlatform {
    instrumentCode = false
    buildSearchableOptions = false
    pluginConfiguration {
        id = "com.projectworkflow.jetbrains"
        name = "Project Workflow"
        version = project.version.toString()
        description = "Embeds the shared Project Workflow web panel into WebStorm and other JetBrains IDEs."
        vendor {
            name = "Project Workflow"
        }
        ideaVersion {
            sinceBuild = "243"
        }
    }
}
