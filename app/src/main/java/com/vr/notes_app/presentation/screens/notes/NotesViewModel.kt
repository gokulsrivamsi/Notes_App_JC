package com.vr.notes_app.presentation.screens.notes

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vr.notes_app.data.TestNoteRepositoryImpl
import com.vr.notes_app.domain.AddNoteUseCase
import com.vr.notes_app.domain.DeleteNoteUseCase
import com.vr.notes_app.domain.EditNoteUseCase
import com.vr.notes_app.domain.GetAllNotesUseCase
import com.vr.notes_app.domain.GetNoteUseCase
import com.vr.notes_app.domain.Note
import com.vr.notes_app.domain.SearchNoteUseCase
import com.vr.notes_app.domain.SwitchPinnedStatusUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel : ViewModel() {
    private val repository = TestNoteRepositoryImpl

    private val addNotesUseCase = AddNoteUseCase(repository)
    private val editNotesUserCase = EditNoteUseCase(repository)
    private val deleteUserCase = DeleteNoteUseCase(repository)
    private val getAllNotesUserCase = GetAllNotesUseCase(repository)
    private val getNoteUserCase = GetNoteUseCase(repository)
    private val searchNotesUserCase = SearchNoteUseCase(repository)
    private val switchPinnedNotesUserCase = SwitchPinnedStatusUseCase(repository)

    private val _state = MutableStateFlow(NotesSearchScreen())
    val state = _state.asStateFlow()

    private val query = MutableStateFlow("")


    init {
        addSomeNotes()
        query
            .onEach { input ->
                _state.update { it.copy(query = input) }
            }
            .flatMapLatest { input ->
                if (input.isBlank()) {
                    getAllNotesUserCase()
                } else {
                    searchNotesUserCase(input)
                }
            }
            .onEach { notes ->
                val pinnedNotes = notes.filter { it.isPinned }
                val otherNotes = notes.filter { !it.isPinned }
                _state.update { it.copy(pinnedNotes = pinnedNotes, otherNotes = otherNotes) }
            }
            .launchIn(viewModelScope)
    }

    // TODO: Don't forget to remove
    private fun addSomeNotes() {
        viewModelScope.launch {
            repeat(40) {
                addNotesUseCase("title $it title $it title $it title $it title $it title $it title $it title $it title $it title $it",
                    content = "Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it Content $it ")
            }
        }
    }

    fun processCommand(command: NotesCommands) {
        viewModelScope.launch {
            when (command) {
                is NotesCommands.DeleteNote -> {
                    deleteUserCase(command.noteId)
                }

                is NotesCommands.EditeNote -> {
                    val note = getNoteUserCase(command.note.id)
                    val title = note.title
                    editNotesUserCase(note.copy(title = "$title Edited"))
                }

                is NotesCommands.InputSearchQuery -> {
                    query.update {
                        command.query.trim()
                    }
                }

                is NotesCommands.SwitchPinnedStatus -> {
                    switchPinnedNotesUserCase(command.noteId)
                }
            }
        }
    }
}

sealed interface NotesCommands {
    data class InputSearchQuery(val query: String) : NotesCommands
    data class SwitchPinnedStatus(val noteId: Int) : NotesCommands

    data class DeleteNote(val noteId: Int) : NotesCommands
    data class EditeNote(val note: Note) : NotesCommands

}

data class NotesSearchScreen(
    val query: String = "",
    val pinnedNotes: List<Note> = listOf(),
    val otherNotes: List<Note> = listOf()
)