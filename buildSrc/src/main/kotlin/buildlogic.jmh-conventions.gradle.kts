plugins {
    id("buildlogic.java-conventions")
}

val jmhMainClass = "org.openjdk.jmh.Main"

// Self-contained, runnable jar.
val benchmarksJar = tasks.register<Jar>("benchmarksJar") {
    group = LifecycleBasePlugin.BUILD_GROUP
    description = "Assembles a runnable benchmarks.jar with all runtime dependencies."

    archiveFileName = "benchmarks.jar"
    manifest {
        attributes("Main-Class" to jmhMainClass)
    }

    val runtimeClasspath = configurations.runtimeClasspath
    dependsOn(runtimeClasspath)
    from(sourceSets.main.map { it.output })
    from({ runtimeClasspath.get().map { zipTree(it) } })

    // Signatures of the original jars are invalid once repackaged
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
    // The jar runs from the classpath, a single dependency's module descriptor would be misleading
    exclude("module-info.class", "META-INF/versions/*/module-info.class")

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    // Service files would have to be merged, so fail rather than silently drop providers
    filesMatching("META-INF/services/**") {
        duplicatesStrategy = DuplicatesStrategy.FAIL
    }
}

tasks.register<JavaExec>("benchmark") {
    group = "benchmark"
    description = "Runs the JMH benchmarks. Pass JMH options with --args=\"...\"."

    classpath(benchmarksJar)
    mainClass = jmhMainClass
}
