plugins {
    `java-library`
}

dependencies {
    api("io.modelcontextprotocol.sdk:mcp:0.17.0")
    api("org.jspecify:jspecify:1.0.0")
    api("com.fasterxml.jackson.core:jackson-databind:2.16.1")
    api("org.slf4j:slf4j-api:2.0.9")
    
    compileOnly("org.projectlombok:lombok:1.18.42")
    annotationProcessor("org.projectlombok:lombok:1.18.42")
    
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
