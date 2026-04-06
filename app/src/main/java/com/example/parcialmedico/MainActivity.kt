package com.example.parcialmedico

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {

            MaterialTheme {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "datos"
                ) {

                    composable("datos") {
                        DatosPersonalesScreen(navController)
                    }

                    composable("fechaHora/{nombre}/{telefono}") { backStack ->
                        FechaHoraScreen(
                            navController = navController,
                            nombre = backStack.arguments?.getString("nombre") ?: "",
                            telefono = backStack.arguments?.getString("telefono") ?: ""
                        )
                    }

                    composable("resumen/{nombre}/{telefono}/{fecha}/{hora}") { backStack ->
                        ResumenScreen(
                            nombre = backStack.arguments?.getString("nombre") ?: "",
                            telefono = backStack.arguments?.getString("telefono") ?: "",
                            fecha = backStack.arguments?.getString("fecha") ?: "",
                            hora = backStack.arguments?.getString("hora") ?: "",
                            navController = navController
                        )
                    }
                }
            }
        }
    }
}

/* -------------------- PANTALLA 1 -------------------- */

@Composable
fun DatosPersonalesScreen(navController: NavController) {

    var nombre by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Datos Personales", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        if (error.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            error = when {
                nombre.isBlank() -> "El nombre no puede estar vacío"
                telefono.length != 10 -> "El teléfono debe tener 10 dígitos"
                else -> ""
            }

            if (error.isEmpty()) {
                navController.navigate(
                    "fechaHora/${Uri.encode(nombre)}/${Uri.encode(telefono)}"
                )
            }
        }) {
            Text("Continuar")
        }
    }
}

/* -------------------- PANTALLA 2 -------------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FechaHoraScreen(
    navController: NavController,
    nombre: String,
    telefono: String
) {
    val datePickerState = rememberDatePickerState()
    val timePickerState = rememberTimePickerState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Seleccionar Cita", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))
        DatePicker(state = datePickerState)

        Spacer(modifier = Modifier.height(16.dp))
        TimePicker(state = timePickerState)

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {

            val dateMillis = datePickerState.selectedDateMillis ?: return@Button

            val fecha = SimpleDateFormat(
                "dd-MM-yyyy",
                Locale.getDefault()
            ).format(Date(dateMillis))

            val hour24 = timePickerState.hour
            val minute = timePickerState.minute

            val amPm = if (hour24 >= 12) "P.M" else "A.M"
            val hour12 =
                if (hour24 == 0) 12 else if (hour24 > 12) hour24 - 12 else hour24

            val hora = "$hour12:${minute.toString().padStart(2, '0')} $amPm"

            navController.navigate(
                "resumen/" +
                        Uri.encode(nombre) + "/" +
                        Uri.encode(telefono) + "/" +
                        Uri.encode(fecha) + "/" +
                        Uri.encode(hora)
            )
        }) {
            Text("Confirmar Cita")
        }
    }
}

/* -------------------- PANTALLA 3: RESUMEN -------------------- */

@Composable
fun ResumenScreen(
    nombre: String,
    telefono: String,
    fecha: String,
    hora: String,
    navController: NavController
) {
    var citaConfirmada by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "Confirmación de Cita",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = "Cita confirmada",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "¡Cita Confirmada!",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text("Tu cita médica ha sido programada exitosamente")

        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Datos del Paciente", style = MaterialTheme.typography.titleMedium)
                Text("Nombre: $nombre")
                Text("Teléfono: $telefono")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Detalles de la Cita", style = MaterialTheme.typography.titleMedium)
                Text("Fecha: $fecha")
                Text("Hora: $hora")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = { citaConfirmada = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Confirmar Cita")
        }

        if (citaConfirmada) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("✅ Cita confirmada con éxito")

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    navController.navigate("datos") {
                        popUpTo("datos") { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Nueva Cita")
            }
        }
    }
}