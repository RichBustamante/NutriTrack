package com.nutritrack.data.remote.api

import com.nutritrack.data.remote.dto.OpenFoodFactsProductResponse
import com.nutritrack.data.remote.dto.OpenFoodFactsSearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenFoodFactsService {
    @GET("api/v2/product/{barcode}.json")
    suspend fun getProductByBarcode(
        @Path("barcode") barcode: String,
        @Query("fields") fields: String = NUTRITION_FIELDS
    ): OpenFoodFactsProductResponse

    @GET("cgi/search.pl")
    suspend fun searchProducts(
        @Query("search_terms") query: String,
        @Query("search_simple") searchSimple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("fields") fields: String = NUTRITION_FIELDS,
    ): OpenFoodFactsSearchResponse

    companion object {
        const val NUTRITION_FIELDS =
            "code,product_name,brands,nutriments"
    }
}
