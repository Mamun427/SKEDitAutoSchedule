package com.example.ui.screens.recipients

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AutoScheduleApp
import com.example.data.model.RecipientEntity
import com.example.data.model.RecipientListEntity
import com.example.data.repository.RecipientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecipientListsUiState(
    val recipientLists: List<RecipientListEntity> = emptyList(),
    val recipients: List<RecipientEntity> = emptyList(),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val isCreatingList: Boolean = false,
    val isCreatingContact: Boolean = false
)

class RecipientListsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as AutoScheduleApp).database
    private val repo = RecipientRepository(db.recipientDao())

    private val _selectedCategory = MutableStateFlow("All")
    private val _searchQuery = MutableStateFlow("")
    private val _isCreatingList = MutableStateFlow(false)
    private val _isCreatingContact = MutableStateFlow(false)

    val uiState: StateFlow<RecipientListsUiState> = combine(
        repo.allRecipientLists,
        repo.allRecipients,
        _selectedCategory,
        _searchQuery,
        _isCreatingList
    ) { lists, contacts, category, search, isCreatingList ->
        val filtered = contacts.filter {
            (category == "All" || it.listCategory.equals(category, ignoreCase = true)) &&
            (search.isBlank() || it.name.contains(search, ignoreCase = true) || it.phoneNumber.contains(search) || it.email.contains(search, ignoreCase = true))
        }

        RecipientListsUiState(
            recipientLists = lists,
            recipients = filtered,
            selectedCategory = category,
            searchQuery = search,
            isCreatingList = isCreatingList,
            isCreatingContact = _isCreatingContact.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RecipientListsUiState()
    )

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun showCreateListDialog() {
        _isCreatingList.value = true
    }

    fun hideCreateListDialog() {
        _isCreatingList.value = false
    }

    fun createRecipientList(name: String, description: String, colorHex: String) {
        viewModelScope.launch {
            repo.insertRecipientList(
                RecipientListEntity(
                    listName = name,
                    description = description,
                    colorHex = colorHex
                )
            )
            _isCreatingList.value = false
        }
    }

    fun deleteRecipientList(list: RecipientListEntity) {
        viewModelScope.launch {
            repo.deleteRecipientList(list)
        }
    }

    fun addContact(name: String, phone: String, email: String, category: String, notes: String) {
        viewModelScope.launch {
            repo.insertRecipient(
                RecipientEntity(
                    name = name,
                    phoneNumber = phone,
                    email = email,
                    listCategory = category,
                    customNotes = notes
                )
            )
        }
    }

    fun deleteContact(contact: RecipientEntity) {
        viewModelScope.launch {
            repo.deleteRecipient(contact)
        }
    }
}
