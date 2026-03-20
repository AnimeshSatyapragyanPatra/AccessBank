package com.accessbank.repository

import com.accessbank.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

@Singleton
class BankingRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val currentUserId get() = auth.currentUser?.uid ?: ""

    // --- Account ---

    fun getAccountBalance(): Flow<Result<BankAccount>> = callbackFlow {
        trySend(Result.Loading)
        val listener = firestore
            .collection("accounts")
            .whereEqualTo("userId", currentUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to fetch balance"))
                    return@addSnapshotListener
                }
                val account = snapshot?.documents?.firstOrNull()
                    ?.toObject(BankAccount::class.java)
                if (account != null) {
                    trySend(Result.Success(account))
                } else {
                    trySend(Result.Error("Account not found"))
                }
            }
        awaitClose { listener.remove() }
    }

    // --- Transactions ---

    fun getRecentTransactions(limit: Int = 10): Flow<Result<List<Transaction>>> = callbackFlow {
        trySend(Result.Loading)
        val listener = firestore
            .collection("transactions")
            .whereEqualTo("userId", currentUserId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to fetch transactions"))
                    return@addSnapshotListener
                }
                val transactions = snapshot?.documents?.mapNotNull {
                    it.toObject(Transaction::class.java)
                } ?: emptyList()
                trySend(Result.Success(transactions))
            }
        awaitClose { listener.remove() }
    }

    suspend fun initiateTransfer(
        recipientUpi: String,
        amount: Double,
        description: String
    ): Result<String> {
        return try {
            // In production: call a Cloud Function for secure transfer
            // Here we write a pending transaction for demo
            val txn = Transaction(
                userId = currentUserId,
                type = TransactionType.DEBIT,
                amount = amount,
                description = description,
                recipientUpi = recipientUpi,
                status = TransactionStatus.PENDING,
                category = TransactionCategory.TRANSFER
            )
            val ref = firestore.collection("transactions").add(txn).await()

            // Simulate deducting balance (Cloud Function should do this in production)
            firestore.collection("accounts")
                .whereEqualTo("userId", currentUserId)
                .get().await()
                .documents.firstOrNull()?.reference?.let { accountRef ->
                    val current = accountRef.get().await().toObject(BankAccount::class.java)
                    if (current != null && current.balance >= amount) {
                        accountRef.update("balance", current.balance - amount).await()
                        // Mark transaction as success
                        ref.update("status", TransactionStatus.SUCCESS.name).await()
                    } else {
                        ref.update("status", TransactionStatus.FAILED.name).await()
                        return Result.Error("Insufficient balance")
                    }
                }

            Result.Success(ref.id)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Transfer failed")
        }
    }

    // --- Bills ---

    fun getPendingBills(): Flow<Result<List<Bill>>> = callbackFlow {
        trySend(Result.Loading)
        val listener = firestore
            .collection("bills")
            .whereEqualTo("userId", currentUserId)
            .whereEqualTo("isPaid", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.message ?: "Failed to fetch bills"))
                    return@addSnapshotListener
                }
                val bills = snapshot?.documents?.mapNotNull {
                    it.toObject(Bill::class.java)
                } ?: emptyList()
                trySend(Result.Success(bills))
            }
        awaitClose { listener.remove() }
    }

    suspend fun payBill(billId: String, amount: Double): Result<Unit> {
        return try {
            firestore.collection("bills").document(billId)
                .update("isPaid", true).await()

            val txn = Transaction(
                userId = currentUserId,
                type = TransactionType.DEBIT,
                amount = amount,
                description = "Bill payment",
                status = TransactionStatus.SUCCESS,
                category = TransactionCategory.BILL_PAYMENT
            )
            firestore.collection("transactions").add(txn).await()

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Bill payment failed")
        }
    }

    // --- Auth ---

    fun isLoggedIn(): Boolean = auth.currentUser != null

    suspend fun signInAnonymously(): Result<String> {
        return try {
            val result = auth.signInAnonymously().await()
            Result.Success(result.user?.uid ?: "")
        } catch (e: Exception) {
            Result.Error(e.message ?: "Sign in failed")
        }
    }
}
