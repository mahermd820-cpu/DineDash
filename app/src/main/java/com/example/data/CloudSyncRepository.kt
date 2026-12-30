package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) {
            "User must be signed in with Google before accessing Firestore."
        }
        return uid
    }

    private fun safeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifEmpty { "doc_1" }

    fun observeOrders(userId: String): Flow<List<CloudOrder>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/orders"
        emitAll(
            db.collection("users").document(userId).collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    suspend fun createOrder(order: CloudOrder): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("orders")
            val docRef = col.document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "orderCode" to order.orderCode.take(32),
                "summaryBn" to order.summaryBn.take(1000).ifBlank { "খাবার অর্ডার" },
                "itemCount" to order.itemCount.coerceIn(1L, 200L),
                "districtBn" to order.districtBn.take(80).ifBlank { "ঢাকা" },
                "areaDetailBn" to order.areaDetailBn.take(200).ifBlank { "ঢাকা" },
                "totalAmount" to order.totalAmount.coerceIn(0L, 500000L),
                "discountAmount" to order.discountAmount.coerceIn(0L, 50000L),
                "deliveryModeBn" to order.deliveryModeBn.take(80).ifBlank { "দ্রুত রাইডার" },
                "paymentMethodBn" to order.paymentMethodBn.take(80).ifBlank { "বিকাশ" },
                "scheduleSlotBn" to order.scheduleSlotBn.take(100).ifBlank { "এখনই" },
                "groupSplitCount" to order.groupSplitCount.coerceIn(1L, 20L),
                "statusStep" to 0L,
                "riderNameBn" to order.riderNameBn.take(80).ifBlank { "রাইডার" },
                "riderPhone" to order.riderPhone.take(30).ifBlank { "01700-000000" },
                "interDistrict" to order.interDistrict,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun advanceOrderStep(orderId: String, nextStep: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders/$orderId"
        return try {
            val uid = requireUserId()
            val cleanId = safeId(orderId)
            val docRef = db.collection("users").document(uid).collection("orders").document(cleanId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "statusStep" to nextStep.coerceIn(0L, 4L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeFavorites(userId: String): Flow<List<CloudFavorite>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudFavorite::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    suspend fun toggleFavorite(fav: CloudFavorite, currentlyFav: Boolean): Result<Unit> {
        val docId = safeId(fav.id)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/favorites/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("favorites").document(docId)
            docPath = docRef.path
            if (currentlyFav) {
                docRef.delete().await()
            } else {
                val safeType = if (fav.type == "heritage") "heritage" else "restaurant"
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "titleBn" to fav.titleBn.take(120).ifBlank { "আইটেম" },
                        "subtitleBn" to fav.subtitleBn.take(200).ifBlank { "দেশী ফুড" },
                        "type" to safeType,
                        "rating" to fav.rating.coerceIn(0.0, 5.0),
                        "imageKey" to fav.imageKey.take(64).ifBlank { "hero_biryani" },
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlyFav) OperationType.DELETE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeAddresses(userId: String): Flow<List<CloudAddress>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/addresses"
        emitAll(
            db.collection("users").document(userId).collection("addresses")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudAddress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    suspend fun saveAddress(address: CloudAddress): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/addresses"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("addresses").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "labelBn" to address.labelBn.take(60).ifBlank { "বাসা" },
                    "districtId" to address.districtId.take(40).ifBlank { "dhaka" },
                    "areaDetailBn" to address.areaDetailBn.take(200).ifBlank { "ঢাকা" },
                    "landmarkBn" to address.landmarkBn.take(200).ifBlank { "সদর" },
                    "defaultAddress" to address.defaultAddress,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        val cleanId = safeId(addressId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/addresses/$cleanId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("addresses").document(cleanId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observePreferences(userId: String): Flow<UserPreferences?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId/profile/preferences"
        emitAll(
            db.document(path)
                .snapshots()
                .map { snap ->
                    snap.toObject(
                        UserPreferences::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    suspend fun savePreferences(prefs: UserPreferences, exists: Boolean): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val path = "users/$uid/profile/preferences"
        return try {
            val docRef = db.document(path)
            if (exists) {
                docRef.update(
                    mapOf(
                        "selectedDistrictId" to prefs.selectedDistrictId.take(40).ifBlank { "dhaka" },
                        "areaDetailBn" to prefs.areaDetailBn.take(200).ifBlank { "ঢাকা" },
                        "deshiPassActive" to prefs.deshiPassActive,
                        "loyaltyPoints" to prefs.loyaltyPoints.coerceIn(0L, 10000000L),
                        "darkTheme" to prefs.darkTheme,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "selectedDistrictId" to prefs.selectedDistrictId.take(40).ifBlank { "dhaka" },
                        "areaDetailBn" to prefs.areaDetailBn.take(200).ifBlank { "ঢাকা" },
                        "deshiPassActive" to prefs.deshiPassActive,
                        "loyaltyPoints" to prefs.loyaltyPoints.coerceIn(0L, 10000000L),
                        "darkTheme" to prefs.darkTheme,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (exists) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
