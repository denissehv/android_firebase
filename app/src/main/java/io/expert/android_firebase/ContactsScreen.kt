package io.expert.android_firebase

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

data class Contact(
    val id: String = "",
    val name: String = "",
    val phone: String = ""
)

@Composable
fun ContactsScreen() {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val ref = remember(uid) {
        FirebaseDatabase.getInstance().getReference("contacts").child(uid)
    }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var contacts by remember { mutableStateOf(listOf<Contact>()) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf("") }

    // Escucha los cambios de los contactos del usuario en tiempo real
    DisposableEffect(ref) {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                contacts = snapshot.children.mapNotNull { child ->
                    child.getValue(Contact::class.java)?.copy(id = child.key ?: "")
                }.sortedBy { it.name.lowercase() }
            }

            override fun onCancelled(e: DatabaseError) {
                error = e.message
            }
        }
        ref.addValueEventListener(listener)
        onDispose { ref.removeEventListener(listener) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Teléfono") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                if (name.isNotBlank()) {
                    val data = mapOf("name" to name.trim(), "phone" to phone.trim())
                    val id = editingId
                    if (id == null) {
                        AnalyticsManager.logContactAction("crear")
                        ref.push().setValue(data)
                            .addOnFailureListener { error = it.message ?: "Error al guardar" }
                    } else {
                        AnalyticsManager.logContactAction("actualizar")
                        ref.child(id).updateChildren(data)
                            .addOnFailureListener { error = it.message ?: "Error al actualizar" }
                    }
                    name = ""
                    phone = ""
                    editingId = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (editingId == null) "Guardar contacto" else "Actualizar contacto") }

        if (editingId != null) {
            TextButton(onClick = {
                name = ""
                phone = ""
                editingId = null
            }) { Text("Cancelar edición") }
        }

        if (error.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(contacts, key = { it.id }) { contact ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(contact.name, style = MaterialTheme.typography.titleMedium)
                            if (contact.phone.isNotEmpty()) Text(contact.phone)
                        }
                        TextButton(onClick = {
                            name = contact.name
                            phone = contact.phone
                            editingId = contact.id
                        }) { Text("Editar") }
                        TextButton(onClick = {
                            AnalyticsManager.logContactAction("borrar")
                            ref.child(contact.id).removeValue()
                        }) { Text("Borrar") }
                    }
                }
            }
        }
    }
}