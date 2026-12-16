import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.3.20"
}

repositories {
    mavenCentral()
}

// Egen kildemappe for fasiten (src/fasit/kotlin), slik at oppgavene og fasiten holdes adskilt.
sourceSets {
    create("fasit") {
        compileClasspath += sourceSets.main.get().output
        runtimeClasspath += sourceSets.main.get().output
    }
}
val fasitImplementation: Configuration by configurations.getting {
    extendsFrom(configurations.implementation.get())
}
configurations["fasitRuntimeOnly"].extendsFrom(configurations.runtimeOnly.get())

dependencies {
    implementation("org.postgresql:postgresql:42.7.5")
    implementation("org.mongodb:mongodb-driver-kotlin-sync:5.5.1")
    implementation("org.neo4j.driver:neo4j-java-driver:5.28.5")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

val utf8 = listOf("-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8")

tasks.register<JavaExec>("sjekk") {
    group = "workshop"
    description = "Sjekker svarene dine mot databasene. Bruk -Poppgave=N for å sjekke én oppgave."
    classpath = sourceSets["fasit"].runtimeClasspath
    mainClass.set("workshop.SjekkKt")
    workingDir = projectDir
    jvmArgs(utf8)
    args(listOfNotNull(project.findProperty("oppgave")?.toString()))
}

tasks.register<JavaExec>("sjekkOppsett") {
    group = "workshop"
    description = "Kjører fasiten mot databasene for å bekrefte at oppsettet og dataene er i orden."
    classpath = sourceSets["fasit"].runtimeClasspath
    mainClass.set("workshop.SjekkKt")
    workingDir = projectDir
    jvmArgs(utf8)
    args("--fasit")
}

tasks.register<JavaExec>("genererSeed") {
    group = "workshop"
    description = "Genererer seed-filene i seed/ fra data/*.csv."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("workshop.seed.GenererSeedKt")
    workingDir = projectDir
    jvmArgs(utf8)
}
