package com.example.fit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

data class Treino(val id: String, val nome: String, val subttitulo: String)
data class HistoricoCarga(val data: String, val peso: String)

class FitViewModel : ViewModel() {
    val treinos = listOf(
        Treino("1", "Treino A", "Superior - Peito e Costas"),
        Treino("2", "Treino B", "Inferior - Pernas e Glúteos"),
        Treino("3", "Treino C", "Cardio e Abdominais")
    )

    var exerciciosDaApi = mutableStateOf<List<ExercicioDTO>>(emptyList())
    var carregandoApi = mutableStateOf(false)

    val listaHistorico = mutableStateListOf(
        HistoricoCarga("25/04/2026", "55 kg"),
        HistoricoCarga("22/04/2026", "52.5 kg"),
        HistoricoCarga("18/04/2026", "50 kg")
    )

    init {
        buscarExerciciosDaAPI()
    }

    private fun buscarExerciciosDaAPI() {
        viewModelScope.launch {
            carregandoApi.value = true
            try {
                val resultado = RetrofitClient.instance.getExercicios()
                exerciciosDaApi.value = resultado
            } catch (e: Exception) {
                exerciciosDaApi.value = listOf(
                    ExercicioDTO("Supino Reto", "Peito"),
                    ExercicioDTO("Agachamento Livre", "Pernas"),
                    ExercicioDTO("Desenvolvimento", "Ombros")
                )
            } finally {
                carregandoApi.value = false
            }
        }
    }

    fun adicionarNovaSerie(peso: String) {
        if (peso.isNotBlank()) {
            listaHistorico.add(0, HistoricoCarga("Hoje", "$peso kg"))
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val fitColors = darkColorScheme(
                background = Color(0xFF0F0F0F),
                surface = Color(0xFF1A1A1A),
                primary = Color(0xFF00FFFF),
                onBackground = Color.White,
                onSurface = Color.White
            )

            MaterialTheme(colorScheme = fitColors) {
                val navController = rememberNavController()
                val viewModel = FitViewModel()

                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    NavHost(navController = navController, startDestination = "meus_treinos") {
                        composable("meus_treinos") { TelaMeusTreinos(navController, viewModel) }
                        composable("execucao/{nomeTreino}") { backStackEntry ->
                            val nome = backStackEntry.arguments?.getString("nomeTreino") ?: "Treino"
                            TelaExecucao(navController, viewModel, nome)
                        }
                        composable("evolucao") { TelaEvolucao(navController, viewModel) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaMeusTreinos(navController: NavController, viewModel: FitViewModel) {
    var textoBusca by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { },
                containerColor = Color(0xFF00FFFF),
                contentColor = Color.Black
            ) {
                Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("+Fit", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00FFFF))
            Text("Prototipo de Interface Mobile", color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(24.dp))

            Text("Meus Treinos", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Gerencie suas rotinas de exercicios", color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = textoBusca,
                onValueChange = { textoBusca = it },
                placeholder = { Text("Buscar treino...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                val listaFiltrada = viewModel.treinos.filter {
                    it.nome.contains(textoBusca, ignoreCase = true) || it.subttitulo.contains(textoBusca, ignoreCase = true)
                }
                items(listaFiltrada) { treino ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable { navController.navigate("execucao/${treino.nome}") },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text(treino.nome, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(treino.subttitulo, color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TelaExecucao(navController: NavController, viewModel: FitViewModel, nomeTreino: String) {
    var pesoInput by remember { mutableStateOf("50") }
    var repsInput by remember { mutableStateOf("12") }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                modifier = Modifier.clickable { navController.popBackStack() },
                tint = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(nomeTreino, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Exercicio em andamento", color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("EXERCICIO ATUAL", color = Color(0xFF00FFFF), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    val exercicioNome = if (viewModel.exerciciosDaApi.value.isNotEmpty()) {
                        viewModel.exerciciosDaApi.value.first().name
                    } else {
                        "Supino Reto"
                    }

                    Text(exercicioNome, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Barra com anilhas", color = Color.Gray, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Carga (kg)", color = Color.Gray)
            OutlinedTextField(
                value = pesoInput,
                onValueChange = { pesoInput = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Repeticoes", color = Color.Gray)
            OutlinedTextField(
                value = repsInput,
                onValueChange = { repsInput = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.adicionarNovaSerie(pesoInput)
                    navController.navigate("evolucao")
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FFFF)),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Confirmar Serie", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun TelaEvolucao(navController: NavController, viewModel: FitViewModel) {
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
                modifier = Modifier.clickable { navController.navigate("meus_treinos") },
                tint = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text("Evolucao", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Supino Reto - Historico de cargas", color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Recorde", color = Color(0xFF00FFFF), fontSize = 12.sp)
                        Text("55 kg", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Progresso", color = Color.Gray, fontSize = 12.sp)
                        Text("+15%", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00FFFF))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Historico de Treinos", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(viewModel.listaHistorico) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.data, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("Carga maxima", color = Color.Gray, fontSize = 12.sp)
                            }
                            Text(item.peso, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00FFFF))
                        }
                    }
                }
            }
        }
    }
}