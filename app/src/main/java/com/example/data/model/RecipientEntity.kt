package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipients")
data class RecipientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val email: String = "",
    val customNotes: String = "",
    val listCategory: String = "General", // Customers, Friends, Family, Office, VIP, Custom
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "recipient_lists")
data class RecipientListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listName: String,
    val description: String = "",
    val colorHex: String = "#2196F3",
    val memberCount: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)
