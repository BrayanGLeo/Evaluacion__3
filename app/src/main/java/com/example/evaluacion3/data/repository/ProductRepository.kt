package com.example.evaluacion3.data.repository

import com.example.evaluacion3.data.local.ProductDao
import com.example.evaluacion3.data.model.Product
import com.example.evaluacion3.data.remote.ApiService

class ProductRepository(
    private val apiService: ApiService,
    private val productDao: ProductDao
) {
    suspend fun getProductsFromApi(): Result<List<Product>> {
        return try {
            val response = apiService.getProducts()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProductsFromDb(): List<Product> {
        return productDao.getAllProducts()
    }

    suspend fun saveProductsToLocal(products: List<Product>) {
        productDao.clearProducts()
        productDao.insertAll(products)
    }

    suspend fun deleteAllProductsFromDb() {
        productDao.clearProducts()
    }

    suspend fun deleteProductFromDb(product: Product) {
        productDao.deleteProduct(product)
    }

    suspend fun saveSingleProductToLocal(product: Product) {
        productDao.insert(product)
    }
}