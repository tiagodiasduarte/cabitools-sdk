package pt.tiagodiasduarte.cabitools.sdk.presentation.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import pt.tiagodiasduarte.cabitools.sdk.domain.common.Result
import pt.tiagodiasduarte.cabitools.sdk.domain.http.repository.IHttpLogsRepository
import pt.tiagodiasduarte.cabitools.sdk.presentation.mapper.toUi

/** One row of the logs list, already formatted. [status] is null when the call failed. */
internal data class LogItemUi(
    val id: Long,
    val method: String,
    val url: String,
    val time: String,
    val duration: String,
    val size: String?,
    val status: String?,
)

internal data class LogsUiState(
    val items: List<LogItemUi> = emptyList(),
    /** False until the first list arrives, so the empty message doesn't flash. */
    val loaded: Boolean = false,
    /** The stored logs couldn't be read. */
    val loadFailed: Boolean = false,
    /** Clearing failed; the screen shows a message once, then calls [LogsViewModel.onClearFailedShown]. */
    val clearFailed: Boolean = false,
)

internal class LogsViewModel(
    private val repository: IHttpLogsRepository,
    private val format: LogFormat = LogFormat(),
) : ViewModel() {

    private val clearFailed = MutableStateFlow(false)

    val uiState: StateFlow<LogsUiState> = combine(repository.observeLogs(), clearFailed) { logs, clearFailed ->
        when (logs) {
            is Result.Success -> LogsUiState(
                items = logs.data.map { it.toUi(format) },
                loaded = true,
                clearFailed = clearFailed,
            )
            is Result.Failure -> LogsUiState(loaded = true, loadFailed = true, clearFailed = clearFailed)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), LogsUiState())

    fun clear() {
        viewModelScope.launch {
            if (repository.clearLogs() is Result.Failure) clearFailed.value = true
        }
    }

    fun onClearFailedShown() {
        clearFailed.value = false
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(repository: IHttpLogsRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { LogsViewModel(repository) }
        }
    }
}
