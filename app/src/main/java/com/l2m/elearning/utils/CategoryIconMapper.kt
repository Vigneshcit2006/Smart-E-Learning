package com.l2m.elearning.utils

import com.l2m.elearning.R

/** Maps a Category's stored iconName (Firestore) to a bundled drawable resource. */
object CategoryIconMapper {
    private val map = mapOf(
        "programming" to R.drawable.ic_cat_programming,
        "ai" to R.drawable.ic_cat_ai,
        "ml" to R.drawable.ic_cat_ml,
        "data_science" to R.drawable.ic_cat_data_science,
        "cyber_security" to R.drawable.ic_cat_cyber_security,
        "cloud" to R.drawable.ic_cat_cloud,
        "web_dev" to R.drawable.ic_cat_web_dev,
        "android" to R.drawable.ic_cat_android,
        "iot" to R.drawable.ic_cat_iot,
        "devops" to R.drawable.ic_cat_devops,
        "ui_ux" to R.drawable.ic_cat_ui_ux,
        "business" to R.drawable.ic_cat_business
    )

    fun iconFor(iconName: String): Int = map[iconName] ?: R.drawable.ic_category
}
