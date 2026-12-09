package com.example.coffee

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coffee.ui.theme.CoffeeTheme
import java.util.Locale

@Composable
fun IU(
    model: CoffeeViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Coffee",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        SeccionMonedas(model = model)

        for (name in model.listaCafes) {
            BotonesCafes(name = name)
        }
    }
}

@Composable
fun SeccionMonedas(
    model: CoffeeViewModel,
    modifier: Modifier = Modifier
) {
    val saldo by model.saldo.collectAsState()
    var textoImporte by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Saldo actual: ${String.format(Locale.forLanguageTag("es-ES"), "%.2f", saldo)} €",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = textoImporte,
                onValueChange = { textoImporte = it },
                label = { Text("Importe (€)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    val cantidad = textoImporte.replace(',', '.').toDoubleOrNull()
                    if (cantidad != null) {
                        model.insertarMoneda(cantidad)
                        textoImporte = ""
                    }
                }
            ) {
                Text("Insertar moneda")
            }
        }
    }
}

@Composable
fun BotonesCafes(name: String, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    modifier = Modifier.weight(1f)
                )
                ElevatedButton(onClick = { expanded = !expanded }) {
                    Text("Select")
                }
            }

            if (expanded) {
                Text("Cafe selecionado: $name")
                Azucar(modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}

@Composable
fun Azucar(
    modifier: Modifier = Modifier,
    numeros: List<Int> = listOf(1, 2, 3, 4, 5)
) {
    var nivelSeleccionado by remember { mutableIntStateOf(1) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Nivel de azucar: $nivelSeleccionado",
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (numero in numeros) {
                ElevatedButton(
                    onClick = { nivelSeleccionado = numero },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(text = "$numero")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CoffeeTheme {
        IU(model = CoffeeViewModel())
    }
}