package com.example.clase7.ui.theme

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.clase7.models.ReportModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

@Composable
fun ReportsScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val storage = FirebaseStorage.getInstance()

    var curso by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var semestre by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var comentarios by remember { mutableStateOf("") }
    var fileUri by remember { mutableStateOf<Uri?>(null) }
    var fileName by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }


    val pickFile = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        fileUri = uri
        fileName = uri?.lastPathSegment
    }


    fun guardarReporte() {
        val uid = auth.currentUser?.uid ?: return
        if (curso.isBlank() || anio.isBlank() || semestre.isBlank() || fecha.isBlank()) {
            Toast.makeText(navController.context, "Completa todos los campos obligatorios", Toast.LENGTH_SHORT).show()
            return
        }
        guardando = true

        fun guardarEnFirestore(url: String?) {
            val reporte = ReportModel(
                curso = curso,
                anio = anio.toIntOrNull() ?: 0,
                semestre = semestre.toIntOrNull() ?: 1,
                fecha = fecha,
                comentarios = comentarios,
                archivoUrl = url,
                createdByUid = uid
            )
            db.collection("reports").add(reporte)
                .addOnSuccessListener {
                    guardando = false
                    Toast.makeText(navController.context, "Informe guardado", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
                .addOnFailureListener {
                    guardando = false
                    Toast.makeText(navController.context, "Error guardando", Toast.LENGTH_SHORT).show()
                }
        }

        val uri = fileUri
        if (uri != null) {
            val path = "reports/$uid/${System.currentTimeMillis()}_${fileName ?: "archivo"}"
            val ref = storage.reference.child(path)
            ref.putFile(uri)
                .continueWithTask { ref.downloadUrl }
                .addOnSuccessListener { url -> guardarEnFirestore(url.toString()) }
                .addOnFailureListener {
                    guardando = false
                    Toast.makeText(navController.context, "Error subiendo archivo", Toast.LENGTH_SHORT).show()
                }
        } else {
            guardarEnFirestore(null)
        }
    }


    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value = curso, onValueChange = { curso = it }, label = { Text("Curso") })
        OutlinedTextField(value = anio, onValueChange = { anio = it }, label = { Text("Año") })
        OutlinedTextField(value = semestre, onValueChange = { semestre = it }, label = { Text("Semestre") })
        OutlinedTextField(value = fecha, onValueChange = { fecha = it }, label = { Text("Fecha (YYYY-MM-DD)") })
        OutlinedTextField(value = comentarios, onValueChange = { comentarios = it }, label = { Text("Comentarios") }, modifier = Modifier.fillMaxWidth())

        Button(onClick = { pickFile.launch("*/*") }) {
            Text(if (fileName != null) "Archivo: $fileName" else "Adjuntar archivo")
        }

        Button(onClick = { guardarReporte() }, enabled = !guardando, modifier = Modifier.fillMaxWidth()) {
            Text(if (guardando) "Guardando..." else "Guardar Informe")
        }
    }
}

