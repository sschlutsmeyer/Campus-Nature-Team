package com.example.campusexplorer.ui.learn

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import com.example.campusexplorer.data.INaturalistRepository
import com.example.campusexplorer.data.LearnGroup
import com.example.campusexplorer.data.LearnPlace
import com.example.campusexplorer.data.LearnSort
import com.example.campusexplorer.ui.OutlineGray
import com.example.campusexplorer.ui.PageBackground
import com.example.campusexplorer.ui.SubtleText
import com.example.campusexplorer.ui.Turquoise
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

// Always-visible controls. Selecting a value applies it immediately.
@Composable
internal fun LearnFilters(
    sort: LearnSort,
    placeId: Long?,
    placeName: String,
    group: LearnGroup,
    onSortChange: (LearnSort) -> Unit,
    onGroupChange: (LearnGroup) -> Unit,
    onPlaceChange: (Long?, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    var groupMenuOpen by remember { mutableStateOf(false) }
    var locationQuery by remember { mutableStateOf("") }
    var locationFocused by remember { mutableStateOf(false) }
    var locationMenuDismissed by remember { mutableStateOf(false) }
    var locationWidth by remember { mutableIntStateOf(0) }
    var locations by remember { mutableStateOf<List<LearnPlace>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }

    // Typing searches places only; the active location changes after selecting a result.
    LaunchedEffect(locationQuery, locationFocused, retry) {
        locations = emptyList()
        searchError = null
        searching = false
        if (!locationFocused || locationQuery.trim().length < 2) return@LaunchedEffect
        searching = true
        try {
            delay(500)
            val result = INaturalistRepository.searchPlaces(locationQuery, refresh = retry > 0)
            if (currentCoroutineContext().isActive) locations = result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            searchError = "Couldn't search locations. Check your connection."
        } finally {
            if (currentCoroutineContext().isActive) searching = false
        }
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.weight(1f, fill = false).widthIn(max = 190.dp)) {
                OutlinedButton(
                    onClick = { focus.clearFocus(); groupMenuOpen = true },
                    modifier = Modifier.heightIn(min = 40.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(group.label, color = LearnText, fontSize = 13.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                    Text(" ▾", color = Turquoise)
                }
                DropdownMenu(expanded = groupMenuOpen,
                    onDismissRequest = { groupMenuOpen = false }) {
                    LearnGroup.entries.forEach { choice ->
                        DropdownMenuItem(
                            text = {
                                Text(choice.label, color = LearnText,
                                    fontWeight = if (group == choice) FontWeight.SemiBold else FontWeight.Normal)
                            },
                            onClick = { onGroupChange(choice); groupMenuOpen = false },
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(if (sort == LearnSort.ZA) "Z–A" else "A–Z",
                    color = LearnText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Switch(
                    checked = sort == LearnSort.ZA,
                    onCheckedChange = { reverse ->
                        focus.clearFocus()
                        onSortChange(if (reverse) LearnSort.ZA else LearnSort.AZ)
                    },
                    modifier = Modifier.width(44.dp).scale(0.75f).semantics {
                        contentDescription = "Reverse alphabetical order"
                        stateDescription = if (sort == LearnSort.ZA) "Z to A" else "A to Z"
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = PageBackground,
                        checkedTrackColor = Turquoise),
                )
            }
        }

        Box(Modifier.fillMaxWidth().onSizeChanged { locationWidth = it.width }) {
            OutlinedTextField(
                value = if (locationFocused) locationQuery else placeName,
                onValueChange = {
                    locationQuery = it.take(120)
                    locations = emptyList()
                    searchError = null
                    searching = locationQuery.trim().length >= 2
                    locationMenuDismissed = false
                },
                label = { Text("Location") },
                placeholder = {
                    Text(if (locationFocused) "City, county, state, or park" else "Worldwide — search location")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().onFocusChanged { state ->
                    if (state.isFocused && !locationFocused) {
                        // Start a fresh query while retaining the active filter until selection.
                        locationQuery = ""
                        locationMenuDismissed = false
                    }
                    locationFocused = state.isFocused
                },
                trailingIcon = {
                    if (placeId != null || locationQuery.isNotEmpty()) {
                        TextButton(onClick = {
                            locationQuery = ""
                            locations = emptyList()
                            locationMenuDismissed = true
                            onPlaceChange(null, "")
                            focus.clearFocus()
                        }) { Text("Clear", color = Turquoise) }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    keyboard?.hide()
                    locationMenuDismissed = false
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = LearnText, unfocusedTextColor = LearnText,
                    focusedBorderColor = Turquoise, unfocusedBorderColor = OutlineGray,
                    focusedLabelColor = Turquoise, unfocusedLabelColor = SubtleText,
                    focusedPlaceholderColor = SubtleText, unfocusedPlaceholderColor = SubtleText,
                    cursorColor = Turquoise,
                    focusedContainerColor = PageBackground, unfocusedContainerColor = PageBackground,
                ),
            )
            DropdownMenu(
                expanded = locationFocused && locationQuery.trim().length >= 2 && !locationMenuDismissed,
                onDismissRequest = { locationMenuDismissed = true },
                modifier = Modifier.width(with(density) { locationWidth.toDp() }).heightIn(max = 220.dp),
                // Keep typing in the location field while the suggestions are visible.
                properties = PopupProperties(focusable = false),
            ) {
                when {
                    searching -> DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp),
                                    color = Turquoise, strokeWidth = 2.dp)
                                Text("Searching locations…", color = SubtleText)
                            }
                        },
                        enabled = false, onClick = {},
                    )
                    searchError != null -> {
                        DropdownMenuItem(text = { Text(searchError.orEmpty(), color = SubtleText) },
                            enabled = false, onClick = {})
                        DropdownMenuItem(text = { Text("Try again", color = Turquoise) },
                            onClick = { retry++ })
                    }
                    locations.isEmpty() -> DropdownMenuItem(
                        text = { Text("No matching locations. Try another name.", color = SubtleText) },
                        enabled = false, onClick = {},
                    )
                    else -> locations.forEach { place ->
                        DropdownMenuItem(
                            text = { Text(place.displayName, color = LearnText, fontSize = 14.sp) },
                            onClick = {
                                locationMenuDismissed = true
                                onPlaceChange(place.id, place.displayName)
                                focus.clearFocus()
                            },
                        )
                    }
                }
            }
        }
    }
}
