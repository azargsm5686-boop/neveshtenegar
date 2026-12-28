package ir.neveshtenegar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private data class Backdrop(val name: String, val colors: List<Color>)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NeveshteNegarApp() }
    }
}

@Composable
private fun NeveshteNegarApp() {
    val backdrops = listOf(
        Backdrop("غروب گرم", listOf(Color(0xFF704B45), Color(0xFFE2A477))),
        Backdrop("سبز آرام", listOf(Color(0xFF234E45), Color(0xFF9AB79A))),
        Backdrop("آبی مینیمال", listOf(Color(0xFF263B59), Color(0xFF91A9C5))),
        Backdrop("کرم روشن", listOf(Color(0xFFB88C68), Color(0xFFF0DCC2)))
    )
    var selected by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("یک شروع تازه") }
    var body by remember { mutableStateOf("هر روز فرصتی‌ست برای ساختن چیزی زیبا.") }
    var subtitle by remember { mutableStateOf("امروز را زندگی کن") }
    var author by remember { mutableStateOf("با مهر، من") }
    var date by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Color(0xFF46675B),
        secondary = Color(0xFFB7835D),
        background = Color(0xFFF7F5F0)
    )) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Scaffold(containerColor = Color(0xFFF7F5F0)) { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding)
                        .verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("نوشته‌نگار", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF29483D))
                        Text("تصویرنوشتهٔ فارسی خودت را بساز", color = Color(0xFF68766F))
                    }

                    Text("پیش‌نمایش", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Box(
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                            .background(Brush.linearGradient(backdrops[selected].colors), RoundedCornerShape(24.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            if (brand.isNotBlank()) Text(brand, color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                            Text(title.ifBlank { "عنوان تصویرنوشته" }, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            Text(body.ifBlank { "متن اصلی شما اینجا نمایش داده می‌شود." }, color = Color.White, fontSize = 17.sp, lineHeight = 28.sp)
                            Text(subtitle, color = Color.White.copy(alpha = .9f), fontSize = 14.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(listOf(author, date).filter { it.isNotBlank() }.joinToString("  •  "), color = Color.White.copy(alpha = .85f), fontSize = 12.sp)
                        }
                    }

                    Text("پس‌زمینه", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        backdrops.forEachIndexed { index, backdrop ->
                            FilterChip(
                                selected = selected == index,
                                onClick = { selected = index },
                                label = { Text(backdrop.name, fontSize = 11.sp) }
                            )
                        }
                    }

                    Text("متن‌های تصویر", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    EditorField("عنوان", title, { title = it })
                    EditorField("متن اصلی", body, { body = it }, singleLine = false)
                    EditorField("زیرعنوان", subtitle, { subtitle = it })
                    EditorField("امضا / نویسنده", author, { author = it })
                    EditorField("تاریخ", date, { date = it })
                    EditorField("نام برند یا لوگو (متنی)", brand, { brand = it })

                    OutlinedButton(onClick = {
                        title = "یک شروع تازه"
                        body = "هر روز فرصتی‌ست برای ساختن چیزی زیبا."
                        subtitle = "امروز را زندگی کن"
                        author = "با مهر، من"
                        date = ""
                        brand = ""
                        selected = 0
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("بازنشانی نمونه")
                    }
                    Text(
                        "این نسخه، پیش‌نمایش اولیهٔ ویرایشگر است. خروجی تصویر، فونت‌های قابل انتخاب و ذخیرهٔ قالب‌ها در گام‌های بعدی اضافه می‌شوند.",
                        color = Color(0xFF68766F), fontSize = 12.sp, lineHeight = 19.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        shape = RoundedCornerShape(14.dp)
    )
}
