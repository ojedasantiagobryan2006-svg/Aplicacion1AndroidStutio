package com.example.primeraappcomposeretrofit.data

data class Product(
    val id: String,
    val name: String,
    val data: Map<String, Any>? = null
)
