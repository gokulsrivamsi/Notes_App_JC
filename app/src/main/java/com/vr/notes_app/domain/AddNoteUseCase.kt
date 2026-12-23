package com.vr.notes_app.domain

class AddNoteUseCase(private val repository: NoteRepository) {

    operator fun invoke(title: String, content: String) {
        repository.addNote(title, content)
    }
}
