package com.example.campusexplorer.ui.events

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.campusexplorer.data.EventImageStyle
import com.example.campusexplorer.data.EventRepository
import com.example.campusexplorer.data.NatureEvent
import com.example.campusexplorer.ui.CampusRed
import com.example.campusexplorer.ui.LeafGreen
import com.example.campusexplorer.ui.LightGreen
import com.example.campusexplorer.ui.LocalNavigator
import com.example.campusexplorer.ui.LocalSession
import com.example.campusexplorer.ui.Turquoise
import com.example.campusexplorer.ui.withAccount
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
fun EventsScreen(
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val session = LocalSession.current
    val navigator = LocalNavigator.current
    val coroutineScope = rememberCoroutineScope()

    val uid = session.uid?.takeIf {
        session.hasAccount
    }

    val signedUpEventIds by remember(uid) {
        if (uid == null) {
            flowOf(emptySet())
        } else {
            EventRepository.observeRsvps(uid).catch {
                emit(emptySet())
            }
        }
    }.collectAsStateWithLifecycle(
        initialValue = emptySet()
    )

    var confirmingEvent by remember {
        mutableStateOf<NatureEvent?>(null)
    }

    var busyEventId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    fun cancelRsvp(event: NatureEvent) {
        val accountUid = uid ?: return

        coroutineScope.launch {
            busyEventId = event.id

            try {
                EventRepository.cancel(
                    eventId = event.id,
                    uid = accountUid
                )

                onMessage(
                    "Your RSVP for ${event.title} was canceled."
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                onMessage(
                    "Couldn't cancel the RSVP. Please try again."
                )
            } finally {
                busyEventId = null
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        EventsHeader()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = EventRepository.events,
                key = { event ->
                    event.id
                }
            ) { event ->
                EventCard(
                    event = event,
                    isRsvped =
                        event.id in signedUpEventIds,
                    isBusy =
                        busyEventId == event.id,
                    onRsvp = {
                        navigator.withAccount(
                            session = session,
                            reason = "RSVP for events"
                        ) {
                            confirmingEvent = event
                        }
                    },
                    onCancel = {
                        cancelRsvp(event)
                    }
                )
            }
        }
    }

    confirmingEvent?.let { event ->
        RsvpConfirmationDialog(
            event = event,
            isBusy = busyEventId == event.id,
            onDismiss = {
                if (busyEventId == null) {
                    confirmingEvent = null
                }
            },
            onConfirm = {
                val accountUid = uid
                    ?: return@RsvpConfirmationDialog

                coroutineScope.launch {
                    busyEventId = event.id

                    try {
                        EventRepository.rsvp(
                            eventId = event.id,
                            uid = accountUid
                        )

                        confirmingEvent = null

                        onMessage(
                            "You're signed up for ${event.title}!"
                        )
                    } catch (
                        exception: CancellationException
                    ) {
                        throw exception
                    } catch (_: Exception) {
                        onMessage(
                            "Couldn't save the RSVP. Please try again."
                        )
                    } finally {
                        busyEventId = null
                    }
                }
            }
        )
    }
}

@Composable
private fun EventsHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(LightGreen)
            .padding(
                horizontal = 20.dp,
                vertical = 18.dp
            )
    ) {
        Text(
            text = "Nature Network Events",
            color = Turquoise,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = "Explore together, help local habitats, and meet other nature lovers.",
            color = LeafGreen,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun RsvpConfirmationDialog(
    event: NatureEvent,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!isBusy) {
                onDismiss()
            }
        },
        title = {
            Text(
                text = "RSVP for ${event.title}?"
            )
        },
        text = {
            Text(
                text = buildString {
                    appendLine(event.date)
                    appendLine(event.time)
                    appendLine(event.location)
                    appendLine()
                    append(
                        "Your Nature Network account will be added to the attendee list."
                    )
                }
            )
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Turquoise
                )
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text(
                        text = "Confirm RSVP"
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isBusy,
                onClick = onDismiss
            ) {
                Text(
                    text = "Not now"
                )
            }
        }
    )
}

@Composable
private fun EventCard(
    event: NatureEvent,
    isRsvped: Boolean,
    isBusy: Boolean,
    onRsvp: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        EventBanner(
            style = event.imageStyle
        )

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = event.title,
                    modifier = Modifier.weight(1f),
                    color = Turquoise,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )

                if (isRsvped) {
                    RsvpBadge()
                }
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            EventDetail(
                icon = "📅",
                value = event.date
            )

            EventDetail(
                icon = "🕐",
                value = event.time
            )

            EventDetail(
                icon = "📍",
                value = event.location
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            Text(
                text = event.description,
                color = Color(0xFF34453A),
                lineHeight = 21.sp
            )

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            if (isRsvped) {
                OutlinedButton(
                    onClick = onCancel,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            contentColor = CampusRed
                        )
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = CampusRed
                        )
                    } else {
                        Text(
                            text = "Cancel RSVP"
                        )
                    }
                }
            } else {
                Button(
                    onClick = onRsvp,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Turquoise
                    )
                ) {
                    Text(
                        text = "RSVP / Sign Up",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RsvpBadge() {
    Box(
        modifier = Modifier
            .background(
                color = LeafGreen,
                shape = CircleShape
            )
            .padding(
                horizontal = 10.dp,
                vertical = 5.dp
            )
    ) {
        Text(
            text = "RSVP'd",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun EventDetail(
    icon: String,
    value: String
) {
    Row(
        modifier = Modifier.padding(
            vertical = 2.dp
        ),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = icon,
            modifier = Modifier.padding(
                end = 8.dp
            )
        )

        Text(
            text = value,
            color = LeafGreen,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun EventBanner(
    style: EventImageStyle
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        drawRect(
            color = Color(0xFFAEDDD7)
        )

        drawCircle(
            color = Color(0xFFFFD875),
            radius = size.minDimension * 0.13f,
            center = Offset(
                x = size.width * 0.82f,
                y = size.height * 0.20f
            )
        )

        val hills = Path().apply {
            moveTo(
                x = 0f,
                y = size.height * 0.72f
            )

            quadraticTo(
                x1 = size.width * 0.25f,
                y1 = size.height * 0.32f,
                x2 = size.width * 0.52f,
                y2 = size.height * 0.72f
            )

            quadraticTo(
                x1 = size.width * 0.78f,
                y1 = size.height * 0.40f,
                x2 = size.width,
                y2 = size.height * 0.70f
            )

            lineTo(
                x = size.width,
                y = size.height
            )

            lineTo(
                x = 0f,
                y = size.height
            )

            close()
        }

        drawPath(
            path = hills,
            color = Color(0xFF6FA66F)
        )

        drawRect(
            color = Color(0xFF477B4B),
            topLeft = Offset(
                x = 0f,
                y = size.height * 0.82f
            )
        )

        when (style) {
            EventImageStyle.BIRDS -> {
                drawBirds()
            }

            EventImageStyle.HIKE -> {
                drawTrail()
            }

            EventImageStyle.PLANTING -> {
                drawPlant()
            }

            EventImageStyle.TIDE_POOL -> {
                drawWater()
            }

            EventImageStyle.CLEANUP -> {
                drawCleanup()
            }
        }
    }
}

private fun DrawScope.drawBirds() {
    repeat(3) { index ->
        val x = size.width * (
                0.25f + index * 0.14f
                )

        val y = size.height * (
                0.25f + (index % 2) * 0.09f
                )

        drawLine(
            color = Color(0xFF244D52),
            start = Offset(
                x = x - 10f,
                y = y
            ),
            end = Offset(
                x = x,
                y = y + 6f
            ),
            strokeWidth = 4f
        )

        drawLine(
            color = Color(0xFF244D52),
            start = Offset(
                x = x,
                y = y + 6f
            ),
            end = Offset(
                x = x + 10f,
                y = y
            ),
            strokeWidth = 4f
        )
    }
}

private fun DrawScope.drawTrail() {
    val trail = Path().apply {
        moveTo(
            x = size.width * 0.47f,
            y = size.height
        )

        quadraticTo(
            x1 = size.width * 0.72f,
            y1 = size.height * 0.72f,
            x2 = size.width * 0.52f,
            y2 = size.height * 0.50f
        )

        lineTo(
            x = size.width * 0.58f,
            y = size.height * 0.49f
        )

        quadraticTo(
            x1 = size.width * 0.82f,
            y1 = size.height * 0.72f,
            x2 = size.width * 0.63f,
            y2 = size.height
        )

        close()
    }

    drawPath(
        path = trail,
        color = Color(0xFFD6B17A)
    )
}

private fun DrawScope.drawPlant() {
    val center = Offset(
        x = size.width * 0.50f,
        y = size.height * 0.72f
    )

    drawLine(
        color = Color(0xFF225C35),
        start = center,
        end = Offset(
            x = center.x,
            y = center.y - 55f
        ),
        strokeWidth = 7f
    )

    drawOval(
        color = Color(0xFF4F9654),
        topLeft = Offset(
            x = center.x - 38f,
            y = center.y - 55f
        ),
        size = Size(
            width = 40f,
            height = 22f
        )
    )

    drawOval(
        color = Color(0xFF62AB5C),
        topLeft = Offset(
            x = center.x,
            y = center.y - 78f
        ),
        size = Size(
            width = 42f,
            height = 24f
        )
    )
}

private fun DrawScope.drawWater() {
    drawRect(
        color = Color(0xFF4FAFBD),
        topLeft = Offset(
            x = 0f,
            y = size.height * 0.68f
        )
    )

    repeat(4) { index ->
        val y = size.height * (
                0.72f + index * 0.07f
                )

        drawLine(
            color = Color.White.copy(
                alpha = 0.65f
            ),
            start = Offset(
                x = size.width * 0.10f,
                y = y
            ),
            end = Offset(
                x = size.width * (
                        0.45f + index * 0.08f
                        ),
                y = y
            ),
            strokeWidth = 4f
        )
    }
}

private fun DrawScope.drawCleanup() {
    val x = size.width * 0.52f
    val y = size.height * 0.68f

    drawRect(
        color = Color(0xFF365C78),
        topLeft = Offset(
            x = x - 25f,
            y = y
        ),
        size = Size(
            width = 50f,
            height = 55f
        )
    )

    drawLine(
        color = Color.White,
        start = Offset(
            x = x - 12f,
            y = y + 16f
        ),
        end = Offset(
            x = x + 12f,
            y = y + 16f
        ),
        strokeWidth = 4f
    )

    drawLine(
        color = Color.White,
        start = Offset(
            x = x,
            y = y + 7f
        ),
        end = Offset(
            x = x,
            y = y + 27f
        ),
        strokeWidth = 4f
    )
}