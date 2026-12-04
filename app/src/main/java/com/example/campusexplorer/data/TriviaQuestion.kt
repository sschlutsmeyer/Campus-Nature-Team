package com.example.campusexplorer.data

enum class TriviaCategory(val label: String) {
    ALL("All nature"), ANIMALS("Animals"), PLANTS("Plants"), FUNGI("Fungi")
}

data class TriviaQuestion(
    val id: String,
    val category: TriviaCategory,
    val prompt: String,
    val choices: List<String>,
    val answer: String,
    val explanation: String,
    val photo: LearnPhoto? = null,
    val sourceUrl: String? = null,
) {
    init {
        require(choices.size == 4 && choices.distinct().size == 4)
        require(answer in choices)
    }
}
