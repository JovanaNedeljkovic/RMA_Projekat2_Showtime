package com.example.myapplication.presentation.movies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FilterScreen(
    onApply: (String, Double?) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var ratingText by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Filter")

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Naslov") },
            singleLine = true
        )

        OutlinedTextField(
            value = ratingText,
            onValueChange = { ratingText = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Minimalna ocena") },
            singleLine = true
        )

        Button(
            onClick = {
                onApply(
                    query,
                    ratingText.toDoubleOrNull()
                )
            }
        ) {
            Text("Primeni")
        }
    }

}