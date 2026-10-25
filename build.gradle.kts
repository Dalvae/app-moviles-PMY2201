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
    jvmToolchain(17)
}

application {
    mainClass.set("MainKt")
}
