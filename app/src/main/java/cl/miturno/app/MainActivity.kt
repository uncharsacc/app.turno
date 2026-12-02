package cl.miturno.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.format.TextStyle
import java.util.Locale

private val Green = Color(0xFF167447)
private val Blue = Color(0xFF2563A6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MiTurnoApp() }
    }
}

@Composable
fun MiTurnoApp() {
    var tab by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var shift by remember { mutableStateOf("9x3") }
    var start by remember { mutableStateOf(LocalDate.now()) }
    var month by remember { mutableStateOf(YearMonth.now()) }
    var friendCode by remember { mutableStateOf("") }

    val workDays = shift.substringBefore("x").toInt()
    val restDays = shift.substringAfter("x").toInt()
    val cycle = workDays + restDays
    val todayOffset = ChronoUnit.DAYS.between(start, LocalDate.now()).toInt()
    val phase = if (todayOffset < 0) -1 else Math.floorMod(todayOffset, cycle)
    val isWorking = phase in 0 until workDays
    val nextChange = if (todayOffset < 0) start else LocalDate.now().plusDays(
        (if (isWorking) workDays - phase else cycle - phase).toLong()
    )

    MaterialTheme(colorScheme = lightColorScheme(primary = Green, secondary = Blue)) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                        icon = { Icon(Icons.Default.CalendarMonth, null) }, label = { Text("Calendario") })
                    NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                        icon = { Icon(Icons.Default.People, null) }, label = { Text("Amigos") })
                    NavigationBarItem(selected = tab == 2, onClick = { tab = 2 },
                        icon = { Icon(Icons.Default.Person, null) }, label = { Text("Mi perfil") })
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
                Text("MI TURNO", style = MaterialTheme.typography.labelLarge, color = Green, fontWeight = FontWeight.Bold)
                Text("Tu trabajo, tus descansos.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                when (tab) {
                    0 -> {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F7F3))) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("TU TURNO", color = Color.Gray)
                                Text(shift, style = MaterialTheme.typography.headlineLarge, color = Green, fontWeight = FontWeight.Bold)
                                Text("$workDays días de trabajo · $restDays días de descanso")
                                Spacer(Modifier.height(12.dp))
                                Text(if (todayOffset < 0) "Tu ciclo aún no comienza" else if (isWorking) "ESTÁS TRABAJANDO" else "ESTÁS DESCANSANDO",
                                    color = if (isWorking) Green else Blue, fontWeight = FontWeight.Bold)
                                Text(if (todayOffset < 0) "Inicio: $start" else "Próximo cambio: $nextChange")
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(month.month.getDisplayName(TextStyle.FULL, Locale("es", "CL")).replaceFirstChar { it.uppercase() } + " ${month.year}",
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row {
                                TextButton(onClick = { month = month.minusMonths(1) }) { Text("‹") }
                                TextButton(onClick = { month = month.plusMonths(1) }) { Text("›") }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("L","M","M","J","V","S","D").forEach { Text(it, modifier = Modifier.weight(1f), color = Color.Gray) }
                        }
                        val first = month.atDay(1)
                        val leading = first.dayOfWeek.value - 1
                        val cells: List<LocalDate?> = List(leading) { null } +
                            (1..month.lengthOfMonth()).map { month.atDay(it) }
                        LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.weight(1f)) {
                            items(cells) { date ->
                                Box(Modifier.padding(3.dp).aspectRatio(1f)
                                    .background(
                                        when {
                                            date == null -> Color.Transparent
                                            date.isBefore(start) -> Color(0xFFF1F1F1)
                                            else -> {
                                                val n = ChronoUnit.DAYS.between(start, date).toInt()
                                                if (Math.floorMod(n, cycle) < workDays) Green else Blue
                                            }
                                        }, RoundedCornerShape(9.dp)
                                    ), contentAlignment = Alignment.Center) {
                                    if (date != null) Text("${date.dayOfMonth}",
                                        color = if (date.isBefore(start)) Color.Gray else Color.White,
                                        fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).background(Green, RoundedCornerShape(3.dp)))
                            Text(" Trabajo", modifier = Modifier.padding(end = 12.dp))
                            Box(Modifier.size(10.dp).background(Blue, RoundedCornerShape(3.dp)))
                            Text(" Descanso")
                        }
                    }
                    1 -> {
                        Text("MIS AMIGOS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Busca a tus compañeros con su código personal.")
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = friendCode, onValueChange = { friendCode = it },
                            label = { Text("Código del amigo") }, modifier = Modifier.fillMaxWidth())
                        Button(onClick = { }, modifier = Modifier.fillMaxWidth(), enabled = friendCode.isNotBlank()) {
                            Text("Enviar solicitud (próximamente)")
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("La conexión entre usuarios se habilitará al configurar el servicio seguro en línea.")
                    }
                    else -> {
                        Text("MI PERFIL", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = name, onValueChange = { name = it },
                            label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(12.dp))
                        Text("Selecciona tu ciclo de trabajo")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("9x3","8x4","10x5").forEach { option ->
                                FilterChip(selected = shift == option, onClick = { shift = option }, label = { Text(option) })
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Fecha de inicio del primer día trabajado")
                        OutlinedButton(onClick = { start = LocalDate.now() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Usar hoy: $start")
                        }
                        Text("En esta primera versión, la fecha de inicio se fija a hoy desde este botón. El selector de fechas y el guardado permanente se incorporarán en la siguiente iteración.",
                            style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }
        }
    }
}
