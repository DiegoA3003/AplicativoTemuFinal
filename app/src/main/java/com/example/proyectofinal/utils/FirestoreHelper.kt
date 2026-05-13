package com.example.proyectofinal.utils

import android.util.Log
import com.example.proyectofinal.ui.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

data class Order(
    val id: String = "",
    val userEmail: String = "",
    val items: List<OrderItem> = emptyList(),
    val total: Double = 0.0,
    val status: String = "Pendiente", // Pendiente, Enviado, Entregado
    val timestamp: Long = System.currentTimeMillis()
)

data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 0,
    val price: String = ""
)

object FirestoreHelper {
    private val db = FirebaseFirestore.getInstance()
    private val productsCollection = db.collection("products")

    suspend fun getProducts(): List<Product> {
        return try {
            val snapshot = productsCollection.get().await()
            snapshot.documents.mapNotNull { doc ->
                Product(
                    id = doc.id,
                    name = doc.getString("name") ?: "",
                    price = doc.getString("price") ?: "",
                    oldPrice = doc.getString("oldPrice") ?: "",
                    discount = doc.getString("discount") ?: "",
                    imageUrl = doc.getString("imageUrl") ?: "",
                    categoryId = doc.getLong("categoryId")?.toInt() ?: 1,
                    description = doc.getString("description") ?: "Sin descripción disponible.",
                    stock = doc.getLong("stock")?.toInt() ?: 10,
                    rating = doc.getDouble("rating")?.toFloat() ?: 4.8f,
                    reviews = doc.getString("reviews") ?: "0"
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addProduct(product: Map<String, Any>): Boolean {
        return try {
            productsCollection.add(product).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreError", "Error al añadir producto: ${e.message}", e)
            false
        }
    }

    suspend fun updateProduct(productId: String, product: Map<String, Any>): Boolean {
        return try {
            productsCollection.document(productId).update(product).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteProduct(productId: String): Boolean {
        return try {
            productsCollection.document(productId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun seedProducts(products: List<Product>): Int {
        var addedCount = 0
        products.forEach { product ->
            val productMap = mapOf(
                "name" to product.name,
                "price" to product.price,
                "oldPrice" to product.oldPrice,
                "discount" to product.discount,
                "imageUrl" to product.imageUrl,
                "categoryId" to product.categoryId,
                "description" to product.description,
                "stock" to product.stock,
                "rating" to product.rating,
                "reviews" to product.reviews
            )
            if (addProduct(productMap)) addedCount++
        }
        return addedCount
    }

    // --- SECCIÓN DE PEDIDOS ---

    suspend fun getOrders(): List<Order> {
        return try {
            val snapshot = db.collection("orders")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get().await()
            snapshot.documents.mapNotNull { doc ->
                val itemsList = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
                val items = itemsList.map {
                    OrderItem(
                        productId = it["productId"] as? String ?: "",
                        productName = it["productName"] as? String ?: "",
                        quantity = (it["quantity"] as? Long)?.toInt() ?: 0,
                        price = it["price"] as? String ?: ""
                    )
                }
                Order(
                    id = doc.id,
                    userEmail = doc.getString("userEmail") ?: "",
                    items = items,
                    total = doc.getDouble("total") ?: 0.0,
                    status = doc.getString("status") ?: "Pendiente",
                    timestamp = doc.getLong("timestamp") ?: 0L
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addOrder(order: Order): Boolean {
        return try {
            db.collection("orders").add(order).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String): Boolean {
        return try {
            productsCollection.firestore.collection("orders").document(orderId).update("status", newStatus).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // --- SECCIÓN DE USUARIOS ---

    suspend fun saveUserToFirestore(uid: String, name: String, phone: String, email: String): Boolean {
        return try {
            val userData = mapOf(
                "uid" to uid,
                "name" to name,
                "phone" to phone,
                "email" to email,
                "method" to "email",
                "role" to "client",
                "createdAt" to System.currentTimeMillis()
            )
            db.collection("users").document(uid).set(userData).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreError", "Error al guardar usuario: ${e.message}", e)
            false
        }
    }

    suspend fun getUsers(): List<Map<String, String>> {
        return try {
            val snapshot = db.collection("users").get().await()
            snapshot.documents.map { doc ->
                mapOf(
                    "name" to (doc.getString("name") ?: "N/A"),
                    "email" to (doc.getString("email") ?: "N/A"),
                    "phone" to (doc.getString("phone") ?: "N/A"),
                    "method" to (doc.getString("method") ?: "email")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getUserData(email: String): Map<String, String>? {
        return try {
            val snapshot = db.collection("users")
                .whereEqualTo("email", email)
                .get().await()
            
            if (!snapshot.isEmpty) {
                val doc = snapshot.documents[0]
                mapOf(
                    "name" to (doc.getString("name") ?: "Usuario"),
                    "email" to (doc.getString("email") ?: email),
                    "phone" to (doc.getString("phone") ?: ""),
                    "role" to (doc.getString("role") ?: "client")
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }

    // --- SECCIÓN DE BANNERS / CONFIG ---

    suspend fun getPromoConfig(): Map<String, String> {
        return try {
            val doc = db.collection("config").document("promo").get().await()
            if (doc.exists()) {
                mapOf(
                    "title" to (doc.getString("title") ?: "¡OFERTA DE BIENVENIDA!"),
                    "subtitle" to (doc.getString("subtitle") ?: "Hasta 90% de descuento")
                )
            } else {
                mapOf("title" to "¡OFERTA DE BIENVENIDA!", "subtitle" to "Hasta 90% de descuento")
            }
        } catch (e: Exception) {
            mapOf("title" to "¡OFERTA DE BIENVENIDA!", "subtitle" to "Hasta 90% de descuento")
        }
    }

    suspend fun updatePromoConfig(title: String, subtitle: String): Boolean {
        return try {
            val data = mapOf("title" to title, "subtitle" to subtitle)
            db.collection("config").document("promo").set(data).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreError", "Error al actualizar promo: ${e.message}", e)
            false
        }
    }

    // --- SECCIÓN DE WISHLIST ---

    suspend fun toggleWishlist(userEmail: String, productId: String): Boolean {
        return try {
            val wishlistRef = db.collection("users_wishlist").document(userEmail)
            val doc = wishlistRef.get().await()
            val currentList = doc.get("products") as? List<String> ?: emptyList()
            
            val newList = if (currentList.contains(productId)) {
                currentList.filter { it != productId }
            } else {
                currentList + productId
            }
            
            wishlistRef.set(mapOf("products" to newList)).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getWishlist(userEmail: String): List<String> {
        return try {
            val doc = db.collection("users_wishlist").document(userEmail).get().await()
            doc.get("products") as? List<String> ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- SECCIÓN DE RESEÑAS ---

    data class ProductReview(
        val userName: String = "",
        val rating: Float = 5f,
        val comment: String = "",
        val timestamp: Long = System.currentTimeMillis()
    )

    suspend fun addReview(productId: String, review: ProductReview): Boolean {
        return try {
            db.collection("products").document(productId)
                .collection("reviews").add(review).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getReviews(productId: String): List<ProductReview> {
        return try {
            val snapshot = db.collection("products").document(productId)
                .collection("reviews").orderBy("timestamp", Query.Direction.DESCENDING).get().await()
            snapshot.documents.mapNotNull { doc ->
                ProductReview(
                    userName = doc.getString("userName") ?: "Anónimo",
                    rating = doc.getDouble("rating")?.toFloat() ?: 5f,
                    comment = doc.getString("comment") ?: "",
                    timestamp = doc.getLong("timestamp") ?: 0L
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
