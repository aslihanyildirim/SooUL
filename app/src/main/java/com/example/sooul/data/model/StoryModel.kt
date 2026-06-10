package com.example.sooul.data.model

data class StoryModel(
    val id: Int,
    val title: String,       // Yuvarlağın altındaki yazı (Örn: "Günün Sözü")
    val message: String,     // Tıklanınca açılacak olan o motive edici derin söz
    val backgroundColor: String // Story tam ekran açıldığında arkada duracak profesyonel renk kodu
)