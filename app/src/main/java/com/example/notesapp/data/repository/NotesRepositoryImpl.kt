package com.example.notesapp.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.notesapp.domain.model.Note
import com.example.notesapp.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

private val Context.dataStore by preferencesDataStore(name = "notes_store")

class NotesRepositoryImpl(private val context: Context) : NotesRepository {
    
    private val notesKey = stringPreferencesKey("notes_list")
    
    override fun getAllNotes(): Flow<List<Note>> = context.dataStore.data.map { preferences ->
        val notesJson = preferences[notesKey] ?: "[]"
        try {
            Json.decodeFromString<List<Note>>(notesJson)
                .sortedByDescending { it.updatedAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getNoteById(id: String): Note? {
        // getAllNotes() : Flow<List<Note>>
        return getAllNotes()
            .first()                // Flow<List<Note>> -> List<Note>
            .find { it.id == id }   // List<Note> -> Note?
    }
    
    override suspend fun insertNote(note: Note) {
        context.dataStore.edit { preferences ->
            val currentNotes = getAllNotesSync(preferences)
            val updatedNotes = currentNotes + note
            preferences[notesKey] = Json.encodeToString(updatedNotes)
        }
    }
    
    override suspend fun updateNote(note: Note) {
        context.dataStore.edit { preferences ->
            val currentNotes = getAllNotesSync(preferences)
            val updatedNotes = currentNotes.map { 
                if (it.id == note.id) note else it 
            }
            preferences[notesKey] = Json.encodeToString(updatedNotes)
        }
    }
    
    override suspend fun deleteNote(id: String) {
        context.dataStore.edit { preferences ->
            val currentNotes = getAllNotesSync(preferences)
            val updatedNotes = currentNotes.filter { it.id != id }
            preferences[notesKey] = Json.encodeToString(updatedNotes)
        }
    }
    
    override suspend fun deleteAllNotes() {
        context.dataStore.edit { preferences ->
            preferences[notesKey] = "[]"
        }
    }
    
    override fun getPinnedNotes(): Flow<List<Note>> = context.dataStore.data.map { preferences ->
        val notesJson = preferences[notesKey] ?: "[]"
        try {
            Json.decodeFromString<List<Note>>(notesJson)
                .filter { it.isPinned }
                .sortedByDescending { it.updatedAt }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override fun searchNotes(query: String): Flow<List<Note>> = context.dataStore.data.map { preferences ->
        val notesJson = preferences[notesKey] ?: "[]"
        try {
            Json.decodeFromString<List<Note>>(notesJson)
                .filter { note ->
                    note.title.contains(query, ignoreCase = true) ||
                    note.content.contains(query, ignoreCase = true) ||
                    note.tags.any { it.contains(query, ignoreCase = true) }
                }
                .sortedByDescending { it.updatedAt }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private suspend fun getAllNotesSync(preferences: androidx.datastore.preferences.core.Preferences): List<Note> {
        val notesJson = preferences[notesKey] ?: "[]"
        return try {
            Json.decodeFromString<List<Note>>(notesJson)
        } catch (e: Exception) {
            emptyList()
        }
    }
}