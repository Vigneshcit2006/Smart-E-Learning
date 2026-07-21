package com.l2m.elearning.data.model

data class Category(
    val id: String = "",
    val name: String = "",
    val iconName: String = "", // maps to a drawable resource name
    val courseCount: Int = 0
)
