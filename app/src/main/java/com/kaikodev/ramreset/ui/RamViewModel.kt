package com.kaikodev.ramreset.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kaikodev.ramreset.data.HistoryEntry
import com.kaikodev.ramreset.data.HistoryStore
import com.kaikodev.ramreset.data.ResetResult
import com.kaikodev.ramreset.data.SystemRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RamViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = SystemRepository(app)
    private val store = HistoryStore(app)

    private val _snapshot = MutableStateFlow(repository.readSnapshot())
    val snapshot = _snapshot.asStateFlow()

    private val _history = MutableStateFlow(store.load())
    val history = _history.asStateFlow()

    private val _result = MutableStateFlow<ResetResult?>(null)
    val result = _result.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()

    private val _gameProfile = MutableStateFlow(false)
    val gameProfile = _gameProfile.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    fun setGameProfile(enabled: Boolean) {
        _gameProfile.value = enabled
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { repository.readSnapshot() }
                .onSuccess { _snapshot.value = it }
                .onFailure {
                    _message.value = "Não foi possível atualizar uma das leituras do sistema."
                }
        }
    }

    fun smartReset() {
        if (_busy.value) return
        _busy.value = true
        _message.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val before = repository.readSnapshot()
                val removedBytes = repository.clearOnlyOwnCache()
                val after = repository.readSnapshot()

                val report = ResetResult(
                    before = before,
                    after = after,
                    deletedCacheBytes = removedBytes,
                    actions = listOf(
                        "Memória e estado do Android medidos antes e depois.",
                        "Arquivos temporários removidos apenas dos caches deste aplicativo.",
                        "Dados pessoais, documentos e arquivos de outros aplicativos preservados."
                    ),
                    limitations = listOf(
                        "A limpeza não libera uma quantidade previsível de RAM.",
                        "O Android continua responsável por gerenciar processos e memória.",
                        "O cache privado de outros apps só pode ser gerenciado pelo sistema ou pelo usuário."
                    )
                )

                _result.value = report
                _snapshot.value = after
                store.add(
                    HistoryEntry(
                        time = after.timeMillis,
                        availableBefore = before.availableRam,
                        availableAfter = after.availableRam,
                        cacheDeleted = removedBytes,
                        pressure = after.pressure.name
                    )
                )
                _history.value = store.load()
                _message.value = "Limpeza segura concluída. Cache removido deste aplicativo: " +
                    removedBytes + " bytes."
            } catch (_: Exception) {
                _message.value = "A operação foi interrompida por uma falha de leitura ou acesso."
            } finally {
                _busy.value = false
            }
        }
    }

    fun clearHistory() {
        store.clear()
        _history.value = emptyList()
    }
}
