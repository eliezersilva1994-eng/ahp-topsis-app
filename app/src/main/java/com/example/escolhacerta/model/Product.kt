
package com.example.escolhacerta.model

import com.google.gson.annotations.SerializedName

data class Product(
    val id: String,
    val name: String,
    val manufacturer: String,
    val model: String,
    val profile: String,
    val description: String = "",
    val imageUrl: String,
    val categoryId: String,

    @SerializedName(
        value = "values",
        alternate = ["criteriaValues"]
    )
    val criteriaValues: Map<String, Double>,

    val specs: String = ""
) {
    val values: Map<String, Double>
        get() = criteriaValues
}
