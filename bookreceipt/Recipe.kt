package com.example.bookreceipt

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.UUID
import androidx.room.Entity
import androidx.room.PrimaryKey

@Parcelize
@Entity(
    tableName = "recipes"
)
data class Recipe(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val ingredients: String,
    val categoryId: String
) : Parcelable
