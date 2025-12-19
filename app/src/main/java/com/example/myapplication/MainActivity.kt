package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Profile
import com.example.myapplication.model.ProfileData
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyApplicationTheme {
                ProfileApp()
            }
        }
    }
}

@Composable
fun ProfileApp() {

    val allProfiles = ProfileData.profiles
    var selectedInterest by remember { mutableStateOf("All") }
    var currentIndex by remember { mutableStateOf(0) }
    var showConnections by remember { mutableStateOf(false) }

    val connectedProfiles = remember { mutableStateListOf<Profile>() }

    val filteredProfiles = if (selectedInterest == "All") {
        allProfiles
    } else {
        allProfiles.filter { it.interest == selectedInterest }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // 🔹 Top Navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { showConnections = false }) {
                    Text("Profiles")
                }
                TextButton(onClick = { showConnections = true }) {
                    Text("Connections")
                }
            }

            // 🔹 Filter Buttons (Milestone 3)
            if (!showConnections) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("All", "Technology", "Design", "Business").forEach { interest ->
                        OutlinedButton(
                            onClick = {
                                selectedInterest = interest
                                currentIndex = 0
                            }
                        ) {
                            Text(interest)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 🔹 Main Content
            if (showConnections) {
                ConnectionsScreen(connectedProfiles)
            } else {
                if (currentIndex < filteredProfiles.size) {
                    ProfileCard(
                        profile = filteredProfiles[currentIndex],
                        onConnect = {
                            connectedProfiles.add(filteredProfiles[currentIndex])
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Connected with ${filteredProfiles[currentIndex].name}"
                                )
                            }
                            currentIndex++
                        },
                        onSkip = {
                            currentIndex++
                        }
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No more profiles",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileCard(
    profile: Profile,
    onConnect: () -> Unit,
    onSkip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = profile.bio,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Age: ${profile.age}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Interest: ${profile.interest}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onSkip,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Skip")
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = onConnect,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Connect")
                    }
                }
            }
        }
    }
}

@Composable
fun ConnectionsScreen(connections: List<Profile>) {

    if (connections.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No connections yet",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            items(connections) { profile ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(profile.name, style = MaterialTheme.typography.titleMedium)
                        Text("Age: ${profile.age}", style = MaterialTheme.typography.bodySmall)
                        Text(profile.bio)
                        Text(
                            text = "Interest: ${profile.interest}",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}




