plugins {
    id("buildlogic.java-conventions")
}
description = "neuristic-example"

dependencies {
    api(project(":neuristic-core"))
    api(libs.com.github.lipinskipawel.game.engine)

    testImplementation(libs.org.junit.jupiter.junit.jupiter.engine)
    testImplementation(libs.org.junit.jupiter.junit.jupiter.api)
    testImplementation(libs.org.assertj.assertj.core)
    testRuntimeOnly(libs.org.junit.platform.junit.platform.launcher)
}
