
package com.example.escolhacerta.navigation

object Routes {

    const val SPLASH = "splash"
    const val CATEGORIES = "categories"

    const val PRODUCTS = "products/{categoryId}"
    const val PRODUCT_DETAILS = "product/{productId}"

    const val AHP = "ahp"
    const val VALUES = "values"
    const val SUMMARY = "summary"
    const val RANKING = "ranking"

    const val CHARTS = "charts"
    const val SENSITIVITY = "sensitivity"

    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val HELP = "help"

    fun products(categoryId: String): String {
        return "products/$categoryId"
    }

    fun productDetails(productId: String): String {
        return "product/$productId"
    }
}


