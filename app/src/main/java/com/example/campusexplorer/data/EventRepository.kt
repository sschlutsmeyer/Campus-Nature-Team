package com.example.campusexplorer.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date

data class NatureEvent(
    val id: String,
    val title: String,
    val description: String,
    val location: String,
    val startsAt: Date,
    val imageUrl: String,
    val capacity: Int,
    val rsvpCount: Int,
)

object EventRepository {

    private val db: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    /*
     * These events appear when the Firestore "events" collection
     * is empty or cannot be loaded.
     */
    val sampleEvents = listOf(
        NatureEvent(
            id = "campus-bird-walk",
            title = "Morning Bird Walk",
            description = "Bring binoculars if you have them and learn to identify birds living around campus.",
            location = "Bell Tower Courtyard",
            startsAt = Date(1796317200000),
            imageUrl = "https://images.unsplash.com/photo-1444464666168-49d633b86797?auto=format&fit=crop&w=1200&q=80",
            capacity = 30,
            rsvpCount = 12,
        ),
        NatureEvent(
            id = "native-plant-workshop",
            title = "Native Plant Workshop",
            description = "Learn which native plants support local pollinators and pot a seedling to take home.",
            location = "Broome Library Plaza",
            startsAt = Date(1796925600000),
            imageUrl = "https://images.unsplash.com/photo-1416879595882-3373a0480b5b?auto=format&fit=crop&w=1200&q=80",
            capacity = 40,
            rsvpCount = 23,
        ),
        NatureEvent(
            id = "creek-cleanup",
            title = "Campus Creek Cleanup",
            description = "Join students and staff for a hands-on cleanup. Gloves, bags, and refreshments are provided.",
            location = "University Glen Trailhead",
            startsAt = Date(1797699600000),
            imageUrl = "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?auto=format&fit=crop&w=1200&q=80",
            capacity = 60,
            rsvpCount = 31,
        ),
        NatureEvent(
            id = "sunset-nature-photography",
            title = "Sunset Nature Photography",
            description = "Practice outdoor photography and share your best observation with the Nature Quest community.",
            location = "Central Mall Lawn",
            startsAt = Date(1798246800000),
            imageUrl = "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1200&q=80",
            capacity = 25,
            rsvpCount = 8,
        ),
    )

    fun observeEvents(): Flow<List<NatureEvent>> = callbackFlow {
        val listener = db.collection("events")
            .orderBy("startsAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(sampleEvents)
                    return@addSnapshotListener
                }

                val events = snapshot
                    ?.documents
                    .orEmpty()
                    .mapNotNull { document ->
                        val startsAt = document
                            .getTimestamp("startsAt")
                            ?.toDate()
                            ?: return@mapNotNull null

                        NatureEvent(
                            id = document.id,
                            title = document.getString("title").orEmpty(),
                            description = document
                                .getString("description")
                                .orEmpty(),
                            location = document
                                .getString("location")
                                .orEmpty(),
                            startsAt = startsAt,
                            imageUrl = document
                                .getString("imageUrl")
                                .orEmpty(),
                            capacity = (
                                    document.getLong("capacity") ?: 0
                                    ).toInt(),
                            rsvpCount = (
                                    document.getLong("rsvpCount") ?: 0
                                    ).toInt(),
                        )
                    }

                trySend(
                    if (events.isEmpty()) sampleEvents else events
                )
            }

        awaitClose {
            listener.remove()
        }
    }

    fun observeMyRsvps(uid: String): Flow<Set<String>> =
        callbackFlow {
            val listener = db.collection("users")
                .document(uid)
                .collection("eventRsvps")
                .addSnapshotListener { snapshot, _ ->
                    val eventIds = snapshot
                        ?.documents
                        .orEmpty()
                        .map { document ->
                            document.id
                        }
                        .toSet()

                    trySend(eventIds)
                }

            awaitClose {
                listener.remove()
            }
        }

    suspend fun setRsvp(
        uid: String,
        event: NatureEvent,
        attending: Boolean,
    ) {
        val reference = db.collection("users")
            .document(uid)
            .collection("eventRsvps")
            .document(event.id)

        if (attending) {
            reference.set(
                mapOf(
                    "eventId" to event.id,
                    "eventTitle" to event.title,
                    "startsAt" to Timestamp(event.startsAt),
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
                SetOptions.merge(),
            ).await()
        } else {
            reference.delete().await()
        }
    }
}