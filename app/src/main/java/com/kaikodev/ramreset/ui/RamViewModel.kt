package com.kaikodev.ramreset.ui
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kaikodev.ramreset.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RamViewModel(app:Application):AndroidViewModel(app){
 private val repository=SystemRepository(app);private val store=HistoryStore(app)
 private val _snapshot=MutableStateFlow(repository.readSnapshot());val snapshot=_snapshot.asStateFlow()
 private val _history=MutableStateFlow(store.load());val history=_history.asStateFlow()
 private val _result=MutableStateFlow<ResetResult?>(null);val result=_result.asStateFlow()
 private val _busy=MutableStateFlow(false);val busy=_busy.asStateFlow()
 private val _gameProfile=MutableStateFlow(false);val gameProfile=_gameProfile.asStateFlow()
 fun setGameProfile(enabled:Boolean){_gameProfile.value=enabled}
 fun refresh(){viewModelScope.launch(Dispatchers.IO){_snapshot.value=repository.readSnapshot()}}
 fun smartReset(){
  if(_busy.value)return
  viewModelScope.launch(Dispatchers.IO){
   _busy.value=true
   val before=repository.readSnapshot();val deleted=repository.clearOnlyOwnCache();val after=repository.readSnapshot()
   val report=ResetResult(before,after,deleted,
    listOf("Medições do Android coletadas antes e depois.","Cache privado deste aplicativo contabilizado e limpeza seletiva executada.","Nenhum processo de outro aplicativo foi encerrado."),
    listOf("A variação de RAM também depende do Android e de outros processos.","Limpar o cache próprio não garante aumento da RAM disponível.","O gerenciamento de memória permanece sob controle do Android."))
   _result.value=report;_snapshot.value=after
   store.add(HistoryEntry(after.timeMillis,before.availableRam,after.availableRam,deleted,after.pressure.name))
   _history.value=store.load();_busy.value=false
  }
 }
 fun clearHistory(){store.clear();_history.value=emptyList()}
}
