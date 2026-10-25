plugins {
    kotlin("jvm") version "2.0.21"
    application
}

group = "cl.duoc"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("MainKt")
}

// para que ./gradlew run deje escribir en la consola
tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}
