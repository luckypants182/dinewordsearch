package com.luckypantsstudios.dinewordsearch.data.vocabulary

data class WordEntry(
    val id: String,
    val writtenForm: String,
) {
    init {
        require(id.isNotBlank()) { "Word entry ID must not be blank" }
        require(writtenForm.isNotBlank()) { "Word entry written form must not be blank" }
    }
}
