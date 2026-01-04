plugins {
    java
}

allprojects {
    group = "sujan-mcp"
    version = "1.0.0"
}

subprojects {
    apply(plugin = "java")
    
    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(17))
        }
    }
    
    repositories {
        mavenCentral()
    }
}

defaultTasks("clean", "build")
