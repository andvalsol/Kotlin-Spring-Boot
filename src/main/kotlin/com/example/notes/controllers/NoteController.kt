package com.example.notes.controllers

import com.example.notes.database.models.Note
import com.example.notes.database.models.toNoteResponse
import com.example.notes.database.repositories.NoteRepository
import org.bson.types.ObjectId
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

data class NoteRequest(
    val id: String?,
    val title: String,
    val content: String,
    val color: Long,
)

data class NoteResponse(
    val id: String,
    val title: String,
    val content: String,
    val color: Long,
    val createdAt: Instant,
)

@RestController
@RequestMapping("/notes") // https://localhost:8080/notes
class NoteController(
    private val noteRepository: NoteRepository
) {

    @PostMapping
    fun save(@RequestBody note: NoteRequest): NoteResponse {
        val ownerId = SecurityContextHolder.getContext().authentication!!.principal as String
        val note = Note(
            id = note.id?.let { ObjectId(it) } ?: ObjectId.get(),
            ownerId = ObjectId(ownerId),
            title = note.title,
            content = note.content,
            color = note.color,
            createdAt = Instant.now(),
        )

        return note.toNoteResponse()
    }

    @GetMapping
    fun findByOwnerId(@RequestParam(required = true) ownerId: String): List<NoteResponse> {
        val ownerId = SecurityContextHolder.getContext().authentication!!.principal as String
        val notes = noteRepository.findByOwnerId(ownerId = ObjectId(ownerId))
        return notes.map { it.toNoteResponse() }
    }

    @DeleteMapping(path = ["/{id}"]) // http://localhost:8080/notes/{someId}
    fun deleteById(@PathVariable id: String) {
        val ownerId = SecurityContextHolder.getContext().authentication!!.principal as String
        val note = noteRepository.findById(ObjectId(id)).orElseThrow { Exception("Note not found") }
        if (note.ownerId.toHexString() != ownerId) throw Exception("You're not owning this note")

        // The user is the owner of the note
        noteRepository.deleteById(ObjectId())
    }
}