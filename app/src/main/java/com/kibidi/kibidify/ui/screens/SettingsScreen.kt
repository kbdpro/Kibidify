package com.kibidi.kibidify.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kibidi.kibidify.data.model.ColorPreset
import com.kibidi.kibidify.data.model.LayoutMode
import com.kibidi.kibidify.data.model.ThemeConfig

@Composable
fun SettingsScreen(
    themeConfig: ThemeConfig,
    onUpdateTheme: (ThemeConfig) -> Unit,
    onClearCache: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "Kibidify Özelleştirme",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // 1. Theme Color Presets
        item {
            SectionHeader("RENK TEMASI")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ColorPreset.values().forEach { preset ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateTheme(themeConfig.copy(colorPreset = preset)) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.primary))
                                )
                                Text(
                                    text = "  ${preset.displayName}",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = if (themeConfig.colorPreset == preset) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            if (themeConfig.colorPreset == preset) {
                                Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 2. Player Layout Modes
        item {
            SectionHeader("ÇALICI DÜZENİ (LAYOUT)")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val layouts = listOf(
                        Pair(LayoutMode.MODERN, "Modern Kart Görünümü (Spotify Tarzı)"),
                        Pair(LayoutMode.ZEN_MINIMAL, "Zen / Ultra Sade (Sıfır Dikkat Dağınıklığı)"),
                        Pair(LayoutMode.VINYL, "Retro Dönen Plak Görünümü"),
                        Pair(LayoutMode.LYRICS, "Kayan Şarkı Sözleri Odaklı")
                    )

                    layouts.forEach { (mode, desc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateTheme(themeConfig.copy(layoutMode = mode)) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = desc,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = if (themeConfig.layoutMode == mode) FontWeight.Bold else FontWeight.Normal
                            )
                            if (themeConfig.layoutMode == mode) {
                                Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. Autoplay & Smart Recommendations
        item {
            SectionHeader("AKILLI RADYO (AUTOPLAY)")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kişisel Öneri Motoru", color = Color.White, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Dinleme zevkine göre şarkı bitince otomatik yeni şarkılar çalar.",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = themeConfig.enableAutoplay,
                        onCheckedChange = { onUpdateTheme(themeConfig.copy(enableAutoplay = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // 4. Visualizer & UI Details
        item {
            SectionHeader("GÖRSEL DETAYLAR")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Animasyonlu Ses Dalgaları (Visualizer)", color = Color.White, fontSize = 14.sp)
                        Switch(
                            checked = themeConfig.showVisualizer,
                            onCheckedChange = { onUpdateTheme(themeConfig.copy(showVisualizer = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Kapak Köşe Yuvarlaklığı: ${themeConfig.albumArtCornerRadius}dp",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Slider(
                        value = themeConfig.albumArtCornerRadius.toFloat(),
                        onValueChange = { onUpdateTheme(themeConfig.copy(albumArtCornerRadius = it.toInt())) },
                        valueRange = 0f..32f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // 5. Depolama & Ultra-Hafiflik Ayarları
        item {
            SectionHeader("AŞIRI HAFİF DEPOLAMA YÖNETİMİ")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Kibidify telefonunuzda gigabaytlarca gereksiz veri saklamaz.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onClearCache,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2C)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Önbelleği Sıfırla (Depolamayı Boşalt)", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}
