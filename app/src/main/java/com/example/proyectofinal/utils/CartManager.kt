package com.example.proyectofinal.utils

import com.example.proyectofinal.ui.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CartManager {
    private val _cartItems = MutableStateFlow<List<Pair<Product, Int>>>(emptyList())
    val cartItems: StateFlow<List<Pair<Product, Int>>> = _cartItems.asStateFlow()

    fun addToCart(product: Product, quantity: Int = 1) {
        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.first.id == product.id }
        
        if (existingIndex != -1) {
            val existingPair = currentList[existingIndex]
            currentList[existingIndex] = existingPair.first to (existingPair.second + quantity)
        } else {
            currentList.add(product to quantity)
        }
        _cartItems.value = currentList
    }

    fun removeFromCart(productId: String) {
        val currentList = _cartItems.value.toMutableList()
        currentList.removeAll { it.first.id == productId }
        _cartItems.value = currentList
    }

    fun updateQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(productId)
            return
        }
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.first.id == productId }
        if (index != -1) {
            currentList[index] = currentList[index].first to quantity
            _cartItems.value = currentList
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun getTotal(): Double {
        return _cartItems.value.sumOf { (product, quantity) ->
            val cleanPrice = product.price.replace("S/ ", "").replace(",", "").toDoubleOrNull() ?: 0.0
            cleanPrice * quantity
        }
    }
}
