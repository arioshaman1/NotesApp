package com.example.notesapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.domain.model.Note
import com.example.notesapp.domain.repository.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: NotesRepository) : ViewModel() {
    
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()
    
    private val _pinnedNotes = MutableStateFlow<List<Note>>(emptyList())
    val pinnedNotes: StateFlow<List<Note>> = _pinnedNotes.asStateFlow()
    
    private val _searchResults = MutableStateFlow<List<Note>>(emptyList())
    val searchResults: StateFlow<List<Note>> = _searchResults.asStateFlow()
    
    init {
        loadAllNotes()
        loadPinnedNotes()
    }
    
    private fun loadAllNotes() {
        viewModelScope.launch {
            repository.getAllNotes().collect { notes ->
                _notes.value = notes
            }
        }
    }
    
    private fun loadPinnedNotes() {
        viewModelScope.launch {
            repository.getPinnedNotes().collect { notes ->
                _pinnedNotes.value = notes
            }
        }
    }
    
    fun createNote(title: String, content: String, color: Long, tags: List<String>) {
        viewModelScope.launch {
            val newNote = Note(
                title = title,
                content = content,
                color = color,
                tags = tags
            )
            repository.insertNote(newNote)
        }
    }
    
    fun updateNote(note: Note) {
        viewModelScope.launch {
            repository.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }
    
    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
        }
    }
    
    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }
    
    fun searchNotes(query: String) {
        viewModelScope.launch {
            repository.searchNotes(query).collect { results ->
                _searchResults.value = results
            }
        }
    }
}