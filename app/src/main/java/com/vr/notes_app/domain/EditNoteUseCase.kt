package com.vr.notes_app.domain

class EditNoteUseCase(private val repository: NoteRepository) {

    operator fun invoke(note: Note) {
        repository.editNote(note)
    }
}