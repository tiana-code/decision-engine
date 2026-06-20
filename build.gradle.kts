// SPDX-License-Identifier: BUSL-1.1
// SPDX-FileCopyrightText: 2026 FinCore Engine Authors

import com.diffplug.gradle.spotless.SpotlessExtension
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "2.0.21"
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
    id("com.diffplug.spotless") version "7.0.4"
    jacoco
    `java-library`
    `maven-publish`
}

group = "com.fincore"
version = "0.1.0"
description = "FinCore Decision Engine: a typed JSON predicate DSL, fail-closed parser, and deterministic evaluator"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation("com.fasterxml.jackson.core:jackson-databind:2.22.0")

    testImplementation("io.kotest:kotest-assertions-core:5.9.1")
    testImplementation("io.kotest:kotest-property:5.9.1")
    testImplementation("io.kotest:kotest-runner-junit5:5.9.1")
    testImplementation("io.mockk:mockk:1.13.13")
}

java {
    withSourcesJar()
    withJavadocJar()
}

configure<SpotlessExtension> {
    kotlin {
        target("src/**/*.kt")
        targetExclude("**/build/**")
        ktlint("1.5.0")
        endWithNewline()
    }
    kotlinGradle {
        ktlint("1.5.0")
        endWithNewline()
    }
}

configure<DetektExtension> {
    config.setFrom(files("$rootDir/detekt.yml"))
    buildUponDefaultConfig = true
    allRules = false
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xjvm-default=all")
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

tasks.test {
    useJUnitPlatform()
    jvmArgs(
        "--add-opens",
        "java.base/java.lang=ALL-UNNAMED",
        "--add-opens",
        "java.base/java.util=ALL-UNNAMED",
    )
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
            groupId = "com.fincore"
            artifactId = "decision-engine"
            version = project.version.toString()
            pom {
                name.set("FinCore Decision Engine")
                description.set(
                    "Typed JSON predicate DSL, fail-closed parser and deterministic evaluator. " +
                        "Embeddable on the JVM with no framework dependencies.",
                )
                url.set("https://github.com/tiana-code/decision-engine")
                licenses {
                    license {
                        name.set("Business Source License 1.1")
                        url.set("https://github.com/tiana-code/decision-engine/blob/main/LICENSE")
                    }
                }
                developers {
                    developer {
                        id.set("tiana-code")
                        name.set("Tiana")
                    }
                }
                scm {
                    connection.set("scm:git:https://github.com/tiana-code/decision-engine.git")
                    developerConnection.set("scm:git:ssh://git@github.com/tiana-code/decision-engine.git")
                    url.set("https://github.com/tiana-code/decision-engine")
                }
            }
        }
    }
}
