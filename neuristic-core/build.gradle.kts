plugins {
    id("buildlogic.java-conventions")
}
description = "neuristic-core"

dependencies {
    testImplementation(libs.org.junit.jupiter.junit.jupiter.engine)
    testImplementation(libs.org.junit.jupiter.junit.jupiter.api)
    testImplementation(libs.org.assertj.assertj.core)
    testRuntimeOnly(libs.org.junit.platform.junit.platform.launcher)
    testImplementation(libs.com.github.lipinskipawel.game.engine)
}
