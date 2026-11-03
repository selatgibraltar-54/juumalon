package com.poortube.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.poortube.data.local.VideoCatalog
import com.poortube.ui.theme.DarkText
import com.poortube.ui.theme.PoorTubeGreen
import com.poortube.ui.theme.PoorTubeOrange
import com.poortube.ui.theme.PoorTubePurple
import com.poortube.ui.theme.PoorTubeRed
import com.poortube.ui.theme.PoorTubeYellow
import com.poortube.ui.theme.SubtitleText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InitialSetupScreen(
    initialParentEmail: String = "aleshazahirasiregar@gmail.com",
    onCompleteSetupForKid: (parentEmail: String, childName: String, avatarEmoji: String, childAge: Int, parentPin: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var parentEmail by remember { mutableStateOf(initialParentEmail) }
    var childName by remember { mutableStateOf("Alesha") }
    var childAge by remember { mutableIntStateOf(6) }
    var selectedAvatar by remember { mutableStateOf("🦁") }
    var parentPin by remember { mutableStateOf("1234") }
    var showDirectYoutubeNotice by remember { mutableStateOf(false) }

    fun launchRegularYoutube(ctx: Context) {
        val youtubeWebUri = Uri.parse("https://www.youtube.com")
        val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:")).apply {
            setPackage("com.google.android.youtube")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val webIntent = Intent(Intent.ACTION_VIEW, youtubeWebUri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        try {
            ctx.startActivity(appIntent)
        } catch (e: Exception) {
            ctx.startActivity(webIntent)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFC))
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .testTag("initial_setup_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Header Brand
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(PoorTubeRed, PoorTubeOrange)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Logo",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "poor",
                        fontWeight = FontWeight.Black,
                        fontSize = 26.sp,
                        color = DarkText
                    )
                    Text(
                        text = "tube",
                        fontWeight = FontWeight.Black,
                        fontSize = 26.sp,
                        color = PoorTubeRed
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PoorTubeYellow
                    ) {
                        Text(
                            text = "KIDS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkText,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Setup Awal Akun & Kontrol Orang Tua",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SubtitleText
            )
            Text(
                text = "Sistem keamanan tontonan anak dengan batas jam 9 malam",
                fontSize = 12.sp,
                color = SubtitleText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Setup Card Form
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    // Field 1: Email Ortu
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = PoorTubePurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Email Orang Tua:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DarkText
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = parentEmail,
                        onValueChange = { parentEmail = it },
                        placeholder = { Text("Contoh: orangtua@gmail.com", fontSize = 13.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PoorTubePurple,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_parent_email_input")
                    )
                    Text(
                        text = "Digunakan untuk menerima permintaan tambahan waktu dari anak.",
                        fontSize = 11.sp,
                        color = SubtitleText,
                        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                    )

                    // Field 2: Nama Anak
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PoorTubeOrange, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Nama Anak:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DarkText
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = childName,
                        onValueChange = { childName = it },
                        placeholder = { Text("Contoh: Alesha, Rayhan", fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PoorTubeOrange,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_child_name_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Field 3: Karakter Avatar Anak
                    Text(
                        text = "Pilih Avatar Karakter Anak:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DarkText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VideoCatalog.availableAvatars.forEach { (emoji, label) ->
                            val isSel = (selectedAvatar == emoji)
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (isSel) Color(0xFFFFEBEE) else Color(0xFFF1F5F9))
                                    .border(
                                        width = if (isSel) 2.dp else 0.dp,
                                        color = if (isSel) PoorTubeRed else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedAvatar = emoji },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 20.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Field 4: Umur Berapa
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Umur Berapa:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = DarkText
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (childAge > 10) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                        ) {
                            Text(
                                text = if (childAge > 10) "Remaja (>10 thn)" else "Anak-Anak (<=10 thn)",
                                color = if (childAge > 10) PoorTubeRed else PoorTubeGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Age Stepper
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { if (childAge > 2) childAge-- },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        ) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Kurang")
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$childAge Tahun",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (childAge > 10) PoorTubeRed else DarkText
                            )
                            Text(
                                text = if (childAge > 10) "Dialihkan ke YouTube Biasa" else "Cocok untuk poortube",
                                fontSize = 11.sp,
                                color = SubtitleText
                            )
                        }

                        IconButton(
                            onClick = { if (childAge < 18) childAge++ },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quick Age Selector Pills
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(4, 5, 6, 7, 8, 9, 10, 11, 12, 13).forEach { age ->
                            val isSel = (childAge == age)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) (if (age > 10) PoorTubeRed else PoorTubeGreen) else Color(0xFFF1F5F9),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { childAge = age }
                            ) {
                                Text(
                                    text = "$age thn",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else DarkText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // PIN Orang Tua (Default: 1234)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = DarkText, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PIN Orang Tua (4 Digit):",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DarkText
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = parentPin,
                        onValueChange = {
                            if (it.length <= 4 && it.all { ch -> ch.isDigit() }) {
                                parentPin = it
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // DYNAMIC DECISION BANNER ACCORDING TO USER'S EXACT RULE:
        // "Jika anak lebih dari umur 10 langsung direct app dari poortube ke youtube biasa"
        item {
            if (childAge > 10) {
                // AGE > 10 BANNER: DIRECT TO YOUTUBE BIASA
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, PoorTubeRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = PoorTubeRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Usia di Atas 10 Tahun ($childAge Tahun)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PoorTubeRed
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Karena anak sudah berusia lebih dari 10 tahun (remaja), aplikasi otomatis mengarahkan ke YouTube reguler!",
                            fontSize = 12.sp,
                            color = DarkText,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { launchRegularYoutube(context) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PoorTubeRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("direct_to_regular_youtube_btn")
                        ) {
                            Icon(imageVector = Icons.Default.OpenInNew, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Buka YouTube Biasa Sekarang 🚀",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                // AGE <= 10: ENTER POORTUBE KIDS APP
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, PoorTubeGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = PoorTubeGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Usia Anak: $childAge Tahun (Aman di poortube)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF2E7D32)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Semua video terkurasi edukatif, bebas iklan berbahaya, dan dilengkapi batas jam malam otomatis pukul 21:00.",
                            fontSize = 12.sp,
                            color = DarkText,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                if (childName.isNotBlank() && parentEmail.isNotBlank()) {
                                    onCompleteSetupForKid(
                                        parentEmail.trim(),
                                        childName.trim(),
                                        selectedAvatar,
                                        childAge,
                                        if (parentPin.length == 4) parentPin else "1234"
                                    )
                                }
                            },
                            enabled = childName.isNotBlank() && parentEmail.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PoorTubeGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("enter_poortube_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Mulai Masuk ke poortube! 🎈",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
