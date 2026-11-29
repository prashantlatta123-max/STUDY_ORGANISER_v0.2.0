
package com.sarotech.studyorganiser

import android.app.TimePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.animateContentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sarotech.studyorganiser.data.*
import com.sarotech.studyorganiser.reminders.ChimeScheduler
import com.sarotech.studyorganiser.util.DateUtils
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudyOrganiserApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyOrganiserApp() {
    val context = LocalContext.current
    val db = remember { AppDatabase.get(context) }
    val repo = remember { StudyRepository(db) }
    val scope = rememberCoroutineScope()

    // Declare state before using it in Flow collection.
    var selectedTaskDate by remember {
        mutableStateOf(DateUtils.today())
    }

    val exams by repo.exams.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val routines by repo.routines.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val tasks by repo.tasksFor(selectedTaskDate)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val docs by repo.documents.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    var selected by remember { mutableIntStateOf(0) }

    val prefs = remember {
        context.getSharedPreferences("study_prefs", 0)
    }

    var darkTheme by remember {
        mutableStateOf(prefs.getBoolean("dark_theme", false))
    }

    var animationsEnabled by remember {
        mutableStateOf(prefs.getBoolean("animations_enabled", true))
    }

    var showOnboarding by remember {
        mutableStateOf(
            !prefs.getBoolean("setup_done", false)
        )
    }

    var taskTitle by remember { mutableStateOf("") }
    var examName by remember { mutableStateOf("") }
    var routineName by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }

    var examDate by remember {
        mutableStateOf(LocalDate.now().plusDays(90).toString())
    }

    var taskDate by remember {
        mutableStateOf(DateUtils.today())
    }

    var taskTime by remember {
        mutableStateOf("08:00")
    }

    var chimeTime by remember {
        mutableStateOf("08:00")
    }

    var message by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        repo.rolloverMissedTasks(DateUtils.today())
    }

    val colors = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFFE1B52E),
            secondary = Color(0xFFB83B4B),
            background = Color(0xFF17181B),
            surface = Color(0xFF24262A),
            onSurface = Color(0xFFF0F0F0)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF9D2939),
            secondary = Color(0xFFC49A24),
            background = Color(0xFFE9EBEF),
            surface = Color(0xFFF7F8FA),
            onSurface = Color(0xFF252830)
        )
    }

    MaterialTheme(colorScheme = colors) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.study_organiser_logo),
                                contentDescription = "Study Organiser logo",
                                modifier = Modifier.size(30.dp)
                            )
                            Text("STUDY ORGANISER")
                        }
                    },
                    actions = {
                        IconButton(onClick = { selected = 6 }) {
                            Icon(Icons.Default.Settings, "Settings")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    val labels = listOf(
                        "Home", "Routine", "Tasks",
                        "Exams", "Files", "Reports"
                    )

                    val icons = listOf(
                        Icons.Default.Home,
                        Icons.Default.Schedule,
                        Icons.Default.CheckCircle,
                        Icons.Default.Flag,
                        Icons.Default.Folder,
                        Icons.Default.BarChart
                    )

                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = {
                                Icon(icons[index], contentDescription = label)
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->

            if (showOnboarding) {
                OnboardingScreen(
                    onFinish = {
                        prefs.edit()
                            .putBoolean("setup_done", true)
                            .apply()
                        showOnboarding = false
                    },
                    onSkip = {
                        prefs.edit()
                            .putBoolean("setup_done", true)
                            .apply()
                        showOnboarding = false
                    }
                )
            } else {

                when (selected) {

                    0 -> DashboardScreen(
                        exams,
                        tasks,
                        routines,
                        animationsEnabled,
                        Modifier.padding(padding)
                    )

                    1 -> RoutineScreen(
                        routines,
                        routineName,
                        { routineName = it },
                        subject,
                        { subject = it },
                        { title, sub, start, end ->
                            scope.launch {
                                repo.addRoutine(title, sub, start, end)
                                routineName = ""
                            }
                        },
                        Modifier.padding(padding)
                    )

                    2 -> TaskScreen(
                        tasks,
                        taskTitle,
                        { taskTitle = it },
                        taskDate,
                        {
                            taskDate = it
                            selectedTaskDate = it
                        },
                        taskTime,
                        { taskTime = it },
                        { title, date, time ->
                            scope.launch {
                                repo.addTask(title, "", date, time)
                                taskTitle = ""
                                selectedTaskDate = date
                            }
                        },
                        { task, status ->
                            scope.launch {
                                repo.setTaskStatus(task, status)
                            }
                        },
                        Modifier.padding(padding)
                    )

                    3 -> ExamScreen(
                        exams,
                        examName,
                        { examName = it },
                        examDate,
                        { examDate = it },
                        { name, date ->
                            scope.launch {
                                repo.addExam(name, date)
                                examName = ""
                            }
                        },
                        Modifier.padding(padding)
                    )

                    4 -> DocumentScreen(
                        docs,
                        { uri, name, mime, size, path ->
                            scope.launch {
                                repo.addDocument(
                                    DocumentEntity(
                                        displayName = name,
                                        storedPath = path,
                                        mimeType = mime,
                                        sizeBytes = size
                                    )
                                )
                            }
                        },
                        { doc ->
                            runCatching {
                                val file = java.io.File(doc.storedPath)
                                val contentUri =
                                    androidx.core.content.FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        file
                                    )

                                val viewIntent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW
                                ).apply {
                                    setDataAndType(contentUri, doc.mimeType)
                                    addFlags(
                                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    )
                                }

                                context.startActivity(viewIntent)
                            }.onFailure {
                                message =
                                    "Unable to open this file. A compatible viewer may not be installed."
                            }
                        },
                        { doc ->
                            java.io.File(doc.storedPath).delete()
                            scope.launch {
                                repo.deleteDocument(doc)
                            }
                        },
                        Modifier.padding(padding)
                    )

                    5 -> ReportsScreen(
                        tasks,
                        Modifier.padding(padding)
                    )

                    else -> SettingsScreen(
                        chimeTime,
                        { chimeTime = it },
                        darkTheme,
                        { enabled ->
                            darkTheme = enabled
                            prefs.edit()
                                .putBoolean("dark_theme", enabled)
                                .apply()
                        },
                        animationsEnabled,
                        { enabled ->
                            animationsEnabled = enabled
                            prefs.edit()
                                .putBoolean("animations_enabled", enabled)
                                .apply()
                        },
                        {
                            val parts = chimeTime.split(":")
                            val h = parts.getOrNull(0)?.toIntOrNull() ?: 8
                            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0

                            prefs.edit()
                                .putBoolean("chime_enabled", true)
                                .putInt("chime_hour", h)
                                .putInt("chime_minute", m)
                                .apply()

                            ChimeScheduler.scheduleDaily(context, h, m)
                            message = "Daily chime scheduled for $chimeTime"
                        },
                        {
                            ChimeScheduler.cancel(context)

                            prefs.edit()
                                .putBoolean("chime_enabled", false)
                                .apply()

                            message = "Daily chime disabled"
                        },
                        Modifier.padding(padding)
                    )
                }
            }

            message?.let { msg ->
                AlertDialog(
                    onDismissRequest = { message = null },
                    confirmButton = {
                        TextButton(onClick = { message = null }) {
                            Text("OK")
                        }
                    },
                    text = { Text(msg) }
                )
            }
        }
    }
}

@Composable
private fun OnboardingScreen(
    onFinish: () -> Unit,
    onSkip: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

    val pages = listOf(
        "Welcome to Study Organiser" to
            "By Prashant Latta • SAROTECH",

        "Language" to
            "The app follows your Android system language. Unsupported languages fall back to English.",

        "Set up your exam" to
            "Add one or more government exams and their target dates.",

        "Add your syllabus" to
            "Import a syllabus document or create subjects and topics manually.",

        "Plan your routine" to
            "Create study blocks, breaks and daily tasks.",

        "Reminders & storage" to
            "Choose a fixed daily chime time. Documents are stored locally on this device."
    )

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "STEP ${step + 1} / ${pages.size}",
            style = MaterialTheme.typography.labelLarge
        )

        LinearProgressIndicator(
            progress = { (step + 1f) / pages.size },
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            pages[step].first,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            pages[step].second,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onSkip) {
                Text("Skip setup")
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    if (step == pages.lastIndex) onFinish()
                    else step++
                }
            ) {
                Text(
                    if (step == pages.lastIndex) "Finish"
                    else "Continue"
                )
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    exams: List<ExamEntity>,
    tasks: List<TaskEntity>,
    routines: List<RoutineEntity>,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Today • ${DateUtils.today()}",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            Card(
                Modifier.then(
                    if (animationsEnabled) Modifier.animateContentSize()
                    else Modifier
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Exam countdowns",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (exams.isEmpty()) {
                        Text("Add your first exam to start a countdown.")
                    }

                    exams.forEach { exam ->
                        val days = DateUtils.daysUntil(exam.examDateMillis)

                        ListItem(
                            headlineContent = { Text(exam.name) },
                            supportingContent = {
                                Text(
                                    when {
                                        days < 0 -> "Exam date passed"
                                        days == 0L -> "Exam day"
                                        else -> "$days days remaining"
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }

        item {
            Card(
                Modifier.then(
                    if (animationsEnabled) Modifier.animateContentSize()
                    else Modifier
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Today's task status",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        "${tasks.count { it.status == "COMPLETED" }} completed • " +
                            "${tasks.count { it.status != "COMPLETED" }} remaining"
                    )
                }
            }
        }

        item {
            Card(
                Modifier.then(
                    if (animationsEnabled) Modifier.animateContentSize()
                    else Modifier
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Today's routine",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (routines.isEmpty()) {
                        Text("Add your study routine from the Routine tab.")
                    }

                    routines.forEach {
                        Text("${it.startTime}–${it.endTime}  ${it.title}")
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineScreen(
    items: List<RoutineEntity>,
    title: String,
    setTitle: (String) -> Unit,
    subject: String,
    setSubject: (String) -> Unit,
    onAdd: (String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var start by remember { mutableStateOf("08:00") }
    var end by remember { mutableStateOf("10:00") }

    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Daily Routine", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            title,
            setTitle,
            label = { Text("Activity") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            subject,
            setSubject,
            label = { Text("Subject (optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                start,
                { start = it },
                label = { Text("Start HH:mm") },
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                end,
                { end = it },
                label = { Text("End HH:mm") },
                modifier = Modifier.weight(1f)
            )
        }

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    onAdd(title, subject, start, end)
                }
            }
        ) {
            Text("Add routine")
        }

        HorizontalDivider()

        LazyColumn {
            items(items) {
                Text(
                    "${it.startTime}–${it.endTime}  ${it.title}  ${it.subject}",
                    Modifier.padding(8.dp)
                )
            }
        }
    }
}

@Composable
private fun TaskScreen(
    items: List<TaskEntity>,
    title: String,
    setTitle: (String) -> Unit,
    date: String,
    setDate: (String) -> Unit,
    time: String,
    setTime: (String) -> Unit,
    onAdd: (String, String, String) -> Unit,
    onStatus: (TaskEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Daily Tasks", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            title,
            setTitle,
            label = { Text("New task") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            date,
            setDate,
            label = { Text("Due date YYYY-MM-DD") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            time,
            setTime,
            label = { Text("Time HH:mm") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (title.isNotBlank()) onAdd(title, date, time)
            }
        ) {
            Text("Add task")
        }

        Text("Tasks for $date", style = MaterialTheme.typography.titleMedium)

        LazyColumn {
            items(items) { task ->
                Card(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            task.title,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("${task.dueDate} ${task.dueTime} • ${task.status}")

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(
                                onClick = { onStatus(task, "COMPLETED") }
                            ) { Text("Complete") }

                            TextButton(
                                onClick = { onStatus(task, "IN_PROGRESS") }
                            ) { Text("In progress") }

                            TextButton(
                                onClick = { onStatus(task, "PENDING") }
                            ) { Text("Undo") }

                            TextButton(
                                onClick = { onStatus(task, "SKIPPED") }
                            ) { Text("Skip") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamScreen(
    items: List<ExamEntity>,
    name: String,
    setName: (String) -> Unit,
    date: String,
    setDate: (String) -> Unit,
    onAdd: (String, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Exam Countdown", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            name,
            setName,
            label = { Text("Exam name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            date,
            setDate,
            label = { Text("Exam date YYYY-MM-DD") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                runCatching {
                    LocalDate.parse(date)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                }.onSuccess {
                    if (name.isNotBlank()) onAdd(name, it)
                }
            }
        ) {
            Text("Add exam")
        }

        LazyColumn {
            items(items) { exam ->
                val days = DateUtils.daysUntil(exam.examDateMillis)

                Card(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            exam.name,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            when {
                                days < 0 -> "Date passed"
                                days == 0L -> "Today is exam day"
                                else -> "$days days remaining"
                            },
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentScreen(
    items: List<DocumentEntity>,
    onImported: (android.net.Uri, String, String, Long, String) -> Unit,
    onOpen: (DocumentEntity) -> Unit,
    onDelete: (DocumentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val resolver = context.contentResolver

                val name = resolver.query(
                    uri,
                    arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                } ?: "Imported document"

                val mime = resolver.getType(uri) ?: "application/octet-stream"

                val input = resolver.openInputStream(uri)
                    ?: error("Cannot open selected file")

                val dir = java.io.File(
                    context.filesDir,
                    "documents"
                ).apply {
                    mkdirs()
                }

                val safeName = name.replace(
                    Regex("[^A-Za-z0-9._-]"),
                    "_"
                )

                val target = java.io.File(
                    dir,
                    "${System.currentTimeMillis()}_$safeName"
                )

                input.use { source ->
                    target.outputStream().use { destination ->
                        source.copyTo(destination)
                    }
                }

                onImported(
                    uri,
                    name,
                    mime,
                    target.length(),
                    target.absolutePath
                )
            }
        }
    }

    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Documents", style = MaterialTheme.typography.headlineSmall)

        Button(
            onClick = {
                launcher.launch(
                    arrayOf(
                        "application/pdf",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/msword",
                        "text/plain",
                        "image/*"
                    )
                )
            }
        ) {
            Text("Import PDF / DOCX / DOC / TXT / Image")
        }

        Text("Imported files are copied into app-private local storage.")

        LazyColumn {
            items(items) { doc ->
                ListItem(
                    headlineContent = { Text(doc.displayName) },
                    supportingContent = {
                        Text("${doc.mimeType} • ${doc.sizeBytes / 1024} KB")
                    },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { onOpen(doc) }) {
                                Icon(
                                    Icons.Default.OpenInNew,
                                    "Open document"
                                )
                            }

                            IconButton(onClick = { onDelete(doc) }) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    "Delete document"
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ReportsScreen(
    tasks: List<TaskEntity>,
    modifier: Modifier = Modifier
) {
    val done = tasks.count { it.status == "COMPLETED" }
    val total = tasks.size

    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Daily Report", style = MaterialTheme.typography.headlineSmall)
        Text("Completed: $done")
        Text("Pending / other: ${total - done}")
        Text("Completion: ${if (total == 0) 0 else done * 100 / total}%")
    }
}

@Composable
private fun SettingsScreen(
    chime: String,
    setChime: (String) -> Unit,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    animationsEnabled: Boolean,
    onAnimationsChange: (Boolean) -> Unit,
    onEnable: () -> Unit,
    onDisable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val notificationPermission =
        androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) onEnable()
        }

    val parts = chime.split(":")

    var hour by remember(chime) {
        mutableIntStateOf(parts.getOrNull(0)?.toIntOrNull() ?: 8)
    }

    var minute by remember(chime) {
        mutableIntStateOf(parts.getOrNull(1)?.toIntOrNull() ?: 0)
    }

    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        Text("Appearance", style = MaterialTheme.typography.titleMedium)

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Dark theme")
                Text(
                    "Switch between Frost Light and Charcoal Dark",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Switch(
                checked = darkTheme,
                onCheckedChange = onThemeChange
            )
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Premium animations")
                Text(
                    "Smooth transitions and subtle motion",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Switch(
                checked = animationsEnabled,
                onCheckedChange = onAnimationsChange
            )
        }

        Text(
            "Daily fixed-time Chime",
            style = MaterialTheme.typography.titleMedium
        )

        Text("Selected time: %02d:%02d".format(hour, minute))

        Button(
            onClick = {
                TimePickerDialog(
                    context,
                    { _, h, m ->
                        hour = h
                        minute = m
                        setChime("%02d:%02d".format(h, m))
                    },
                    hour,
                    minute,
                    false
                ).show()
            }
        ) {
            Text("Choose chime time")
        }

        Button(
            onClick = {
                if (
                    android.os.Build.VERSION.SDK_INT >= 33 &&
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.POST_NOTIFICATIONS
                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermission.launch(
                        android.Manifest.permission.POST_NOTIFICATIONS
                    )
                } else {
                    onEnable()
                }
            }
        ) {
            Text("Enable daily chime")
        }

        OutlinedButton(onClick = onDisable) {
            Text("Disable chime")
        }

        Text(
            "Animations preference is saved on this device. " +
                "Screens that do not yet use animated transitions remain static."
        )

        Text(
            "Language currently follows the Android system language. " +
                "Full in-app language packs are not yet complete."
        )
    }
}
