package com.example.campusexplorer.ui.trivia

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.campusexplorer.data.TriviaCategory
import com.example.campusexplorer.ui.*
import com.example.campusexplorer.ui.learn.LearnImage
import com.example.campusexplorer.ui.learn.PhotoCredit

@Composable
fun TriviaScreen(modifier: Modifier = Modifier) {
    val state by TriviaSession.state.collectAsStateWithLifecycle()
    var categoriesOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val uri = LocalUriHandler.current

    LaunchedEffect(Unit) { TriviaSession.start() }
    LaunchedEffect(state.question?.id, state.number) { listState.scrollToItem(0) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Trivia", color = NatureText, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        }
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box {
                    OutlinedButton(onClick = { categoriesOpen = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Turquoise)) {
                        Text("${state.category.label} ▾")
                    }
                    DropdownMenu(expanded = categoriesOpen, onDismissRequest = { categoriesOpen = false },
                        containerColor = PageBackground) {
                        TriviaCategory.entries.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.label, color = NatureText) },
                                onClick = {
                                    categoriesOpen = false
                                    TriviaSession.setCategory(category)
                                },
                            )
                        }
                    }
                }
                Text("${state.correct} correct · ${state.answered} answered",
                    color = NatureMuted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 14.dp))
            }
        }
        val question = state.question
        if (question != null) {
            val photo = question.photo
            if (photo != null) {
                item {
                    Column {
                        LearnImage(photo.imageUrl, "Species photo for this question",
                            Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(18.dp)))
                        PhotoCredit(photo)
                    }
                }
            }
            item {
                Text("${question.category.label} · Question ${state.number}",
                    color = Turquoise, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            item {
                Text(question.prompt, color = NatureText, fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold, lineHeight = 28.sp)
            }
            items(question.choices.size, key = { "choice:$it" }) { index ->
                val choice = question.choices[index]
                val selected = choice == state.selected
                val correct = state.checked && choice == question.answer
                val wrong = state.checked && selected && !correct
                val borderColor = when {
                    correct -> LeafGreen
                    wrong -> CampusRed
                    selected -> Turquoise
                    else -> OutlineGray
                }
                Surface(
                    onClick = { TriviaSession.select(choice) },
                    enabled = !state.checked,
                    modifier = Modifier.fillMaxWidth().semantics {
                        role = Role.RadioButton
                        stateDescription = when {
                            correct -> "Correct answer"
                            wrong -> "Your answer, incorrect"
                            selected -> "Selected"
                            else -> "Not selected"
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (correct || selected) LightGreen else PageBackground,
                    contentColor = NatureText,
                    border = BorderStroke(if (correct || selected) 2.dp else 1.dp, borderColor),
                ) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(if (correct) "✓" else if (wrong) "×" else "${'A' + index}",
                            color = borderColor, fontWeight = FontWeight.Bold)
                        Text(choice, modifier = Modifier.weight(1f), fontSize = 16.sp)
                    }
                }
            }
            if (state.checked) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = LightGreen) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (state.selected == question.answer) "Correct!" else "Not quite",
                                color = NatureText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            if (state.selected != question.answer) {
                                Text("Answer: ${question.answer}", color = NatureText,
                                    fontWeight = FontWeight.SemiBold)
                            }
                            Text(question.explanation, color = NatureText, lineHeight = 23.sp)
                            question.sourceUrl?.let { source ->
                                TextButton(onClick = { runCatching { uri.openUri(source) } },
                                    contentPadding = PaddingValues(0.dp)) {
                                    Text("Source: iNaturalist", color = Turquoise, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = { if (state.checked) TriviaSession.advance() else TriviaSession.check() },
                    enabled = state.checked || state.selected != null,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Turquoise, contentColor = OnTurquoise),
                ) { Text(if (state.checked) "Next question" else "Check answer", fontSize = 16.sp) }
                if (!state.checked) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        TextButton(onClick = { TriviaSession.advance() }) { Text("Skip question", color = Turquoise) }
                    }
                }
            }
        }
        if (state.onlineUnavailable) {
            item {
                Text("Playing built-in questions. Online species questions are temporarily unavailable.",
                    color = NatureMuted, fontSize = 12.sp)
                TextButton(onClick = { TriviaSession.retryOnline() }, enabled = !state.loadingOnline) {
                    Text(if (state.loadingOnline) "Trying again…" else "Retry online questions", color = Turquoise)
                }
            }
        }
        item {
            Text("This session · ${state.skipped} skipped", color = NatureMuted, fontSize = 11.sp)
        }
    }
}
