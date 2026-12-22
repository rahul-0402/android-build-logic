package dev.rahulghag.buildlogic.abi

import com.github.difflib.DiffUtils
import com.github.difflib.UnifiedDiffUtils
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.workers.WorkAction
import org.gradle.workers.WorkParameters
import org.gradle.workers.WorkerExecutor

@CacheableTask
abstract class AbiCheckTask @Inject constructor(private val workers: WorkerExecutor) : DefaultTask() {
    // InputFiles rather than InputFile: a missing reference should reach the task and get a useful message.
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val reference: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val actual: RegularFileProperty

    @get:Classpath
    abstract val toolClasspath: ConfigurableFileCollection

    @get:Internal
    abstract val dumpTaskPath: Property<String>

    // An output, even an empty marker, lets Gradle skip the check when neither dump changed.
    @get:OutputFile
    abstract val result: RegularFileProperty

    init {
        result.convention(project.layout.buildDirectory.file("abi/check-result.txt"))
    }

    @TaskAction
    fun check() {
        if (!reference.get().asFile.exists()) {
            throw GradleException(
                "No reference ABI dump at ${reference.get().asFile}. Run `./gradlew ${dumpTaskPath.get()}` and commit it.",
            )
        }
        workers.classLoaderIsolation { classpath.from(toolClasspath) }.submit(CheckAction::class.java) {
            reference.set(this@AbiCheckTask.reference)
            actual.set(this@AbiCheckTask.actual)
            result.set(this@AbiCheckTask.result)
            dumpTask.set(dumpTaskPath)
        }
    }

    internal interface CheckParameters : WorkParameters {
        val reference: RegularFileProperty
        val actual: RegularFileProperty
        val result: RegularFileProperty
        val dumpTask: Property<String>
    }

    internal abstract class CheckAction : WorkAction<CheckParameters> {
        override fun execute() {
            val referenceFile = parameters.reference.get().asFile
            val expected = referenceFile.readLines()
            val actual = parameters.actual.get().asFile.readLines()
            val patch = DiffUtils.diff(expected, actual)
            if (patch.deltas.isNotEmpty()) {
                val diff = UnifiedDiffUtils.generateUnifiedDiff(referenceFile.name, "(compiled)", expected, patch, 3)
                throw GradleException(
                    buildString {
                        appendLine("The public ABI no longer matches ${referenceFile.name}:")
                        appendLine()
                        diff.forEach(::appendLine)
                        appendLine()
                        append(
                            "If the change is intended, run `./gradlew ${parameters.dumpTask.get()}` and commit the dump.",
                        )
                    },
                )
            }
            parameters.result.get().asFile.writeText("ok\n")
        }
    }
}
