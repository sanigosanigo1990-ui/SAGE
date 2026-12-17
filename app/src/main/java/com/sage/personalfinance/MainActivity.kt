package com.sage.personalfinance

import android.content.Context
import android.net.Uri
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image as ImageIcon
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.ui.platform.LocalLayoutDirection
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

private val Navy = Color(0xFF101C2C)
private val Gold = Color(0xFFD8B46A)
private val Green = Color(0xFF16845B)
private val Red = Color(0xFFC94C4C)
private val SurfaceLight = Color(0xFFF4F6F9)

data class MoneyEntry(
    val id: Long,
    val title: String,
    val amount: Double,
    val income: Boolean,
    val date: String,
    val note: String,
    val attachmentUri: String?,
    val attachmentName: String?
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FinanceApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("personal_finance", Context.MODE_PRIVATE) }
    var entries by remember { mutableStateOf(loadEntries(prefs)) }
    var showAdd by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("الكل") }
    var profileName by remember { mutableStateOf(prefs.getString("profile_name", "") ?: "") }
    var profilePhone by remember { mutableStateOf(prefs.getString("profile_phone", "") ?: "") }
    var profileEmail by remember { mutableStateOf(prefs.getString("profile_email", "") ?: "") }
    var screen by remember { mutableStateOf("loading") }

    LaunchedEffect(Unit) {
        delay(2100)
        screen = if (profileName.isBlank()) "profile" else "home"
    }

    fun save(newEntries: List<MoneyEntry>) {
        entries = newEntries
        prefs.edit().putString("entries", encodeEntries(newEntries)).apply()
    }

    fun saveProfile(name: String, phone: String, email: String) {
        profileName = name.trim()
        profilePhone = phone.trim()
        profileEmail = email.trim()
        prefs.edit()
            .putString("profile_name", profileName)
            .putString("profile_phone", profilePhone)
            .putString("profile_email", profileEmail)
            .apply()
        screen = "home"
    }

    val incomeTotal = entries.filter { it.income }.sumOf { it.amount }
    val expenseTotal = entries.filter { !it.income }.sumOf { it.amount }
    val balance = incomeTotal - expenseTotal
    val currency = remember { NumberFormat.getNumberInstance(Locale("ar", "MA")) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        when (screen) {
            "loading" -> LoadingScreen()
            "profile" -> ProfileScreen(
                initialName = profileName,
                initialPhone = profilePhone,
                initialEmail = profileEmail,
                canGoBack = profileName.isNotBlank(),
                onBack = { screen = "home" },
                onSave = ::saveProfile
            )
            else -> Scaffold(
                containerColor = SurfaceLight,
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Sage Personal Finance", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("مرحباً ${profileName.ifBlank { "بك" }} • إدارة أموالك", color = Gold, fontSize = 12.sp, maxLines = 1)
                            }
                        },
                        actions = {
                            IconButton(onClick = { screen = "profile" }) {
                                Icon(Icons.Default.Person, contentDescription = "معلومات المستخدم", tint = Gold)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy)
                    )
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = { showAdd = true },
                        containerColor = Gold,
                        contentColor = Navy
                    ) { Icon(Icons.Default.Add, contentDescription = "إضافة عملية") }
                }
            ) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(44.dp).background(Gold.copy(alpha = .18f), CircleShape), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Navy, modifier = Modifier.size(25.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(profileName, color = Navy, fontWeight = FontWeight.Bold)
                                    Text(profileEmail, color = Color.Gray, fontSize = 11.sp)
                                    if (profilePhone.isNotBlank()) Text(profilePhone, color = Color.Gray, fontSize = 11.sp)
                                }
                                TextButton(onClick = { screen = "profile" }) { Text("تعديل", color = Navy) }
                            }
                        }
                    }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Navy),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(20.dp)) {
                                Text("الرصيد الحالي", color = Color.LightGray, fontSize = 14.sp)
                                Text("${currency.format(balance)} درهم", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(18.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    SummaryTile("المداخيل", incomeTotal, Green, Modifier.weight(1f), currency)
                                    SummaryTile("المصاريف", expenseTotal, Red, Modifier.weight(1f), currency)
                                }
                            }
                        }
                    }
                    item {
                        Text("إدارة العمليات", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Navy)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("الكل", "المداخيل", "المصاريف").forEach { option ->
                                FilterChip(selected = filter == option, onClick = { filter = option }, label = { Text(option) })
                            }
                        }
                    }
                    val visible = entries.filter {
                        when (filter) {
                            "المداخيل" -> it.income
                            "المصاريف" -> !it.income
                            else -> true
                        }
                    }.sortedByDescending { it.id }
                    if (visible.isEmpty()) {
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.ReceiptLong, null, tint = Gold, modifier = Modifier.size(38.dp))
                                    Text("لا توجد عمليات بعد", fontWeight = FontWeight.SemiBold, color = Navy)
                                    Text("اضغط + لإضافة أول مدخول أو مصروف", color = Color.Gray, fontSize = 12.sp)
                                }
                            }
                        }
                    } else {
                        items(visible, key = { it.id }) { entry ->
                            EntryCard(entry, currency) { save(entries.filterNot { item -> item.id == entry.id }) }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddEntryDialog(
            onDismiss = { showAdd = false },
            onSave = { entry -> save(entries + entry); showAdd = false }
        )
    }
}

@Composable
private fun LoadingScreen() {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 1850, easing = FastOutSlowInEasing),
        label = "splash-progress"
    )
    val infinite = androidx.compose.animation.core.rememberInfiniteTransition(label = "splash-glow")
    val glow by infinite.animateFloat(
        initialValue = .35f, targetValue = .9f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ), label = "splash-pulse"
    )
    Box(
        Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF07111F), Color(0xFF142B43), Color(0xFF091522)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp)) {
            Box(
                Modifier.size(118.dp).border(1.dp, Gold.copy(alpha = glow), CircleShape)
                    .padding(9.dp).background(Brush.linearGradient(listOf(Color(0xFFF2D99B), Gold, Color(0xFF9A7137))), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("S", color = Navy, fontSize = 68.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(28.dp))
            Text("SAGE", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 7.sp)
            Text("PERSONAL FINANCE", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 3.sp)
            Spacer(Modifier.height(14.dp))
            Text("تحكّم بأموالك. اصنع مستقبلك.", color = Color.White.copy(alpha = .82f), fontSize = 14.sp)
            Spacer(Modifier.height(42.dp))
            Box(Modifier.fillMaxWidth(.68f).height(4.dp).background(Color.White.copy(alpha = .16f), RoundedCornerShape(20.dp))) {
                Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(Brush.horizontalGradient(listOf(Gold, Color(0xFFFFE8B0))), RoundedCornerShape(20.dp)))
            }
            Spacer(Modifier.height(13.dp))
            Text("جارٍ تجهيز مساحتك المالية…", color = Color.White.copy(alpha = .68f), fontSize = 12.sp)
        }
    }
}

@Composable
private fun ProfileScreen(
    initialName: String,
    initialPhone: String,
    initialEmail: String,
    canGoBack: Boolean,
    onBack: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var phone by remember(initialPhone) { mutableStateOf(initialPhone) }
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    var error by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Navy, Color(0xFF1A3550), SurfaceLight))),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            if (canGoBack) IconButton(onClick = onBack) { Icon(Icons.Default.ArrowForward, contentDescription = "رجوع", tint = Color.White) }
            Spacer(Modifier.weight(1f))
            Text("SAGE PERSONAL", color = Gold, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.size(76.dp).background(Gold.copy(alpha = .18f), CircleShape).border(1.dp, Gold, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, contentDescription = null, tint = Gold, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("ملفك الشخصي", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("أدخل معلوماتك لإعداد تجربتك", color = Color.White.copy(alpha = .72f), fontSize = 13.sp)
        Spacer(Modifier.height(25.dp))
        Card(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 18.dp),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Text("المعلومات الشخصية", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("هذه المعلومات تبقى محفوظة على جهازك فقط.", color = Color.Gray, fontSize = 12.sp)
                OutlinedTextField(
                    value = name, onValueChange = { name = it; error = "" }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("الاسم الكامل") }, leadingIcon = { Icon(Icons.Default.Person, null) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it; error = "" }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("رقم الهاتف") }, leadingIcon = { Icon(Icons.Default.Phone, null) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it.trim(); error = "" }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("البريد الإلكتروني") }, leadingIcon = { Icon(Icons.Default.Email, null) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                    shape = RoundedCornerShape(14.dp)
                )
                if (error.isNotBlank()) Text(error, color = Red, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        when {
                            name.isBlank() -> error = "يرجى إدخال الاسم الكامل"
                            phone.isBlank() -> error = "يرجى إدخال رقم الهاتف"
                            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> error = "يرجى إدخال بريد إلكتروني صحيح"
                            else -> onSave(name, phone, email)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Navy)
                ) { Text("حفظ المعلومات والمتابعة", fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun SummaryTile(label: String, amount: Double, color: Color, modifier: Modifier, nf: NumberFormat) {
    Column(modifier.background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp)).padding(12.dp)) {
        Text(label, color = Color.LightGray, fontSize = 12.sp)
        Text("${nf.format(amount)} د.م", color = color, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun EntryCard(entry: MoneyEntry, nf: NumberFormat, onDelete: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(if (entry.income) Green.copy(alpha = .12f) else Red.copy(alpha = .12f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Text(if (entry.income) "＋" else "−", color = if (entry.income) Green else Red, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(entry.title, color = Navy, fontWeight = FontWeight.Bold)
                Text("${entry.date}${if (entry.attachmentName != null) " • مرفق: ${entry.attachmentName}" else ""}", color = Color.Gray, fontSize = 11.sp, maxLines = 2)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${if (entry.income) "+" else "−"}${nf.format(entry.amount)} د.م", color = if (entry.income) Green else Red, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Gray, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEntryDialog(onDismiss: () -> Unit, onSave: (MoneyEntry) -> Unit) {
    val context = LocalContext.current
    var income by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var attachment by remember { mutableStateOf<Uri?>(null) }
    var attachmentName by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            attachment = uri
            attachmentName = queryDisplayName(context, uri)
        }
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            attachment = uri
            attachmentName = queryDisplayName(context, uri)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة عملية جديدة", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = income, onClick = { income = true }, label = { Text("مدخول") })
                    FilterChip(selected = !income, onClick = { income = false }, label = { Text("مصروف") })
                }
                OutlinedTextField(value = title, onValueChange = { title = it; error = false }, label = { Text("البيان / الوصف") }, singleLine = true)
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("المبلغ بالدرهم") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظات (اختياري)") }, minLines = 2)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { filePicker.launch(arrayOf("*/*")) }) {
                        Icon(Icons.Default.AttachFile, null); Spacer(Modifier.width(4.dp)); Text("ملف")
                    }
                    OutlinedButton(onClick = { imagePicker.launch(arrayOf("image/*")) }) {
                        Icon(Icons.Default.ImageIcon, null); Spacer(Modifier.width(4.dp)); Text("صورة")
                    }
                }
                if (attachmentName != null) {
                    Text("المرفق: $attachmentName", color = Green, fontSize = 12.sp)
                    val isImage = attachment?.let { context.contentResolver.getType(it)?.startsWith("image/") == true } == true
                    if (isImage && attachment != null) {
                        AsyncImage(
                            model = attachment,
                            contentDescription = "معاينة الصورة المرفقة",
                            modifier = Modifier.fillMaxWidth().heightIn(max = 170.dp)
                        )
                    }
                    OutlinedButton(onClick = {
                        attachment?.let { uri ->
                            val mime = context.contentResolver.getType(uri) ?: "*/*"
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(uri, mime)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            try { context.startActivity(Intent.createChooser(intent, "فتح المرفق")) }
                            catch (_: Exception) { }
                        }
                    }) {
                        Icon(Icons.Default.Description, null)
                        Spacer(Modifier.width(6.dp))
                        Text("فتح الملف بتطبيق مناسب")
                    }
                }
                if (error) Text("أدخل وصفاً ومبلغاً صحيحاً أكبر من صفر", color = Red, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(onClick = {
                val value = amount.replace(',', '.').toDoubleOrNull()
                if (title.isBlank() || value == null || value <= 0.0) {
                    error = true
                } else {
                    onSave(MoneyEntry(System.currentTimeMillis(), title.trim(), value, income, LocalDate.now().toString(), note.trim(), attachment?.toString(), attachmentName))
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Navy)) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

private fun queryDisplayName(context: Context, uri: Uri): String {
    return try {
        context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else uri.lastPathSegment ?: "مرفق"
        } ?: (uri.lastPathSegment ?: "مرفق")
    } catch (_: Exception) { uri.lastPathSegment ?: "مرفق" }
}

private fun encodeEntries(entries: List<MoneyEntry>): String {
    val array = JSONArray()
    entries.forEach { e ->
        array.put(JSONObject().apply {
            put("id", e.id); put("title", e.title); put("amount", e.amount)
            put("income", e.income); put("date", e.date); put("note", e.note)
            put("attachmentUri", e.attachmentUri ?: JSONObject.NULL)
            put("attachmentName", e.attachmentName ?: JSONObject.NULL)
        })
    }
    return array.toString()
}

private fun loadEntries(prefs: android.content.SharedPreferences): List<MoneyEntry> {
    return try {
        val array = JSONArray(prefs.getString("entries", "[]"))
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            MoneyEntry(
                o.getLong("id"), o.getString("title"), o.getDouble("amount"),
                o.getBoolean("income"), o.getString("date"), o.optString("note"),
                o.optString("attachmentUri").takeIf { it.isNotBlank() && it != "null" },
                o.optString("attachmentName").takeIf { it.isNotBlank() && it != "null" }
            )
        }
    } catch (_: Exception) { emptyList() }
}
