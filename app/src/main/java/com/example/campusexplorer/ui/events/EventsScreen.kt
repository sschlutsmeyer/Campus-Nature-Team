package com.example.campusexplorer.ui.events

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.campusexplorer.data.EventRepository
import com.example.campusexplorer.data.NatureEvent
import com.example.campusexplorer.ui.LeafGreen
import com.example.campusexplorer.ui.LightGreen
import com.example.campusexplorer.ui.LocalNavigator
import com.example.campusexplorer.ui.LocalSession
import com.example.campusexplorer.ui.NatureMuted
import com.example.campusexplorer.ui.NatureText
import com.example.campusexplorer.ui.OnTurquoise
import com.example.campusexplorer.ui.PageBackground
import com.example.campusexplorer.ui.Turquoise
import com.example.campusexplorer.ui.learn.LearnImage
import com.example.campusexplorer.ui.withAccount
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun EventsScreen(
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val session = LocalSession.current
    val navigator = LocalNavigator.current

    val events by remember {
        EventRepository.observeEvents()
    }.collectAsStateWithLifecycle(
        initialValue = EventRepository.sampleEvents,
    )

    val rsvps by remember(
        session.uid,
        session.hasAccount,
    ) {
        val uid = session.uid

        if (session.hasAccount && uid != null) {
            EventRepository.observeMyRsvps(uid)
        } else {
            flowOf(emptySet())
        }
    }.collectAsState(
        initial = emptySet(),
    )

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier.padding(
                start = 20.dp,
                top = 20.dp,
                end = 20.dp,
                bottom = 10.dp,
            ),
        ) {
            Text(
                text = "Upcoming Events",
                color = NatureText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = "Explore nature, meet the community, and make an impact.",
                color = NatureMuted,
                fontSize = 15.sp,
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(
                items = events,
                key = { event ->
                    event.id
                },
            ) { event ->
                EventCard(
                    event = event,
                    attending = event.id in rsvps,
                    onGuestRsvp = {
                        navigator.withAccount(
                            session = session,
                            reason = "RSVP for events",
                        ) {
                            // Signed-in users are handled inside EventCard.
                        }
                    },
                    onMessage = onMessage,
                )
            }
        }
    }
}

@Composable
private fun EventCard(
    event: NatureEvent,
    attending: Boolean,
    onGuestRsvp: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val session = LocalSession.current
    val scope = rememberCoroutineScope()

    var saving by remember(event.id) {
        mutableStateOf(false)
    }

    val dateText = remember(event.startsAt) {
        SimpleDateFormat(
            "EEE, MMM d",
            Locale.getDefault(),
        ).format(event.startsAt)
    }

    val timeText = remember(event.startsAt) {
        SimpleDateFormat(
            "h:mm a",
            Locale.getDefault(),
        ).format(event.startsAt)
    }

    val spotsRemaining = remember(
        event.capacity,
        event.rsvpCount,
        attending,
    ) {
        val adjustedCount = event.rsvpCount +
                if (attending) 1 else 0

        (event.capacity - adjustedCount)
            .coerceAtLeast(0)
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = PageBackground,
        ),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
        ),
    ) {
        LearnImage(
            url = event.imageUrl.ifBlank {
                null
            },
            description = event.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                    ),
                ),
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = event.title,
                color = NatureText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = "📅 $dateText  •  🕐 $timeText",
                color = LeafGreen,
                fontWeight = FontWeight.SemiBold,
            )

            Text(
                text = "📍 ${event.location}",
                color = NatureMuted,
                fontSize = 14.sp,
            )

            Text(
                text = event.description,
                color = NatureText,
                fontSize = 14.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (event.capacity > 0) {
                        "$spotsRemaining spots left"
                    } else {
                        "Open attendance"
                    },
                    color = NatureMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f),
                )

                Button(
                    enabled = !saving,
                    onClick = {
                        if (!session.hasAccount) {
                            onGuestRsvp()
                            return@Button
                        }

                        val uid = session.uid
                            ?: return@Button

                        saving = true

                        scope.launch {
                            try {
                                EventRepository.setRsvp(
                                    uid = uid,
                                    event = event,
                                    attending = !attending,
                                )

                                if (attending) {
                                    onMessage("RSVP canceled")
                                } else {
                                    onMessage(
                                        "You're signed up for ${event.title}!",
                                    )
                                }
                            } catch (_: Exception) {
                                onMessage(
                                    "Couldn't update RSVP. Please try again.",
                                )
                            } finally {
                                saving = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (attending) {
                            LightGreen
                        } else {
                            Turquoise
                        },
                        contentColor = if (attending) {
                            NatureText
                        } else {
                            OnTurquoise
                        },
                    ),
                ) {
                    if (saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = OnTurquoise,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = if (attending) {
                                "Cancel RSVP"
                            } else {
                                "RSVP"
                            },
                        )
                    }
                }
            }
        }
    }
}