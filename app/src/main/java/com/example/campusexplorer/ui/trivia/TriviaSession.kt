package com.example.campusexplorer.ui.trivia

import android.os.SystemClock
import com.example.campusexplorer.data.NatureQuestionBank
import com.example.campusexplorer.data.TriviaCategory
import com.example.campusexplorer.data.TriviaQuestion
import com.example.campusexplorer.data.TriviaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class TriviaState(
    val category: TriviaCategory = TriviaCategory.ALL,
    val question: TriviaQuestion? = null,
    val selected: String? = null,
    val checked: Boolean = false,
    val correct: Int = 0,
    val answered: Int = 0,
    val skipped: Int = 0,
    val number: Int = 1,
    val loadingOnline: Boolean = false,
    val onlineUnavailable: Boolean = false,
)

// A device-local play session: survives Home, screen rotation, and navigation.
// Contains no Activity, Context, account data, or permanent background loop.
// Closing the app process starts a fresh score.
internal object TriviaSession {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutable = MutableStateFlow(TriviaState())
    val state = mutable.asStateFlow()
    private var fetch: Job? = null
    private val online = ArrayDeque<TriviaQuestion>()
    private val basics = ArrayDeque<TriviaQuestion>()
    private val recent = ArrayDeque<String>()
    private var generation = 0
    private var page = 1
    private var lastAttempt: Long? = null
    private var preferOnline = true

    fun start() {
        if (mutable.value.question == null) next()
        prefetch()
    }

    fun setCategory(category: TriviaCategory) {
        if (category == mutable.value.category) return
        generation++
        fetch?.cancel()
        fetch = null
        online.clear()
        basics.clear()
        page = 1
        lastAttempt = null
        mutable.value = mutable.value.copy(category = category, question = null,
            selected = null, checked = false, loadingOnline = false, onlineUnavailable = false)
        // Changing a filter does not count as an answer or a skip.
        next()
    }

    fun select(choice: String) {
        val current = mutable.value
        if (!current.checked && choice in current.question?.choices.orEmpty()) {
            mutable.value = current.copy(selected = choice)
        }
    }

    fun check() {
        val current = mutable.value
        val question = current.question ?: return
        val selection = current.selected ?: return
        if (current.checked) return
        mutable.value = current.copy(checked = true, answered = current.answered + 1,
            correct = current.correct + if (selection == question.answer) 1 else 0)
    }

    fun advance() {
        val current = mutable.value
        mutable.value = current.copy(number = current.number + 1,
            skipped = current.skipped + if (current.checked) 0 else 1)
        next()
    }

    private fun next() {
        val current = mutable.value
        if (basics.isEmpty()) {
            val pool = NatureQuestionBank.questions.filter {
                current.category == TriviaCategory.ALL || it.category == current.category
            }.shuffled()
            // Delay recently used questions within each shuffled cycle.
            basics.addAll(pool.filter { it.id !in recent } +
                    pool.filter { it.id in recent && it.id != current.question?.id } +
                    pool.filter { it.id == current.question?.id })
        }
        val question = if (online.isNotEmpty() && preferOnline) {
            preferOnline = false
            online.removeFirst()
        } else {
            preferOnline = true
            basics.removeFirst().let { it.copy(choices = it.choices.shuffled()) }
        }
        recent.addLast(question.id)
        while (recent.size > 24) recent.removeFirst()
        mutable.value = current.copy(question = question, selected = null, checked = false)
        prefetch()
    }

    fun retryOnline() { prefetch(force = true) }

    private fun prefetch(force: Boolean = false) {
        if (fetch?.isActive == true || online.size >= 4) return
        val now = SystemClock.elapsedRealtime()
        if (!force && lastAttempt?.let { now - it < 60_000 } == true && mutable.value.onlineUnavailable) return
        val category = mutable.value.category
        val requestGeneration = generation
        lastAttempt = now
        mutable.value = mutable.value.copy(loadingOnline = true)
        fetch = scope.launch {
            try {
                val batch = TriviaRepository.loadBatch(category, page)
                if (requestGeneration != generation) return@launch
                online.addAll(batch.questions.filter { it.id !in recent })
                page = if (batch.hasMore) page + 1 else 1
                mutable.value = mutable.value.copy(onlineUnavailable = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Core trivia stays playable even if iNaturalist is unavailable.
                if (requestGeneration == generation) mutable.value = mutable.value.copy(onlineUnavailable = true)
            } finally {
                if (requestGeneration == generation) mutable.value = mutable.value.copy(loadingOnline = false)
            }
        }
    }
}
