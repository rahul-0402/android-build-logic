package dev.rahulghag.buildlogic.abi

import java.io.File
import java.io.InputStream
import java.util.jar.JarFile
import javax.inject.Inject
import kotlinx.validation.api.dump
import kotlinx.validation.api.filterOutNonPublic
import kotlinx.validation.api.loadApiFromJvmClasses
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.Directory
import org.gradle.api.file.RegularFile
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.workers.WorkAction
import org.gradle.workers.WorkParameters
import org.gradle.workers.WorkerExecutor

@CacheableTask
abstract class AbiDumpTask @Inject constructor(private val workers: WorkerExecutor) : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val classDirs: ListProperty<Directory>

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val classJars: ListProperty<RegularFile>

    @get:Classpath
    abstract val toolClasspath: ConfigurableFileCollection

    @get:OutputFile
    abstract val dumpFile: RegularFileProperty

    @TaskAction
    fun dump() {
        // Isolated so the validator's ASM and kotlin-metadata versions can't clash with the ones AGP and KGP load.
        workers.classLoaderIsolation { classpath.from(toolClasspath) }.submit(DumpAction::class.java) {
            classDirs.from(this@AbiDumpTask.classDirs)
            classJars.from(this@AbiDumpTask.classJars)
            dumpFile.set(this@AbiDumpTask.dumpFile)
        }
    }

    internal interface DumpParameters : WorkParameters {
        val classDirs: ConfigurableFileCollection
        val classJars: ConfigurableFileCollection
        val dumpFile: RegularFileProperty
    }

    internal abstract class DumpAction : WorkAction<DumpParameters> {
        override fun execute() {
            val jars = parameters.classJars.files.map(::JarFile)
            try {
                val classes = parameters.classDirs.files.asSequence().flatMap(::classFilesIn) +
                    jars.asSequence().flatMap(::classFilesIn)
                val api = classes.loadApiFromJvmClasses().filterOutNonPublic()
                parameters.dumpFile.get().asFile.bufferedWriter().use { api.dump(it) }
            } finally {
                jars.forEach(JarFile::close)
            }
        }

        private fun classFilesIn(dir: File): Sequence<InputStream> = dir.walkTopDown()
            .filter { it.isFile && isApiCandidate(it.name) }
            .sortedBy { it.relativeTo(dir).invariantSeparatorsPath }
            .map { it.inputStream() }

        private fun classFilesIn(jar: JarFile): Sequence<InputStream> = jar.entries().asSequence()
            .filter { !it.isDirectory && isApiCandidate(it.name.substringAfterLast('/')) }
            .sortedBy { it.name }
            .map { jar.getInputStream(it) }
    }
}

/**
 * Generated classes that are public in bytecode but aren't API anyone calls: R and BuildConfig are rebuilt by the
 * consuming app, and Compose's lambda holders change shape whenever a composable gains or loses a lambda.
 */
internal fun isApiCandidate(fileName: String): Boolean {
    if (!fileName.endsWith(".class") || fileName == "module-info.class") return false
    val className = fileName.removeSuffix(".class")
    return className != "R" &&
        !className.startsWith("R$") &&
        className != "BuildConfig" &&
        !className.startsWith("ComposableSingletons$")
}
