package com.example.escolhacerta.model

enum class CriterionType {
    BENEFIT,
    COST
}

data class Criterion(
    val id: String,
    val name: String,
    val type: CriterionType,
    val unit: String
)