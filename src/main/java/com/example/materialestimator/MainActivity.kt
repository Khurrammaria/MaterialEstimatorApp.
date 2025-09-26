package com.example.materialestimator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialEstimatorApp()
        }
    }
}

@Composable
fun MaterialEstimatorApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable("newEstimate") { NewEstimateScreen(navController) }
        composable("result/{result}") { backStackEntry ->
            val result = backStackEntry.arguments?.getString("result") ?: ""
            ResultScreen(result, navController)
        }
    }
}

@Composable
fun HomeScreen(navController: NavController) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("🏗 Material Estimator") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Button(
                onClick = { navController.navigate("newEstimate") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) {
                Text("➕ New Estimate")
            }
            Button(
                onClick = { /* TODO Saved Estimates */ },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) {
                Text("📂 Saved Estimates")
            }
        }
    }
}

@Composable
fun NewEstimateScreen(navController: NavController) {
    var length by remember { mutableStateOf("") }
    var width by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }

    var cementRate by remember { mutableStateOf("") }
    var brickRate by remember { mutableStateOf("") }
    var sandRate by remember { mutableStateOf("") }
    var steelRate by remember { mutableStateOf("") }
    var tileRate by remember { mutableStateOf("") }
    var laborRate by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("New Estimate") }) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(16.dp)) {
            item {
                OutlinedTextField(value = length, onValueChange = { length = it }, label = { Text("Length (ft)") })
                OutlinedTextField(value = width, onValueChange = { width = it }, label = { Text("Width (ft)") })
                OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (ft)") })

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(value = cementRate, onValueChange = { cementRate = it }, label = { Text("Cement Rate per Bag") })
                OutlinedTextField(value = brickRate, onValueChange = { brickRate = it }, label = { Text("Brick Rate per 1000") })
                OutlinedTextField(value = sandRate, onValueChange = { sandRate = it }, label = { Text("Sand Rate per cu.ft") })
                OutlinedTextField(value = steelRate, onValueChange = { steelRate = it }, label = { Text("Steel Rate per kg") })
                OutlinedTextField(value = tileRate, onValueChange = { tileRate = it }, label = { Text("Tile Rate per sq.ft") })
                OutlinedTextField(value = laborRate, onValueChange = { laborRate = it }, label = { Text("Labor Rate per sq.ft") })

                Spacer(Modifier.height(16.dp))

                Button(onClick = {
                    val l = length.toDoubleOrNull() ?: 0.0
                    val w = width.toDoubleOrNull() ?: 0.0
                    val area = l * w

                    val cement = (area / 100)
                    val bricks = (area * 50)
                    val sand = (area / 20)
                    val steel = (area / 50) * 10
                    val tiles = area
                    val labor = area

                    val cementCost = cement * (cementRate.toDoubleOrNull() ?: 0.0)
                    val brickCost = (bricks / 1000) * (brickRate.toDoubleOrNull() ?: 0.0)
                    val sandCost = sand * (sandRate.toDoubleOrNull() ?: 0.0)
                    val steelCost = steel * (steelRate.toDoubleOrNull() ?: 0.0)
                    val tileCost = tiles * (tileRate.toDoubleOrNull() ?: 0.0)
                    val laborCost = labor * (laborRate.toDoubleOrNull() ?: 0.0)

                    val total = cementCost + brickCost + sandCost + steelCost + tileCost + laborCost

                    val result = """
                        Cement: $cement bags → Rs. $cementCost
                        Bricks: $bricks → Rs. $brickCost
                        Sand: $sand cu.ft → Rs. $sandCost
                        Steel: $steel kg → Rs. $steelCost
                        Tiles: $tiles sq.ft → Rs. $tileCost
                        Labor: $labor sq.ft → Rs. $laborCost
                        
                        Total Cost = Rs. $total
                    """.trimIndent()

                    navController.navigate("result/$result")
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Calculate Estimate")
                }
            }
        }
    }
}

@Composable
fun ResultScreen(result: String, navController: NavController) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Result") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text(result)
            Spacer(Modifier.height(16.dp))
            Button(onClick = { navController.popBackStack(navController.graph.findStartDestination().id, false) }) {
                Text("🏠 Back to Home")
            }
        }
    }
}
