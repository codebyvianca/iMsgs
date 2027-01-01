package com.msgs.ndev.app.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.msgs.ndev.app.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UpdateState {
    data object Hidden : UpdateState
    data class Available(val release: ReleaseInfo) : UpdateState
    data class PermissionRequired(val release: ReleaseInfo) : UpdateState
    data class Downloading(val release: ReleaseInfo, val progress: Float) : UpdateState
    data class Installing(val release: ReleaseInfo) : UpdateState
    data class Error(val release: ReleaseInfo, val message: String) : UpdateState
}

class UpdateController(
    private val context: Context,
    private val repository: UpdateRepository,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Hidden)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private var dismissedTagForSession: String? = null
    private var pendingResumeRelease: ReleaseInfo? = null
    private var downloadJob: Job? = null

    fun cleanupOldApks() {
        repository.cleanupOldApks()
    }

    fun checkForUpdates(manual: Boolean = false, onUpToDate: (() -> Unit)? = null, onFailure: ((String) -> Unit)? = null) {
        scope.launch {
            val result = repository.fetchLatestRelease()
            result.onSuccess { release ->
                if (release != null && SemVer.isNewer(release.tagName, BuildConfig.VERSION_NAME)) {
                    if (manual || dismissedTagForSession != release.tagName) {
                        _state.value = UpdateState.Available(release)
                    }
                } else if (manual) {
                    onUpToDate?.invoke()
                }
            }.onFailure { err ->
                if (manual) {
                    onFailure?.invoke(err.message ?: "Couldn't check for updates")
                }
            }
        }
    }

    fun dismissForSession() {
        val current = _state.value
        val tag = when (current) {
            is UpdateState.Available -> current.release.tagName
            is UpdateState.PermissionRequired -> current.release.tagName
            is UpdateState.Error -> current.release.tagName
            else -> null
        }
        if (tag != null) dismissedTagForSession = tag
        pendingResumeRelease = null
        downloadJob?.cancel()
        downloadJob = null
        _state.value = UpdateState.Hidden
    }

    fun startUpdate(release: ReleaseInfo) {
        if (!context.packageManager.canRequestPackageInstalls()) {
            pendingResumeRelease = release
            _state.value = UpdateState.PermissionRequired(release)
            return
        }
        pendingResumeRelease = null
        downloadJob?.cancel()
        _state.value = UpdateState.Downloading(release, 0f)
        downloadJob = scope.launch {
            val dl = repository.downloadApk(release) { progress ->
                _state.value = UpdateState.Downloading(release, progress)
            }
            dl.onSuccess { file ->
                _state.value = UpdateState.Installing(release)
                runCatching {
                    context.startActivity(repository.buildInstallIntent(file))
                }.onFailure { err ->
                    _state.value = UpdateState.Error(release, err.message ?: "Couldn't open installer")
                }
            }.onFailure { err ->
                _state.value = UpdateState.Error(release, err.message ?: "Download failed")
            }
        }
    }

    fun unknownSourcesSettingsIntent(): Intent =
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))

    fun onResume() {
        val pending = pendingResumeRelease ?: return
        if (context.packageManager.canRequestPackageInstalls()) {
            startUpdate(pending)
        }
    }
}
