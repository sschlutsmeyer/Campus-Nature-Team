package com.example.campusexplorer.data

import kotlin.random.Random

internal data class TriviaBatch(val questions: List<TriviaQuestion>, val hasMore: Boolean)

internal object TriviaRepository {
    private val animalGroups = setOf("Aves", "Mammalia", "Insecta", "Reptilia", "Amphibia",
        "Actinopterygii", "Mollusca", "Arachnida", "Animalia")

    private fun categoryOf(species: LearnSpecies): TriviaCategory? = when {
        species.groupName == "Plantae" -> TriviaCategory.PLANTS
        species.groupName == "Fungi" -> TriviaCategory.FUNGI
        species.groupName in animalGroups -> TriviaCategory.ANIMALS
        else -> null
    }

    suspend fun loadBatch(category: TriviaCategory, page: Int): TriviaBatch {
        val group = when (category) {
            TriviaCategory.PLANTS -> LearnGroup.PLANTS
            TriviaCategory.FUNGI -> LearnGroup.FUNGI
            else -> LearnGroup.ALL
        }
        val result = INaturalistRepository.search("", LearnRegion.ALL, group, page)
        val species = result.species.filter { item ->
            val itemCategory = categoryOf(item)
            itemCategory != null && (category == TriviaCategory.ALL || itemCategory == category)
        }
        val questions = species.flatMap { target ->
            val others = species.filter { it.id != target.id }
            buildList {
                // Identification needs a usable photo and four different names.
                if (target.photo != null) {
                    val wrong = others.map { it.name }.distinct()
                        .filterNot { it.equals(target.name, ignoreCase = true) }.shuffled().take(3)
                    if (wrong.size == 3) add(TriviaQuestion(
                        "photo:${target.id}", requireNotNull(categoryOf(target)),
                        "Which species is shown in this photo?", (wrong + target.name).shuffled(),
                        target.name, "This is ${target.name} (${target.scientificName}), according to iNaturalist.",
                        target.photo, target.pageUrl,
                    ))
                }
                // Use the API's explicit names, rather than extracting or inventing facts.
                if (!target.name.equals(target.scientificName, ignoreCase = true)) {
                    val wrong = others.map { it.scientificName }.distinct()
                        .filterNot { it == target.scientificName }.shuffled().take(3)
                    if (wrong.size == 3) add(TriviaQuestion(
                        "name:${target.id}", requireNotNull(categoryOf(target)),
                        "What is the scientific name of ${target.name}?", (wrong + target.scientificName).shuffled(),
                        target.scientificName, "iNaturalist lists ${target.name} as ${target.scientificName}.",
                        target.photo, target.pageUrl,
                    ))
                }
            }
        }.shuffled(Random.Default)
        return TriviaBatch(questions, result.hasMore)
    }
}
