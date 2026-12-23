package com.vr.notes_app.domain

import kotlinx.coroutines.flow.Flow

interface NoteRepository {

    fun addNote(title: String, content: String)

    fun deleteNote(noteId: Int)

    fun editNote(note: Note)

    fun getAllNotes(): Flow<List<Note>>

    fun getNote(noteId: Int): Note

    fun searchNotes(query: String): Flow<List<Note>>

    fun switchPinnedStatus(noteId: Int)
}