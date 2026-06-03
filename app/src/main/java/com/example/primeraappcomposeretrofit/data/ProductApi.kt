package com.example.primeraappcomposeretrofit.data

import retrofit2.http.GET

interface ProductApi {
    @GET("objects")
    suspend fun getProducts(): List<Product>
}
