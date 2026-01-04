plugins {
    `java-library`
}

dependencies {
    api(project(":core"))
    api(platform("software.amazon.awssdk:bom:2.21.29"))
    api("software.amazon.awssdk:dynamodb")
    api("software.amazon.awssdk:s3")

    compileOnly("org.projectlombok:lombok:1.18.42")
    annotationProcessor("org.projectlombok:lombok:1.18.42")
    
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.2")
    testImplementation("org.mockito:mockito-core:5.1.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
