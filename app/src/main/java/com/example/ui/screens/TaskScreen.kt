package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Task
import com.example.service.RetroSoundPlayer

@Composable
fun TaskScreen(
    taskList: List<Task>,
    themeAccent: Color,
    isDark: Boolean,
    fontStyle: String = "Mono",
    customBgColorHex: String = "#050505",
    customPanelColorHex: String = "#111111",
    focusSecondsAccumulated: Int = 0,
    onAddTask: (String, String, Int) -> Unit,
    onToggleTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit
) {
    val backgroundColor = Color(android.graphics.Color.parseColor(customBgColorHex))
    val panelColor = Color(android.graphics.Color.parseColor(customPanelColorHex))
    val textColor = if (isDark) Color.White else Color.Black
    val containerBorderColor = themeAccent.copy(alpha = 0.6f)
    val chosenFontFamily = getFontFamilyForStyle(fontStyle)

    var inputTitle by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(1) } // 1: Low, 2: Mid, 3: Heavy Boss

    // Calculate time saved
    val savedMins = focusSecondsAccumulated / 60
    val savedSecs = focusSecondsAccumulated % 60
    val savedTimeStr = "${savedMins}M ${savedSecs}S"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 1. TIME SAVED TELEMETRY MONITOR (ON TOP) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(2.dp, themeAccent), RoundedCornerShape(0.dp))
                .background(Color.Black)
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = ">> SYS_SAVED_FOCUS_TIME // CHRONO",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = chosenFontFamily,
                color = themeAccent.copy(alpha = 0.8f),
                letterSpacing = 1.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = savedTimeStr,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = chosenFontFamily,
                color = themeAccent,
                letterSpacing = 1.sp
            )
            Text(
                text = "TOTAL FOCUS TIME STORED SECURELY IN STORAGE",
                fontSize = 7.sp,
                fontFamily = chosenFontFamily,
                color = textColor.copy(alpha = 0.5f)
            )
        }

        // --- 2. ADD QUEST BLOCK ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(BorderStroke(1.5.dp, containerBorderColor), RoundedCornerShape(0.dp))
                .background(panelColor)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = ">> REGISTER NEW QUEST",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = chosenFontFamily,
                color = themeAccent
            )

            // Minimalist Input Box
            OutlinedTextField(
                value = inputTitle,
                onValueChange = { inputTitle = it },
                placeholder = {
                    Text(
                        "Task description...",
                        fontFamily = chosenFontFamily,
                        color = textColor.copy(alpha = 0.35f),
                        fontSize = 11.sp
                    )
                },
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = chosenFontFamily,
                    color = textColor,
                    fontSize = 12.sp
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = themeAccent,
                    unfocusedBorderColor = containerBorderColor.copy(alpha = 0.3f),
                    focusedLabelColor = themeAccent,
                    unfocusedLabelColor = textColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            // Minimalist Priority and Insert selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Priority chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    listOf(
                        Pair(1, "LOW"),
                        Pair(2, "MID"),
                        Pair(3, "BOSS")
                    ).forEach { priorityChoice ->
                        val value = priorityChoice.first
                        val label = priorityChoice.second
                        val isSelected = selectedPriority == value
                        Box(
                            modifier = Modifier
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (isSelected) themeAccent else containerBorderColor.copy(alpha = 0.2f)
                                    ),
                                    RoundedCornerShape(0.dp)
                                )
                                .background(
                                    if (isSelected) themeAccent.copy(alpha = 0.15f) else Color.Transparent
                                )
                                .clickable {
                                    RetroSoundPlayer.playUiClick()
                                    selectedPriority = value
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = chosenFontFamily,
                                color = if (isSelected) themeAccent else textColor.copy(alpha = 0.5f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Brutalist Add Button
                Button(
                    onClick = {
                        if (inputTitle.isNotBlank()) {
                            RetroSoundPlayer.playUiClick()
                            onAddTask(inputTitle, "Quest", selectedPriority)
                            inputTitle = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themeAccent,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(0.dp),
                    border = BorderStroke(1.5.dp, Color.Black),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "+ REGISTER",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = chosenFontFamily
                    )
                }
            }
        }

        // --- 3. ACTIVE QUESTS LISTING (TODO ITEMS) ---
        Text(
            text = "-- CURRENT CAMPAIGN DIRECTIVE --",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = chosenFontFamily,
            color = textColor.copy(alpha = 0.4f),
            modifier = Modifier.padding(vertical = 2.dp)
        )

        if (taskList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(BorderStroke(1.5.dp, containerBorderColor.copy(alpha = 0.25f)), RoundedCornerShape(0.dp))
                    .background(panelColor)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "NO QUESTS PENDING\nRELAX OR SEED AN EVENT",
                    fontFamily = chosenFontFamily,
                    color = themeAccent.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(taskList, key = { it.id }) { task ->
                    val textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    val taskTextColor = if (isDark) Color.White else Color.Black
                    val itemAlpha = if (task.isCompleted) 0.4f else 1f

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(1.5.dp, containerBorderColor.copy(alpha = 0.3f)), RoundedCornerShape(0.dp))
                            .background(panelColor)
                            .clickable {
                                RetroSoundPlayer.playTaskComplete()
                                onToggleTask(task)
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Square pixel checkbox
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .border(BorderStroke(1.5.dp, themeAccent), RoundedCornerShape(0.dp))
                                    .background(if (task.isCompleted) themeAccent.copy(alpha = 0.2f) else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                if (task.isCompleted) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(themeAccent)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = task.title.uppercase(),
                                    fontSize = 11.sp,
                                    fontFamily = chosenFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = taskTextColor.copy(alpha = itemAlpha),
                                    textDecoration = textDecoration
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "DIFFICULTY LEVEL: " + (if (task.priority == 3) "BOSS" else if (task.priority == 2) "MID" else "LOW"),
                                    fontSize = 8.sp,
                                    fontFamily = chosenFontFamily,
                                    color = themeAccent.copy(alpha = itemAlpha * 0.6f)
                                )
                            }
                        }

                        // Trash Bin Button
                        IconButton(
                            onClick = {
                                RetroSoundPlayer.playUiClick()
                                onDeleteTask(task)
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Quest",
                                tint = Color.Red.copy(alpha = 0.6f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
