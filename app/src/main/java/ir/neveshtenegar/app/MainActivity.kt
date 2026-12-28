package ir.neveshtenegar.app

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private data class Backdrop(val name: String, val a: Int, val b: Int)
private data class Design(val title:String, val body:String, val subtitle:String, val author:String, val date:String, val brand:String, val background:Int, val font:String, val size:Int, val textColor:Long)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { NeveshteNegarApp(this) } }
}

@Composable
private fun NeveshteNegarApp(activity: MainActivity) {
    val backgrounds = listOf(
        Backdrop("غروب",0xFF704B45.toInt(),0xFFE2A477.toInt()),
        Backdrop("جنگل",0xFF234E45.toInt(),0xFF9AB79A.toInt()),
        Backdrop("اقیانوس",0xFF263B59.toInt(),0xFF91A9C5.toInt()),
        Backdrop("کرم",0xFFB88C68.toInt(),0xFFF0DCC2.toInt()),
        Backdrop("یاسی",0xFF59476F.toInt(),0xFFC7A9CE.toInt()),
        Backdrop("شب",0xFF171D36.toInt(),0xFF485477.toInt())
    )
    var bg by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("یک شروع تازه") }
    var body by remember { mutableStateOf("هر روز فرصتی‌ست برای ساختن چیزی زیبا.") }
    var subtitle by remember { mutableStateOf("امروز را زندگی کن") }
    var author by remember { mutableStateOf("با مهر، من") }
    var date by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var font by remember { mutableStateOf("Vazirmatn") }
    var fontSize by remember { mutableFloatStateOf(27f) }
    var textColor by remember { mutableStateOf(Color.White) }\n    var story by remember { mutableStateOf(false) }\n    var align by remember { mutableStateOf("وسط") }\n    var bold by remember { mutableStateOf(true) }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var message by remember { mutableStateOf("") }
    var templates by remember { mutableStateOf(loadTemplates(activity)) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) runCatching { activity.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } }.onSuccess { photo = it }
    }
    fun design() = Design(title,body,subtitle,author,date,brand,bg,font,fontSize.toInt(),textColor.value.toLong())
    fun apply(d:Design) { title=d.title; body=d.body; subtitle=d.subtitle; author=d.author; date=d.date; brand=d.brand; bg=d.background.coerceIn(backgrounds.indices); font=d.font; fontSize=d.size.toFloat(); textColor=Color(d.textColor.toULong()) }

    MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFF46675B),secondary=Color(0xFFB7835D),background=Color(0xFFF7F5F0))) {
        CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
            Scaffold(containerColor=Color(0xFFF7F5F0)) { pad ->
                Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("نوشته‌نگار",fontSize=29.sp,fontWeight=FontWeight.ExtraBold,color=Color(0xFF29483D))
                            Text("استودیوی کوچک تصویرنوشته‌های تو",color=Color(0xFF68766F),fontSize=13.sp)
                        }
                        Surface(shape=RoundedCornerShape(16.dp),color=Color(0xFFE4ECE5)) { Text("نسخه ۱",Modifier.padding(horizontal=12.dp,vertical=8.dp),color=Color(0xFF365548)) }
                    }
                    Text("پیش‌نمایش زنده",fontWeight=FontWeight.Bold,fontSize=18.sp)
                    DesignPreview(title,body,subtitle,author,date,brand,backgrounds[bg],photo,font,fontSize,textColor,align,bold,story)
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()) {
                        Button(onClick={ activity.saveImage(title,body,subtitle,author,date,brand,backgrounds[bg],photo,font,fontSize.toInt(),textColor,story); message="تصویر در گالری ذخیره شد." },modifier=Modifier.weight(1f)) { Icon(Icons.Default.FileDownload,null); Spacer(Modifier.width(6.dp)); Text("ذخیرهٔ تصویر") }
                        OutlinedButton(onClick={picker.launch("image/*")},modifier=Modifier.weight(1f)) { Icon(Icons.Default.AddPhotoAlternate,null); Spacer(Modifier.width(5.dp)); Text("عکس پس‌زمینه") }
                    }
                    Text("پس‌زمینه‌های آماده",fontWeight=FontWeight.Bold,fontSize=18.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        backgrounds.forEachIndexed { i,b ->
                            Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.width(66.dp).clickable { bg=i; photo=null }) {
                                Box(Modifier.size(54.dp).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(Color(b.a),Color(b.b)))).then(if(bg==i && photo==null) Modifier.border(3.dp,Color(0xFF46675B),RoundedCornerShape(15.dp)) else Modifier))
                                Text(b.name,fontSize=11.sp,color=Color(0xFF53645B))
                            }
                        }
                        OutlinedButton(onClick={ bg=(0 until backgrounds.size).random(); photo=null }) { Icon(Icons.Default.Shuffle,null); Text("تصادفی") }
                    }
                    Text("متن‌های تصویر",fontWeight=FontWeight.Bold,fontSize=18.sp)
                    Field("عنوان",title,{title=it})
                    Field("متن اصلی",body,{body=it},false)
                    Field("زیرعنوان",subtitle,{subtitle=it})
                    Field("امضا / نویسنده",author,{author=it})
                    Field("تاریخ",date,{date=it})
                    Field("نام برند یا لوگوی متنی",brand,{brand=it})
                    Text("قالب خروجی",fontWeight=FontWeight.Bold,fontSize=18.sp)\n                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { FilterChip(selected=!story,onClick={story=false},label={Text("پست مربعی ۱۰۸۰×۱۰۸۰")}); FilterChip(selected=story,onClick={story=true},label={Text("استوری ۱۰۸۰×۱۹۲۰")}) }\n                    Text("چیدمان متن",fontWeight=FontWeight.Bold)\n                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { listOf("راست","وسط","چپ").forEach { a -> FilterChip(selected=align==a,onClick={align=a},label={Text(a)}) } }\n                    Row(verticalAlignment=Alignment.CenterVertically) { Text("عنوان ضخیم",Modifier.weight(1f)); Switch(checked=bold,onCheckedChange={bold=it}) }\n                    Text("ظاهر نوشته",fontWeight=FontWeight.Bold,fontSize=18.sp)
                    Text("اندازهٔ عنوان: ${fontSize.toInt()}")
                    Slider(value=fontSize,onValueChange={fontSize=it},valueRange=18f..42f)
                    Text("فونت")
                    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        listOf("Vazirmatn","Shabnam","Samim","Sahel","Nastaliq").forEach { f -> FilterChip(selected=font==f,onClick={font=f},label={Text(f)}) }
                    }
                    Text("رنگ نوشته")
                    Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                        listOf(Color.White,Color(0xFF1D2722),Color(0xFFFFE3A6),Color(0xFFFFC7C7)).forEach { c ->
                            Box(Modifier.size(38.dp).clip(RoundedCornerShape(50)).background(c).border(if(textColor==c) 3.dp else 1.dp,Color(0xFF718078),RoundedCornerShape(50)).clickable { textColor=c })
                        }
                    }
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("قالب‌های ذخیره‌شده",fontWeight=FontWeight.Bold,fontSize=18.sp,modifier=Modifier.weight(1f))
                        FilledTonalButton(onClick={ templates=templates+design(); saveTemplates(activity,templates); message="قالب ذخیره شد." }) { Icon(Icons.Default.Save,null); Text("ذخیرهٔ قالب") }
                    }
                    if(templates.isEmpty()) Text("هنوز قالبی ذخیره نشده است.",color=Color.Gray)
                    templates.forEachIndexed { i,t ->
                        ElevatedCard {
                            Row(Modifier.fillMaxWidth().padding(10.dp),verticalAlignment=Alignment.CenterVertically) {
                                Text(t.title.ifBlank{"قالب بدون عنوان"},Modifier.weight(1f),fontWeight=FontWeight.Medium)
                                TextButton(onClick={apply(t);photo=null}) { Text("استفاده") }
                                TextButton(onClick={templates=templates.filterIndexed{idx,_->idx!=i};saveTemplates(activity,templates)}) { Text("حذف",color=Color(0xFFB34D4D)) }
                            }
                        }
                    }
                    if(message.isNotBlank()) Text(message,color=Color(0xFF356A4C),fontWeight=FontWeight.Medium)
                    Text("نکته: فونت‌های نمایشی فعلاً از خانواده‌های پیش‌فرض دستگاه استفاده می‌کنند؛ برای نمایش دقیق هر فونت، فایل فونت فارسی آن باید به پروژه افزوده شود.",fontSize=12.sp,color=Color(0xFF68766F))
                }
            }
        }
    }
}

@Composable private fun DesignPreview(title:String,body:String,subtitle:String,author:String,date:String,brand:String,bg:Backdrop,photo:Bitmap?,font:String,size:Float,color:Color,align:String,bold:Boolean,story:Boolean) {
    Box(Modifier.fillMaxWidth().aspectRatio(if(story) 0.5625f else 1f).clip(RoundedCornerShape(26.dp)).background(Brush.linearGradient(listOf(Color(bg.a),Color(bg.b)))),contentAlignment=Alignment.Center) {
        if(photo!=null) Image(photo.asImageBitmap(),null,modifier=Modifier.fillMaxSize(),contentScale=androidx.compose.ui.layout.ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=if(photo!=null).38f else .10f)))
        Column(Modifier.fillMaxWidth().padding(25.dp),horizontalAlignment=when(align){ "راست"->Alignment.End; "چپ"->Alignment.Start; else->Alignment.CenterHorizontally },verticalArrangement=Arrangement.spacedBy(13.dp)) {
            if(brand.isNotBlank()) Text(brand,color=color.copy(alpha=.85f),fontSize=12.sp)
            Text(title.ifBlank{"عنوان تصویرنوشته"},color=color,fontSize=size.sp,fontWeight=if(bold) FontWeight.Bold else FontWeight.Normal,textAlign=when(align){"راست"->TextAlign.End;"چپ"->TextAlign.Start;else->TextAlign.Center},lineHeight=(size*1.35f).sp)
            Text(body.ifBlank{"متن اصلی شما"},color=color,fontSize=17.sp,textAlign=when(align){"راست"->TextAlign.End;"چپ"->TextAlign.Start;else->TextAlign.Center},lineHeight=27.sp)
            if(subtitle.isNotBlank()) Text(subtitle,color=color.copy(alpha=.9f),fontSize=14.sp,textAlign=when(align){"راست"->TextAlign.End;"چپ"->TextAlign.Start;else->TextAlign.Center})
            Spacer(Modifier.height(5.dp))
            Text(listOf(author,date).filter{it.isNotBlank()}.joinToString("  •  "),color=color.copy(alpha=.9f),fontSize=12.sp,textAlign=when(align){"راست"->TextAlign.End;"چپ"->TextAlign.Start;else->TextAlign.Center})
        }
    }
}

@Composable private fun Field(label:String,value:String,onChange:(String)->Unit,single:Boolean=true) {
    OutlinedTextField(value=value,onValueChange=onChange,label={Text(label)},modifier=Modifier.fillMaxWidth(),singleLine=single,minLines=if(single)1 else 3,shape=RoundedCornerShape(14.dp))
}

private fun loadTemplates(a:MainActivity):List<Design> = runCatching {
    val arr=JSONArray(a.getSharedPreferences("designs",0).getString("items","[]"))
    (0 until arr.length()).map { i -> arr.getJSONObject(i).let { o -> Design(o.optString("title"),o.optString("body"),o.optString("subtitle"),o.optString("author"),o.optString("date"),o.optString("brand"),o.optInt("background"),o.optString("font"),o.optInt("size",27),o.optLong("textColor",Color.White.value.toLong())) } }
}.getOrDefault(emptyList())

private fun saveTemplates(a:MainActivity,items:List<Design>) {
    val arr=JSONArray()
    items.forEach { d -> arr.put(JSONObject().put("title",d.title).put("body",d.body).put("subtitle",d.subtitle).put("author",d.author).put("date",d.date).put("brand",d.brand).put("background",d.background).put("font",d.font).put("size",d.size).put("textColor",d.textColor)) }
    a.getSharedPreferences("designs",0).edit().putString("items",arr.toString()).apply()
}

private fun MainActivity.saveImage(title:String,body:String,subtitle:String,author:String,date:String,brand:String,bg:Backdrop,photo:Bitmap?,font:String,size:Int,color:Color) {
    val w=1080; val h=1080
    val bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888); val canvas=Canvas(bmp)
    if(photo!=null) {
        val scale=maxOf(w.toFloat()/photo.width,h.toFloat()/photo.height)
        val dw=photo.width*scale; val dh=photo.height*scale
        canvas.drawBitmap(photo,null,RectF((w-dw)/2,(h-dh)/2,(w+dw)/2,(h+dh)/2),Paint(Paint.ANTI_ALIAS_FLAG))
        canvas.drawColor(android.graphics.Color.argb(95,0,0,0))
    } else {
        val p=Paint(Paint.ANTI_ALIAS_FLAG); p.shader=LinearGradient(0f,0f,w.toFloat(),h.toFloat(),bg.a,bg.b,Shader.TileMode.CLAMP); canvas.drawRect(0f,0f,w.toFloat(),h.toFloat(),p)
    }
    val white=color.value.let { android.graphics.Color.argb(255,((it shr 16) and 255).toInt(),((it shr 8) and 255).toInt(),(it and 255).toInt()) }
    var y=if(story) 440 else 210
    fun paragraph(text:String,px:Float,bold:Boolean,extra:Int=22) {
        if(text.isBlank()) return
        val paint=TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize=px; color=white; typeface=if(bold) android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.BOLD) else android.graphics.Typeface.create("sans-serif",android.graphics.Typeface.NORMAL); textAlign=Paint.Align.CENTER }
        val layout=StaticLayout.Builder.obtain(text,0,text.length,paint,900).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(android.text.TextDirectionHeuristics.RTL).setLineSpacing(8f,1.12f).build()
        canvas.save(); canvas.translate(90f,y.toFloat()); layout.draw(canvas); canvas.restore(); y+=layout.height+extra
    }
    paragraph(brand, thirty(25),false,28); paragraph(title, size*2.0f,true,35); paragraph(body, forty(38),false,30); paragraph(subtitle, thirty(28),false,38); paragraph(listOf(author,date).filter{it.isNotBlank()}.joinToString("  •  "),24f,false,0)
    val values=ContentValues().apply { put(MediaStore.Images.Media.DISPLAY_NAME,"NeveshteNegar_${System.currentTimeMillis()}.png"); put(MediaStore.Images.Media.MIME_TYPE,"image/png"); if(Build.VERSION.SDK_INT>=29) put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/NeveshteNegar") }
    val uri=contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values) ?: return
    contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG,100,it) }
    bmp.recycle()
}
private fun thirty(v:Int)=v.toFloat()
private fun forty(v:Int)=v.toFloat()
