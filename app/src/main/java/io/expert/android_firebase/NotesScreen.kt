package io.expert.android_firebase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class Note(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val userId: String = ""
)

@Composable
fun NotesScreen(onLogout: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val uid = auth.currentUser?.uid ?: ""

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf(listOf<Note>()) }
    var error by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }

    // Escucha los cambios de las notas del usuario en tiempo real
    DisposableEffect(uid) {
        val registration = db.collection("notes")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    error = e.message ?: "Error al leer las notas"
                    return@addSnapshotListener
                }
                notes = snapshot?.documents
                    ?.mapNotNull { doc -> doc.toObject(Note::class.java)?.copy(id = doc.id) }
                    ?.sortedBy { it.title.lowercase() }
                    ?: emptyList()
            }
        onDispose { registration.remove() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Mis notas", style = MaterialTheme.typography.headlineMedium)
            TextButton(onClick = {
                auth.signOut()
                onLogout()
            }) { Text("Salir") }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Contenido") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    val id = editingId
                    if (id == null) {
                        db.collection("notes").add(
                            hashMapOf(
                                "title" to title.trim(),
                                "content" to content.trim(),
                                "userId" to uid
                            )
                        ).addOnFailureListener { error = it.message ?: "Error al guardar" }
                    } else {
                        db.collection("notes").document(id).update(
                            mapOf(
                                "title" to title.trim(),
                                "content" to content.trim()
                            )
                        ).addOnFailureListener { error = it.message ?: "Error al actualizar" }
                    }
                    title = ""
                    content = ""
                    editingId = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (editingId == null) "Guardar nota" else "Actualizar nota") }

        if (editingId != null) {
            TextButton(onClick = {
                title = ""
                content = ""
                editingId = null
            }) { Text("Cancelar edición") }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes, key = { it.id }) { note ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(note.title, style = MaterialTheme.typography.titleMedium)
                            if (note.content.isNotEmpty()) Text(note.content)
                        }
                        TextButton(onClick = {
                            title = note.title
                            content = note.content
                            editingId = note.id
                        }) { Text("Editar") }
                        TextButton(onClick = {
                            db.collection("notes").document(note.id).delete()
                        }) { Text("Borrar") }
                    }
                }
            }
        }
    }
}