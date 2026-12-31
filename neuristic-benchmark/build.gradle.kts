plugins {
    id("buildlogic.jmh-conventions")
}
description = "neuristic-benchmark"

dependencies {
    api(project(":neuristic-core"))
    api(libs.org.openjdk.jmh.jmh.core)
    annotationProcessor(libs.org.openjdk.jmh.jmh.generator.annprocess)
}
