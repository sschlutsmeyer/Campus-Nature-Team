package com.example.campusexplorer.data

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class NatureEvent(
    val id: String,
    val title: String,
    val date: String,
    val time: String,
    val location: String,
    val description: String,
    val imageStyle: EventImageStyle
)

enum class EventImageStyle {
    BIRDS,
    HIKE,
    PLANTING,
    TIDE_POOL,
    CLEANUP
}

object EventRepository {
    private val rsvps
        get() = FirebaseFirestore.getInstance()
            .collection("eventRsvps")

    val events = listOf(
        NatureEvent(
            id = "spring-bird-walk-2027",
            title = "Spring Bird Walk",
            date = "Saturday, March 6, 2027",
            time = "8:00 AM – 10:00 AM",
            location = "Meet at the Bell Tower",
            description = """
                Explore the birds that call the CSUCI campus home with a local
                naturalist. Bring binoculars if you have them; a limited number
                will be available to borrow.
            """.trimIndent(),
            imageStyle = EventImageStyle.BIRDS
        ),
        NatureEvent(
            id = "satwiwa-hike-2027",
            title = "Satwiwa Nature Hike",
            date = "Sunday, March 21, 2027",
            time = "9:00 AM – 12:30 PM",
            location = "Satwiwa Native American Indian Culture Center",
            description = """
                Join Nature Network for a guided, beginner-friendly hike through
                native grassland and coastal sage scrub. Water and closed-toe
                shoes are required.
            """.trimIndent(),
            imageStyle = EventImageStyle.HIKE
        ),
        NatureEvent(
            id = "native-planting-2027",
            title = "Campus Native Planting Day",
            date = "Friday, April 9, 2027",
            time = "1:00 PM – 4:00 PM",
            location = "CSUCI Central Mall",
            description = """
                Help restore campus habitat by planting drought-tolerant native
                species. Tools, gloves, and a short planting demonstration will
                be provided.
            """.trimIndent(),
            imageStyle = EventImageStyle.PLANTING
        ),
        NatureEvent(
            id = "earth-day-cleanup-2027",
            title = "Earth Day Creek Cleanup",
            date = "Thursday, April 22, 2027",
            time = "3:00 PM – 5:30 PM",
            location = "Meet outside the Broome Library",
            description = """
                Celebrate Earth Day by removing litter near Long Grade Creek and
                recording wildlife sightings along the way. Cleanup supplies
                will be provided.
            """.trimIndent(),
            imageStyle = EventImageStyle.CLEANUP
        ),
        NatureEvent(
            id = "tide-pool-bioblitz-2027",
            title = "Tide Pool BioBlitz",
            date = "Saturday, April 24, 2027",
            time = "7:30 AM – 10:30 AM",
            location = "Leo Carrillo State Beach",
            description = """
                Photograph and identify tide-pool species with other Nature
                Network explorers. Observations can be added to the app after
                the event.
            """.trimIndent(),
            imageStyle = EventImageStyle.TIDE_POOL
        )
    )

    fun observeRsvps(uid: String): Flow<Set<String>> = callbackFlow {
        val listener = rsvps
            .whereEqualTo("uid", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val eventIds = snapshot
                    ?.documents
                    ?.mapNotNull { document ->
                        document.getString("eventId")
                    }
                    ?.toSet()
                    .orEmpty()

                trySend(eventIds)
            }

        awaitClose {
            listener.remove()
        }
    }

    suspend fun rsvp(eventId: String, uid: String) {
        val rsvpData = mapOf(
            "eventId" to eventId,
            "uid" to uid,
            "createdAt" to FieldValue.serverTimestamp()
        )

        rsvps.document("${eventId}_$uid")
            .set(rsvpData)
            .await()
    }

    suspend fun cancel(eventId: String, uid: String) {
        rsvps.document("${eventId}_$uid")
            .delete()
            .await()
    }
}