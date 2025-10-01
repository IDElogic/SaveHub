package se.android.savehub.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import se.android.savehub.data.Repository
import se.android.savehub.data.SavedItem

class SaveViewModel(application: Application) : AndroidViewModel(application) {
    val repository = Repository(application.applicationContext) // Public for debug

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState

    fun saveWebItem(userId: Long, url: String) {
        viewModelScope.launch {
            _saveState.value = SaveState.Loading
            val item = repository.saveWebItem(userId, url)
            _saveState.value = if (item != null) SaveState.Success else SaveState.Error("Failed to save item. Check network or URL.")
        }
    }

    fun getSavedItems(userId: Long): Flow<List<SavedItem>> = repository.getSavedItems(userId)

    suspend fun getItemById(itemId: Long): SavedItem? = repository.getItemById(itemId)

    fun searchItems(userId: Long, query: String): Flow<List<SavedItem>> = repository.searchItems(userId, query)
}

sealed class SaveState {
    object Idle : SaveState()
    object Loading : SaveState()
    object Success : SaveState()
    data class Error(val message: String) : SaveState()
}
/*import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import se.android.savehub.data.Repository
import se.android.savehub.data.SavedItem

class SaveViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = Repository(application.applicationContext)

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState

    fun saveWebItem(userId: Long, url: String) {
        viewModelScope.launch {
            _saveState.value = SaveState.Loading
            val item = repository.saveWebItem(userId, url)
            _saveState.value = if (item != null) SaveState.Success else SaveState.Error("Failed to save item")
        }
    }

    fun getSavedItems(userId: Long): Flow<List<SavedItem>> = repository.getSavedItems(userId)

    suspend fun getItemById(itemId: Long): SavedItem? = repository.getItemById(itemId)

    fun searchItems(userId: Long, query: String): Flow<List<SavedItem>> = repository.searchItems(userId, query)

    // Future: Add functions for todo/note, with premium check
    // if (!repository.isPremium(userId)) { _saveState.value = SaveState.Error("Premium required") }
}

sealed class SaveState {
    object Idle : SaveState()
    object Loading : SaveState()
    object Success : SaveState()
    data class Error(val message: String) : SaveState()
}*/