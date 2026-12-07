package com.mns.shelf.data.remote

import retrofit2.http.GET

interface ProductApi {

    @GET("v1/products")
    suspend fun getProducts(): ProductsResponse
}
