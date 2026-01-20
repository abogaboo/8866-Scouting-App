package com.example.scoutingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import io.github.jan.supabase.postgrest.from

class MainActivity : ComponentActivity() {

    private val repo = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Example async call using lifecycleScope (kept from your original file)
        val supabase = SupabaseClientProvider.supabase
        lifecycleScope.launch {
            try {
                val people = supabase
                    .from("people")
                    .select()
                    .decodeList<SupabaseClientProvider.Person>()
                // Do something with 'people' if you like (logging, etc.)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        setContent {
            MaterialTheme {
                    SignUpScreen(repo)
            }
        }
    }
}

@Composable
fun SignUpScreen(repo: UserRepository) {
    val scope = rememberCoroutineScope()

    var first by remember { mutableStateOf("") }
    var last by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }

    // International-friendly validator: letters only with single spaces between words
    // Pattern: one-or-more letters, followed by (single-space + one-or-more letters) zero or more times.
    val nameRegex = remember { Regex("^[\\p{L}]+(?: [\\p{L}]+)*$") }

    val firstTrim = first.trim()
    val lastTrim = last.trim()

    val firstOk = nameRegex.matches(firstTrim)
    val lastOk = nameRegex.matches(lastTrim)
    val formValid = firstOk && lastOk

    // Decide when to show the global error message:
    // Show it whenever the form is invalid and the user has started typing in either field.
    val showGlobalError = !formValid && (first.isNotEmpty() || last.isNotEmpty())

    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Sign Up", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = first,
            onValueChange = { first = it },
            label = { Text("First name") },
            isError = first.isNotEmpty() && !firstOk,
            supportingText = {
                if (first.isNotEmpty() && !firstOk) {
                    Text("Please use only letters.")
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = last,
            onValueChange = { last = it },
            label = { Text("Last name") },
            isError = last.isNotEmpty() && !lastOk,
            supportingText = {
                if (last.isNotEmpty() && !lastOk) {
                    Text("Please use only letters.")
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Global error (covers cases like empty fields or any invalid input)
        if (showGlobalError) {
            Text(
                "Please use only letters.",
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                enabled = formValid, // ✅ disabled until both names are valid
                onClick = {
                    scope.launch {
                        runCatching { repo.addUser(firstTrim, lastTrim) }
                            .onSuccess {
                                status = "Saved ✔"
                                // Clear fields after a successful save (optional)
                                first = ""
                                last = ""
                            }
                            .onFailure { status = it.message ?: "Unknown error" }
                    }
                }
            ) { Text("Save") }

            Button(
                onClick = {
                    scope.launch {
                        runCatching { repo.listUsers() }
                            .onSuccess { users ->
                                status = users.joinToString { "${it.first_name} ${it.last_name}" }
                            }
                            .onFailure { status = it.message ?: "Unknown error" }
                    }
                }
            ) { Text("Load") }
        }

        if (status != null) {
            Text("Status: $status")
        }
    }
}
