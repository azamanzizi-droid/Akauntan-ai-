package com.example.data

import com.example.data.dao.CommitmentDao
import com.example.data.dao.TransactionDao
import com.example.data.model.Commitment
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow

class BusinessRepository(
    private val transactionDao: TransactionDao,
    private val commitmentDao: CommitmentDao
) {
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()
    val allCommitments: Flow<List<Commitment>> = commitmentDao.getAllCommitments()

    suspend fun insertTransaction(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Int) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun clearAllTransactions() {
        transactionDao.clearAllTransactions()
    }

    suspend fun insertCommitment(commitment: Commitment) {
        commitmentDao.insertCommitment(commitment)
    }

    suspend fun deleteCommitmentById(id: Int) {
        commitmentDao.deleteCommitmentById(id)
    }

    suspend fun updateCommitmentStatus(id: Int, status: String) {
        commitmentDao.updateCommitmentStatus(id, status)
    }

    suspend fun clearAllCommitments() {
        commitmentDao.clearAllCommitments()
    }
}
