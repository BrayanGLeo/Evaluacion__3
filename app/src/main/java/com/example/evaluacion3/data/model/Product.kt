package com.example.evaluacion3.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val dbId: Int = 0,

    @SerializedName("id", alternate = ["idProducto", "_id", "productId"])
    val id: String? = null,

    @SerializedName("nombre")
    val nombre: String? = null,

    @SerializedName("precio")
    val precio: Int? = null,

    @SerializedName("imagen")
    val imagen: String? = null,

    @SerializedName("descripcion")
    val descripcion: String? = null
)