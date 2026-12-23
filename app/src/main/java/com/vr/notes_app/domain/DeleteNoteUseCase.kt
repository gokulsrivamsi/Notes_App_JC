package com.vr.notes_app.domain

class DeleteNoteUseCase (private val repository: NoteRepository){

    operator fun invoke(noteId: Int) {
        repository.deleteNote(noteId)
    }
}