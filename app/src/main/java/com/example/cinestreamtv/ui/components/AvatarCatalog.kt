package com.example.cinestreamtv.ui.components

import com.example.cinestreamtv.R

object AvatarCatalog {
    val drawables = listOf(
        R.drawable.avatar_1,
        R.drawable.avatar_2,
        R.drawable.avatar_3,
        R.drawable.avatar_4,
        R.drawable.avatar_5,
        R.drawable.avatar_6,
        R.drawable.avatar_7
    )

    val count get() = drawables.size

    fun forId(id: Int): Int = drawables[Math.floorMod(id, drawables.size)]
}