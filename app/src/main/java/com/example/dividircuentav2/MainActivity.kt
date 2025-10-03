package com.example.dividircuentav2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dividircuentav2.ui.theme.DividirCuentaV2Theme
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // CORRECCIÓN: El nombre del tema debe coincidir con el de tu proyecto.
            DividirCuentaV2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TipCalculatorScreen( // CORRECCIÓN: Renombrado de 'Greeting' a un nombre más descriptivo
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// CORRECCIÓN: Renombrado de 'Greeting' a 'TipCalculatorScreen' para mayor claridad.
@Composable
fun TipCalculatorScreen(modifier: Modifier = Modifier) {
    var cantidadInput by remember { mutableStateOf("") }
    var comensalesInput by remember { mutableStateOf("") }
    var sliderValue by remember { mutableFloatStateOf(15f) }
    var tipChecked by remember { mutableStateOf(true) }
    var montoPropinaCalculada by remember { mutableFloatStateOf(0f) }
    var montoPorPersonaCalculado by remember { mutableFloatStateOf(0f) }

    fun actualizarCalculo() {
        val cantidad = cantidadInput.toFloatOrNull() ?: 0f
        val comensales = comensalesInput.toIntOrNull() ?: 1
        val porcentajePropina = if (tipChecked) sliderValue else 0f

        val (propina, porPersona) = calcularDivision(
            montoTotal = cantidad,
            numeroComensales = comensales,
            porcentajePropina = porcentajePropina
        )
        montoPropinaCalculada = propina
        montoPorPersonaCalculado = porPersona
    }


    LaunchedEffect(Unit) {
        actualizarCalculo()
    }

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState()), // Permite scroll en pantallas pequeñas
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.tip_calculator_title),
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = cantidadInput,
            onValueChange = {
                cantidadInput = it
                actualizarCalculo()
            },
            label = { Text(stringResource(R.string.total_bill_amount)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = comensalesInput,
            onValueChange = {
                comensalesInput = it
                actualizarCalculo()
            },
            label = { Text(stringResource(R.string.number_of_diners)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = stringResource(R.string.include_tip))
            Switch(
                checked = tipChecked,
                onCheckedChange = {
                    tipChecked = it
                    actualizarCalculo()
                }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = stringResource(R.string.tip_percentage, sliderValue.toInt()))
        Slider(
            value = sliderValue,
            enabled = tipChecked,
            onValueChange = {
                sliderValue = it
                actualizarCalculo() // Actualiza en tiempo real mientras se desliza
            },
            steps = 4, // 0, 5, 10, 15, 20, 25
            valueRange = 0f..25f,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(R.string.results), style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        val currencyFormat = NumberFormat.getCurrencyInstance(Locale.getDefault())

        Text(stringResource(R.string.tip_amount) + ": ${currencyFormat.format(montoPropinaCalculada)}")
        Spacer(modifier = Modifier.height(8.dp))
        Text(stringResource(R.string.total_per_person) + ": ${currencyFormat.format(montoPorPersonaCalculado)}")
    }
}

private fun calcularDivision(
    montoTotal: Float,
    numeroComensales: Int,
    porcentajePropina: Float
): Pair<Float, Float> {
    if (montoTotal <= 0f || numeroComensales <= 0) {
        return Pair(0f, 0f)
    }

    val montoPropina = montoTotal * (porcentajePropina / 100)
    val totalConPropina = montoTotal + montoPropina
    val montoPorPersona = totalConPropina / numeroComensales

    return Pair(montoPropina, montoPorPersona)
}


@Preview(showBackground = true, name = "Español", locale = "es")
@Preview(showBackground = true, name = "English", locale = "en")
@Composable
fun TipCalculatorScreenPreview() {
    DividirCuentaV2Theme {
        TipCalculatorScreen()
    }
}