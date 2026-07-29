package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val IronRed = Color(0xFFE10600)
private val DarkCard = Color(0xFF1D1D1D)
private val SoftGray = Color(0xFFBDBDBD)
private val SurfaceBlack = Color(0xFF101010)

enum class Screen { HOME, NOTIFICATIONS, PROFILE, WORKOUT, CONTENT, GOALS, QUESTIONNAIRE, ASSESSMENT, RESERVATIONS, QRCODE }
data class MenuEntry(val title: String, val icon: ImageVector, val screen: Screen)

data class NotificationItem(
    val title: String,
    val description: String,
    val time: String,
    val icon: ImageVector,
    val unread: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { GymApp() } }
    }
}

@Composable
fun GymApp() {
    val context = LocalContext.current
    val database = remember { GymDatabaseHelper(context.applicationContext) }
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }

    when (screen) {
        Screen.HOME -> HomeScreen(screen, { screen = it })
        Screen.NOTIFICATIONS -> NotificationsScreen(screen, { screen = it })
        Screen.PROFILE -> ProfileScreen(screen, { screen = it })
        Screen.WORKOUT -> WorkoutScreen(database) { screen = Screen.HOME }
        Screen.CONTENT -> ContentScreen { screen = Screen.HOME }
        Screen.GOALS -> GoalsScreen(database) { screen = Screen.HOME }
        Screen.QUESTIONNAIRE -> QuestionnaireScreen { screen = Screen.HOME }
        Screen.ASSESSMENT -> AssessmentScreen { screen = Screen.HOME }
        Screen.RESERVATIONS -> ReservationsScreen(database) { screen = Screen.HOME }
        Screen.QRCODE -> QRCodeScreen { screen = Screen.HOME }
    }
}

@Composable
private fun MainScaffold(
    selected: Screen,
    navigate: (Screen) -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        containerColor = Color.Black,
        bottomBar = { BottomMenu(selected, navigate) },
        content = content
    )
}

@Composable
fun BottomMenu(selected: Screen, navigate: (Screen) -> Unit) {
    NavigationBar(containerColor = IronRed) {
        listOf(
            Triple(Screen.HOME, "Início", Icons.Default.Home),
            Triple(Screen.NOTIFICATIONS, "Notificações", Icons.Default.Notifications),
            Triple(Screen.PROFILE, "Perfil", Icons.Default.Person)
        ).forEach { (screen, label, icon) ->
            NavigationBarItem(
                selected = selected == screen,
                onClick = { navigate(screen) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = IronRed,
                    selectedTextColor = Color.White,
                    indicatorColor = Color.White,
                    unselectedIconColor = Color.White,
                    unselectedTextColor = Color.White
                )
            )
        }
    }
}

@Composable
fun HomeScreen(selected: Screen, open: (Screen) -> Unit) {
    val menus = listOf(
        MenuEntry("Conteúdos", Icons.Default.MenuBook, Screen.CONTENT),
        MenuEntry("Plano de Treino", Icons.Default.FitnessCenter, Screen.WORKOUT),
        MenuEntry("Questionários", Icons.Default.Description, Screen.QUESTIONNAIRE),
        MenuEntry("Metas", Icons.Default.Flag, Screen.GOALS),
        MenuEntry("Avaliação Física", Icons.Default.MonitorHeart, Screen.ASSESSMENT),
        MenuEntry("Reservas", Icons.Default.CalendarMonth, Screen.RESERVATIONS)
    )

    MainScaffold(selected, open) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .padding(16.dp)
        ) {
            UserCard(open)
            Spacer(Modifier.height(18.dp) )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(menus) { menu ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                            .clickable { open(menu.screen) },
                        colors = CardDefaults.cardColors(containerColor = IronRed),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(menu.icon, null, tint = Color.White, modifier = Modifier.size(45.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = menu.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UserCard(open: (Screen) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.AccountCircle, null, tint = IronRed, modifier = Modifier.size(64.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Maksym", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("Sócio n.º 10932", color = Color.DarkGray)
            }
            IconButton(onClick = { open(Screen.QRCODE) }) {
                Icon(Icons.Default.QrCode, contentDescription = "Código QR")
            }
            IconButton(onClick = { open(Screen.PROFILE) }) {
                Icon(Icons.Default.Settings, contentDescription = "Definições")
            }
        }
    }
}

@Composable
fun NotificationsScreen(selected: Screen, navigate: (Screen) -> Unit) {
    val notifications = listOf(
        NotificationItem(
            title = "Treino de hoje",
            description = "O teu treino de peito e tríceps está agendado para as 18:00.",
            time = "Hoje · 10:15",
            icon = Icons.Default.FitnessCenter,
            unread = true
        ),
        NotificationItem(
            title = "Reserva confirmada",
            description = "A tua aula de Cycling foi confirmada para terça-feira às 18:30.",
            time = "Hoje · 09:00",
            icon = Icons.Default.EventAvailable,
            unread = true
        ),
        NotificationItem(
            title = "Nova meta semanal",
            description = "Faltam 2 treinos para concluíres a meta de 4 sessões esta semana.",
            time = "Ontem · 19:40",
            icon = Icons.Default.Flag
        ),
        NotificationItem(
            title = "Dica de nutrição",
            description = "Lembra-te de reforçar a hidratação após o treino e fazer uma refeição rica em proteína.",
            time = "Ontem · 14:20",
            icon = Icons.Default.Restaurant
        )
    )

    MainScaffold(selected, navigate) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Notificações", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(
                "Exemplo de avisos e lembretes da aplicação.",
                color = SoftGray,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = IronRed),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(Color.White.copy(alpha = 0.18f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.NotificationsActive, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("2 notificações por ler", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Mantém-te atualizado sobre treinos e reservas.", color = Color.White)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(notifications) { item -> NotificationCard(item) }
            }
        }
    }
}

@Composable
private fun NotificationCard(item: NotificationItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(IronRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, null, tint = Color.White)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    if (item.unread) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(IronRed, CircleShape)
                        )
                    }
                }
                Text(item.description, color = SoftGray, modifier = Modifier.padding(top = 4.dp))
                Text(item.time, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun ProfileScreen(selected: Screen, navigate: (Screen) -> Unit) {
    MainScaffold(selected, navigate) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 32.dp
            )
        ) {
            item {
                Text("Perfil", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Exemplo de dados do utilizador.",
                    color = SoftGray,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            null,
                            tint = IronRed,
                            modifier = Modifier.size(100.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Maksym Murzin", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("maksym@ironpeak.pt", color = SoftGray)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { }) {
                                Icon(Icons.Default.Edit, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Editar")
                            }
                            Button(
                                onClick = { navigate(Screen.QRCODE) },
                                colors = ButtonDefaults.buttonColors(containerColor = IronRed)
                            ) {
                                Icon(Icons.Default.QrCode, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Cartão QR")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileStatCard(
                        modifier = Modifier.weight(1f),
                        title = "Treinos",
                        value = "12",
                        icon = Icons.Default.FitnessCenter
                    )
                    ProfileStatCard(
                        modifier = Modifier.weight(1f),
                        title = "Meta semanal",
                        value = "3/4",
                        icon = Icons.Default.Flag
                    )
                }
            }

            item {
                Spacer(Modifier.height(18.dp))
                ProfileRow(Icons.Default.Badge, "Plano", "Premium")
                ProfileRow(Icons.Default.Phone, "Telefone", "+351 910 000 000")
                ProfileRow(Icons.Default.CalendarMonth, "Membro desde", "Janeiro de 2026")
                ProfileRow(Icons.Default.MonitorWeight, "Peso registado", "78 kg")
                ProfileRow(Icons.Default.LocalFireDepartment, "Objetivo principal", "Ganhar massa muscular")
            }
        }
    }
}

@Composable
private fun ProfileStatCard(modifier: Modifier = Modifier, title: String, value: String, icon: ImageVector) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SurfaceBlack),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = IronRed)
            Spacer(Modifier.height(8.dp))
            Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(title, color = SoftGray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, label: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = IronRed)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(label, color = SoftGray, fontSize = 12.sp)
                Text(value, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppPage(title: String, back: () -> Unit, content: @Composable (PaddingValues) -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text(title, color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = back) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IronRed)
            )
        },
        content = content
    )
}

@Composable
fun WorkoutScreen(database: GymDatabaseHelper, back: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var exercises by remember { mutableStateOf(database.getExercises()) }

    AppPage("Plano de Treino", back) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Novo exercício") },
                singleLine = true
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        database.addExercise(text)
                        text = ""
                        exercises = database.getExercises()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = IronRed)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Adicionar exercício")
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn {
                items(exercises, key = { it.id }) { exercise ->
                    DatabaseCard(Icons.Default.FitnessCenter, exercise.name) {
                        database.deleteExercise(exercise.id)
                        exercises = database.getExercises()
                    }
                }
            }
        }
    }
}

@Composable
fun GoalsScreen(database: GymDatabaseHelper, back: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var goals by remember { mutableStateOf(database.getGoals()) }

    AppPage("Metas", back) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nova meta") },
                singleLine = true
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        database.addGoal(text)
                        text = ""
                        goals = database.getGoals()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = IronRed)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Adicionar meta")
            }
            LazyColumn(Modifier.padding(top = 10.dp)) {
                items(goals, key = { it.id }) { goal ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = goal.completed,
                                onCheckedChange = {
                                    database.updateGoal(goal.copy(completed = it))
                                    goals = database.getGoals()
                                }
                            )
                            Text(goal.title, color = Color.White, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                database.deleteGoal(goal.id)
                                goals = database.getGoals()
                            }) {
                                Icon(Icons.Default.Delete, null, tint = IronRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReservationsScreen(database: GymDatabaseHelper, back: () -> Unit) {
    var activity by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf("") }
    var reservations by remember { mutableStateOf(database.getReservations()) }

    AppPage("Reservas", back) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = activity,
                onValueChange = { activity = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Atividade") },
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = schedule,
                onValueChange = { schedule = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Data e hora") },
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (activity.isNotBlank() && schedule.isNotBlank()) {
                        database.addReservation(activity, schedule)
                        activity = ""
                        schedule = ""
                        reservations = database.getReservations()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = IronRed)
            ) {
                Text("Efetuar reserva")
            }
            LazyColumn(Modifier.padding(top = 10.dp)) {
                items(reservations, key = { it.id }) { reservation ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CalendarMonth, null, tint = IronRed)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(reservation.activity, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(reservation.schedule, color = SoftGray)
                            }
                            IconButton(onClick = {
                                database.deleteReservation(reservation.id)
                                reservations = database.getReservations()
                            }) {
                                Icon(Icons.Default.Delete, null, tint = IronRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DatabaseCard(icon: ImageVector, title: String, delete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = IronRed)
            Spacer(Modifier.width(12.dp))
            Text(title, color = Color.White, modifier = Modifier.weight(1f), fontSize = 17.sp)
            IconButton(onClick = delete) {
                Icon(Icons.Default.Delete, null, tint = IronRed)
            }
        }
    }
}

@Composable
fun ContentScreen(back: () -> Unit) {
    val contents = listOf(
        Triple("Treino de Peito", "Exercícios e técnica para desenvolver o peitoral.", Icons.Default.FitnessCenter),
        Triple("Treino de Costas", "Plano para força, postura e estabilidade.", Icons.Default.AccessibilityNew),
        Triple("Nutrição", "Sugestões simples para uma alimentação equilibrada.", Icons.Default.Restaurant),
        Triple("Alongamentos", "Rotinas rápidas antes e depois do treino.", Icons.Default.SelfImprovement)
    )

    AppPage("Conteúdos", back) { padding ->
        ScreenColumn(null, padding) {
            items(contents) { InfoCard(it.first, it.second, it.third) }
        }
    }
}

@Composable
fun QuestionnaireScreen(back: () -> Unit) {
    var answer by remember { mutableStateOf(0f) }

    AppPage("Questionário", back) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
        ) {
            Text(
                "Como avalias a tua energia hoje?",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(20.dp))
            Slider(value = answer, onValueChange = { answer = it }, valueRange = 0f..10f, steps = 9)
            Text("${answer.toInt()} / 10", color = IronRed, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))
            Text(
                "O resultado pode ajudar o treinador a adaptar a intensidade do teu treino.",
                color = SoftGray
            )
        }
    }
}

@Composable
fun AssessmentScreen(back: () -> Unit) {
    val metrics = listOf(
        "Peso" to "78 kg",
        "Altura" to "1,80 m",
        "IMC" to "24,1",
        "Massa muscular" to "38%"
    )

    AppPage("Avaliação Física", back) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            items(metrics) { metric ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkCard)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(metric.first, color = SoftGray)
                        Text(metric.second, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun QRCodeScreen(back: () -> Unit) {
    AppPage("Cartão de Sócio", back) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.QrCode2, "Código QR", tint = Color.Black, modifier = Modifier.size(230.dp))
                    Text("IRON PEAK", color = IronRed, fontSize = 26.sp, fontWeight = FontWeight.Black)
                    Text("Sócio n.º 10932", color = Color.DarkGray)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Apresenta este código à entrada do ginásio.",
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ScreenColumn(title: String?, padding: PaddingValues, content: LazyListScope.() -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)
    ) {
        if (title != null) {
            item {
                Text(
                    title,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        }
        content()
    }
}

@Composable
private fun InfoCard(title: String, description: String, icon: ImageVector) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(IronRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = Color.White)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(description, color = SoftGray)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun HomePreview() {
    MaterialTheme { HomeScreen(Screen.HOME) {} }
}
