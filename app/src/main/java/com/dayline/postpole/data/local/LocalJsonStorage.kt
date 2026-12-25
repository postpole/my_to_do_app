package com.dayline.postpole.data.local

import com.dayline.postpole.data.model.ApplicationState
import com.dayline.postpole.data.model.CURRENT_SCHEMA_VERSION
import com.dayline.postpole.data.model.defaultInitialLists
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption

data class LoadStateResult(
    val state: ApplicationState,
    val recoveredFromBackup: Boolean = false,
    val errorMessage: String? = null
)

class LocalJsonStorage(
    private val storageDir: File,
    private val json: Json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
) {
    private val mutex = Mutex()

    private val primaryFile: File get() = File(storageDir, "dayline_state.json")
    private val tempFile: File get() = File(storageDir, "dayline_state.json.tmp")
    private val backupFile: File get() = File(storageDir, "dayline_state.backup.json")

    suspend fun loadState(): LoadStateResult = mutex.withLock {
        withContext(Dispatchers.IO) {
            storageDir.mkdirs()

            if (!primaryFile.exists()) {
                val initial = ApplicationState(
                    schemaVersion = CURRENT_SCHEMA_VERSION,
                    tasks = emptyList(),
                    lists = defaultInitialLists(),
                    lastModifiedEpochMs = System.currentTimeMillis()
                )
                writeAtomicInternal(initial)
                return@withContext LoadStateResult(state = initial)
            }

            // Try primary file
            val primaryAttempt = runCatching {
                val raw = primaryFile.readText(Charsets.UTF_8)
                migrateIfNeeded(json.decodeFromString<ApplicationState>(raw))
            }
            if (primaryAttempt.isSuccess) {
                return@withContext LoadStateResult(state = primaryAttempt.getOrThrow())
            }

            // Preserve corrupted primary file (never silently delete user data)
            val timestamp = System.currentTimeMillis()
            val corruptedCopy = File(storageDir, "dayline_state.corrupted.$timestamp.json")
            runCatching { primaryFile.copyTo(corruptedCopy, overwrite = true) }

            // Try recovery snapshot
            if (backupFile.exists()) {
                val backupAttempt = runCatching {
                    val raw = backupFile.readText(Charsets.UTF_8)
                    migrateIfNeeded(json.decodeFromString<ApplicationState>(raw))
                }
                if (backupAttempt.isSuccess) {
                    val recovered = backupAttempt.getOrThrow()
                    writeAtomicInternal(recovered)
                    return@withContext LoadStateResult(
                        state = recovered,
                        recoveredFromBackup = true,
                        errorMessage = "Recovered from local backup snapshot after storage error."
                    )
                }
            }

            // Neither file readable: return clean state while keeping corrupted copy preserved on disk
            val fallback = ApplicationState(
                schemaVersion = CURRENT_SCHEMA_VERSION,
                tasks = emptyList(),
                lists = defaultInitialLists(),
                lastModifiedEpochMs = System.currentTimeMillis()
            )
            LoadStateResult(
                state = fallback,
                recoveredFromBackup = false,
                errorMessage = "Local data file could not be read. A copy was preserved as ${corruptedCopy.name}."
            )
        }
    }

    suspend fun saveState(state: ApplicationState): Result<Unit> = mutex.withLock {
        withContext(Dispatchers.IO) {
            runCatching {
                storageDir.mkdirs()
                // Save previous valid primary as recovery backup before overwriting
                if (primaryFile.exists() && primaryFile.length() > 0L) {
                    runCatching { primaryFile.copyTo(backupFile, overwrite = true) }
                }
                writeAtomicInternal(state)
            }
        }
    }

    suspend fun eraseAllFiles(): Result<Unit> = mutex.withLock {
        withContext(Dispatchers.IO) {
            runCatching {
                storageDir.listFiles()?.forEach { file ->
                    if (file.name.startsWith("dayline_state.")) {
                        file.delete()
                    }
                }
                val clean = ApplicationState(
                    schemaVersion = CURRENT_SCHEMA_VERSION,
                    tasks = emptyList(),
                    lists = defaultInitialLists(),
                    lastModifiedEpochMs = System.currentTimeMillis()
                )
                writeAtomicInternal(clean)
            }
        }
    }

    private fun writeAtomicInternal(state: ApplicationState) {
        val serialized = json.encodeToString(state)
        FileOutputStream(tempFile).use { fos ->
            fos.write(serialized.toByteArray(Charsets.UTF_8))
            fos.flush()
            fos.fd.sync()
        }
        try {
            Files.move(
                tempFile.toPath(),
                primaryFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        } catch (_: Exception) {
            Files.move(
                tempFile.toPath(),
                primaryFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING
            )
        }
    }

    private fun migrateIfNeeded(state: ApplicationState): ApplicationState {
        // Future schema migrations go here
        return if (state.schemaVersion < CURRENT_SCHEMA_VERSION) {
            state.copy(schemaVersion = CURRENT_SCHEMA_VERSION)
        } else {
            state
        }
    }
}
