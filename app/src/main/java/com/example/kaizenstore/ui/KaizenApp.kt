package com.example.kaizenstore.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.kaizenstore.model.*
import com.example.kaizenstore.viewmodel.KaizenViewModel

private val Gold = Color(0xFFFFD45A)
private val Dark = Color(0xFF302B22)
private val Cream = Color(0xFFFFFBF1)
private val Soft = Color(0xFFFFF1C9)

@Composable
fun KaizenApp(vm: KaizenViewModel) {
    var showCreate by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = vm.selectedTab == 0,
                    onClick = { vm.setTab(0) },
                    icon = { Icon(Icons.Default.Home, null) },
                    label = { Text("Главная") }
                )
                NavigationBarItem(
                    selected = vm.selectedTab == 1,
                    onClick = { vm.setTab(1) },
                    icon = { Icon(Icons.Default.ListAlt, null) },
                    label = { Text("Заявки") }
                )
                NavigationBarItem(
                    selected = vm.selectedTab == 2,
                    onClick = { vm.setTab(2) },
                    icon = { Icon(Icons.Default.Lightbulb, null) },
                    label = { Text("Идеи") }
                )
                NavigationBarItem(
                    selected = vm.selectedTab == 3,
                    onClick = { vm.setTab(3) },
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Профиль") }
                )
            }
        },
        floatingActionButton = {
            if (vm.selectedTab != 3) {
                FloatingActionButton(
                    onClick = { showCreate = true },
                    containerColor = Gold,
                    contentColor = Dark
                ) {
                    Icon(Icons.Default.Add, "Создать заявку")
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when (vm.selectedTab) {
                0 -> HomeScreen(vm)
                1 -> RequestList(vm, RequestKind.PROBLEM)
                2 -> RequestList(vm, RequestKind.IDEA)
                else -> ProfileScreen(vm)
            }
        }
    }

    if (showCreate) {
        CreateRequestDialog(
            onDismiss = { showCreate = false },
            onCreate = { title, desc, kind, category, effect ->
                vm.createRequest(title, desc, kind, category, effect)
                showCreate = false
            }
        )
    }
}

@Composable
private fun Header(title: String, subtitle: String) {
    Column(
        Modifier.fillMaxWidth()
            .background(Cream)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            "KAIZEN STORE",
            color = Color(0xFF9B6B00),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(5.dp))
        Text(title, fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Dark)
        Text(subtitle, color = Color(0xFF817765), fontSize = 13.sp)
    }
}

@Composable
private fun HomeScreen(vm: KaizenViewModel) {
    Header("Добро пожаловать!", "Улучшаем работу магазина каждый день")

    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        RoleSelector(vm)
        Spacer(Modifier.height(14.dp))

        Box(
            Modifier.fillMaxWidth()
                .background(Gold, RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Column {
                Text(
                    "Маленькие шаги — большие изменения",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Сообщайте о проблемах и предлагайте идеи, чтобы магазин работал лучше.",
                    color = Dark,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Обзор магазина", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Dark)
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("Всего заявок", vm.total.toString(), Icons.Default.Inbox, Modifier.weight(1f))
            MetricCard("Выполнено", vm.completed.toString(), Icons.Default.CheckCircle, Modifier.weight(1f))
        }

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("В работе", vm.inProgress.toString(), Icons.Default.PendingActions, Modifier.weight(1f))
            MetricCard("Идеи", vm.ideas.toString(), Icons.Default.Lightbulb, Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))
        Text("Последние обращения", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Dark)
        Spacer(Modifier.height(8.dp))

        vm.requests.take(3).forEach {
            RequestCard(it, vm)
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun RoleSelector(vm: KaizenViewModel) {
    Text("Режим просмотра", fontWeight = FontWeight.SemiBold, color = Dark, fontSize = 13.sp)
    Spacer(Modifier.height(7.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        UserRole.values().forEach { role ->
            FilterChip(
                selected = vm.role == role,
                onClick = { vm.changeRole(role) },
                label = { Text(role.title, fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Gold,
                    selectedLabelColor = Dark
                )
            )
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, null, tint = Color(0xFFB87900))
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Dark)
            Text(label, fontSize = 11.sp, color = Color(0xFF817765))
        }
    }
}

@Composable
private fun RequestList(vm: KaizenViewModel, kind: RequestKind) {
    Header(
        if (kind == RequestKind.PROBLEM) "Проблемы" else "Kaizen-идеи",
        if (kind == RequestKind.PROBLEM)
            "Заявки, требующие решения"
        else
            "Предложения по улучшению магазина"
    )

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(vm.requests.filter { it.kind == kind }, key = { it.id }) {
            RequestCard(it, vm)
        }
        item { Spacer(Modifier.height(76.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RequestCard(item: StoreRequest, vm: KaizenViewModel) {
    var expanded by remember(item.id) { mutableStateOf(false) }
    var showFeedbackDialog by remember(item.id) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(15.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "#${item.id}",
                    color = Color(0xFF9B6B00),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                StatusPill(item.status)
            }

            Spacer(Modifier.height(7.dp))
            Text(item.title, color = Dark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(item.description, color = Color(0xFF817765), fontSize = 13.sp)

            Spacer(Modifier.height(9.dp))
            Text(
                "${item.category} • ${item.author}",
                color = Color(0xFF817765),
                fontSize = 11.sp
            )

            if (item.assignee != "Не назначен") {
                Spacer(Modifier.height(5.dp))
                Text(
                    "Исполнитель: ${item.assignee}",
                    color = Color(0xFF9B6B00),
                    fontSize = 12.sp
                )
            }

            // Управление администратора
            if (vm.role == UserRole.ADMIN) {
                Spacer(Modifier.height(12.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = if (item.assignee == "Не назначен")
                            "Выбрать исполнителя"
                        else item.assignee,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Исполнитель") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                        },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        listOf("Сотрудник 1", "Сотрудник 2").forEach { name ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = {
                                    expanded = false
                                    vm.assign(item.id, name)
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        val next = when (item.status) {
                            RequestStatus.NEW,
                            RequestStatus.REVIEW -> RequestStatus.ASSIGNED
                            RequestStatus.ASSIGNED -> RequestStatus.IN_PROGRESS
                            RequestStatus.IN_PROGRESS -> RequestStatus.CHECK
                            RequestStatus.CHECK -> RequestStatus.DONE
                            else -> RequestStatus.CLOSED
                        }
                        vm.updateStatus(item.id, next)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Dark
                    )
                ) {
                    Text("Следующий этап")
                }
            }

            // Действия исполнителя
            if (vm.role == UserRole.EXECUTOR) {
                Spacer(Modifier.height(8.dp))

                if (item.status == RequestStatus.ASSIGNED) {
                    Button(
                        onClick = {
                            vm.updateStatus(item.id, RequestStatus.IN_PROGRESS)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Dark
                        )
                    ) {
                        Text("Принять в работу")
                    }
                } else if (item.status == RequestStatus.IN_PROGRESS) {
                    Button(
                        onClick = {
                            vm.updateStatus(item.id, RequestStatus.CHECK)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Dark
                        )
                    ) {
                        Text("Передать на проверку")
                    }
                }
            }

            // Оценка и отзыв сотрудника
            if (vm.role == UserRole.EMPLOYEE &&
                (item.status == RequestStatus.DONE ||
                        item.status == RequestStatus.CLOSED)
            ) {
                Spacer(Modifier.height(10.dp))

                if (item.rating == null) {
                    Button(
                        onClick = { showFeedbackDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Dark
                        )
                    ) {
                        Icon(Icons.Default.Star, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Оценить")
                    }
                } else {
                    Text(
                        "Ваша оценка: ${"★".repeat(item.rating)}${"☆".repeat(5 - item.rating)}",
                        color = Color(0xFF9B6B00),
                        fontWeight = FontWeight.Bold
                    )

                    if (item.feedback.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Отзыв: ${item.feedback}",
                            color = Color(0xFF817765),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }

    if (showFeedbackDialog) {
        FeedbackDialog(
            onDismiss = { showFeedbackDialog = false },
            onSubmit = { rating, feedback ->
                vm.submitFeedback(item.id, rating, feedback)
                showFeedbackDialog = false
            }
        )
    }
}

@Composable
private fun StatusPill(status: RequestStatus) {
    Surface(color = Soft, shape = CircleShape) {
        Text(
            status.title,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color = Color(0xFF795500),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ProfileScreen(vm: KaizenViewModel) {
    Header("Профиль", "Управление ролью и демонстрацией")

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Icon(
                    Icons.Default.AccountCircle,
                    null,
                    tint = Color(0xFFB87900),
                    modifier = Modifier.size(46.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(vm.role.title, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Dark)
                Text(
                    "Демонстрационный аккаунт Kaizen Store",
                    color = Color(0xFF817765),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Выберите роль для демонстрации:", fontWeight = FontWeight.Bold, color = Dark)
        Spacer(Modifier.height(8.dp))

        UserRole.values().forEach { role ->
            ListItem(
                headlineContent = { Text(role.title) },
                supportingContent = {
                    Text(
                        when (role) {
                            UserRole.EMPLOYEE -> "Создание проблем и предложений"
                            UserRole.ADMIN -> "Рассмотрение и распределение заявок"
                            UserRole.EXECUTOR -> "Выполнение назначенных задач"
                        }
                    )
                },
                leadingContent = { Icon(Icons.Default.Person, null) },
                trailingContent = {
                    if (vm.role == role) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFFB87900))
                    }
                },
                modifier = Modifier.clickable { vm.changeRole(role) }
            )
        }

        Spacer(Modifier.height(12.dp))
        Text("Версия 1.0 • Учебный прототип", color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
private fun FeedbackDialog(
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var rating by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Оцените результат", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Насколько вы довольны решением заявки?")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    (1..5).forEach { star ->
                        Text(
                            text = if (star <= rating) "★" else "☆",
                            fontSize = 34.sp,
                            color = Color(0xFFE0A000),
                            modifier = Modifier
                                .clickable { rating = star }
                                .padding(4.dp)
                        )
                    }
                }

                Text(
                    if (rating == 0) "Выберите оценку"
                    else "Вы выбрали: $rating из 5",
                    color = Color(0xFF817765),
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = { Text("Ваш комментарий") },
                    placeholder = { Text("Поделитесь впечатлением...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rating, feedback) },
                enabled = rating in 1..5,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Dark
                )
            ) {
                Text("Отправить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateRequestDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, RequestKind, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(RequestKind.PROBLEM) }
    var category by remember { mutableStateOf("Заказы") }
    var effect by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новое обращение", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        kind == RequestKind.PROBLEM,
                        { kind = RequestKind.PROBLEM },
                        label = { Text("Проблема") }
                    )
                    FilterChip(
                        kind == RequestKind.IDEA,
                        { kind = RequestKind.IDEA },
                        label = { Text("Идея") }
                    )
                }

                OutlinedTextField(
                    title,
                    { title = it },
                    label = { Text("Название") },
                    singleLine = true
                )

                OutlinedTextField(
                    description,
                    { description = it },
                    label = { Text("Описание") },
                    minLines = 2
                )

                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        category,
                        {},
                        readOnly = true,
                        label = { Text("Категория") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                        },
                        modifier = Modifier.menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded,
                        { expanded = false }
                    ) {
                        listOf(
                            "Заказы",
                            "Склад",
                            "Обслуживание",
                            "Доставка",
                            "Персонал"
                        ).forEach {
                            DropdownMenuItem(
                                text = { Text(it) },
                                onClick = {
                                    category = it
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                if (kind == RequestKind.IDEA) {
                    OutlinedTextField(
                        effect,
                        { effect = it },
                        label = { Text("Ожидаемый эффект") },
                        minLines = 2
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(title, description, kind, category, effect)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Dark
                )
            ) {
                Text("Отправить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}