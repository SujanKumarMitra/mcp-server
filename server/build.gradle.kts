plugins {
    `java-library`
    application
}

dependencies {
    implementation(project(":prompts"))
    implementation(project(":resources"))

    implementation("com.google.inject:guice:7.0.0")
    implementation("org.apache.logging.log4j:log4j-core:2.22.0")
    implementation("org.apache.logging.log4j:log4j-slf4j2-impl:2.22.0")

    compileOnly("org.projectlombok:lombok:1.18.42")
    annotationProcessor("org.projectlombok:lombok:1.18.42")
    
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.2")
    testImplementation("org.mockito:mockito-inline:5.2.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.8.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass.set("sujan.mcp.server.McpServerMain")
}

tasks.test {
    useJUnitPlatform()
}

tasks.named("build") {
    finalizedBy("standaloneJar")
}

tasks.register<Jar>("standaloneJar") {
    manifest {
        attributes["Main-Class"] = "sujan.mcp.server.McpServerMain"
        attributes["Implementation-Version"] = project.version
    }
    archiveBaseName.set("SujanMcpServer")
    archiveClassifier.set("standalone")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get().filter { it.name.endsWith("jar") }.map { zipTree(it) }
    })
}
