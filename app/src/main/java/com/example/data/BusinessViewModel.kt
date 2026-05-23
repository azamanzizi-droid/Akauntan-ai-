package com.example.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiService
import com.example.data.model.Commitment
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Chat Message Model
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

// Main UI state
data class DashboardUiState(
    val transactions: List<Transaction> = emptyList(),
    val commitments: List<Commitment> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalCapital: Double = 0.0,
    val totalWithdrawal: Double = 0.0,
    val netProfit: Double = 0.0,
    val totalCashIn: Double = 0.0,
    val totalCashOut: Double = 0.0,
    val netCashFlow: Double = 0.0,
    val receivablesPending: Double = 0.0,
    val payablesPending: Double = 0.0
)

class BusinessViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BusinessRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = BusinessRepository(database.transactionDao(), database.commitmentDao())

        // Seed sample starting state data on empty database
        seedDemoDataIfEmpty()
    }

    // Expose DB flows
    val transactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val commitments: StateFlow<List<Commitment>> = repository.allCommitments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Deriving KPIs & dashboard metrics reactively
    val dashboardState: StateFlow<DashboardUiState> = combine(transactions, commitments) { txs, coms ->
        val income = txs.filter { it.type == "INCOME" }.sumOf { it.amount }
        val expense = txs.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val capital = txs.filter { it.type == "CAPITAL" }.sumOf { it.amount }
        val withdrawal = txs.filter { it.type == "WITHDRAWAL" }.sumOf { it.amount }

        val netProfit = income - expense
        val cashIn = income + capital
        val cashOut = expense + withdrawal
        val cashflow = cashIn - cashOut

        val rxPending = coms.filter { it.isIncoming && it.status == "PENDING" }.sumOf { it.amount }
        val txPending = coms.filter { !it.isIncoming && it.status == "PENDING" }.sumOf { it.amount }

        DashboardUiState(
            transactions = txs,
            commitments = coms,
            totalIncome = income,
            totalExpense = expense,
            totalCapital = capital,
            totalWithdrawal = withdrawal,
            netProfit = netProfit,
            totalCashIn = cashIn,
            totalCashOut = cashOut,
            netCashFlow = cashflow,
            receivablesPending = rxPending,
            payablesPending = txPending
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())

    // AI Accountant Chat Space
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "Hai! Saya adalah AI Akauntan Pintar perniagaan anda. 💼🤖\n\nSaya sedia melayani sebarang pertanyaan mengenai lejar transaksi, prestasi untung rugi, analisa aliran tunai, atau status komitmen bil anda. Bagaimana saya boleh bantu anda hari ini?",
                isUser = false
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    fun insertTransaction(
        description: String,
        amount: Double,
        type: String,
        category: String,
        paymentMethod: String,
        timestamp: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            repository.insertTransaction(
                Transaction(
                    description = description,
                    amount = amount,
                    type = type,
                    category = category,
                    paymentMethod = paymentMethod,
                    date = timestamp
                )
            )
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repository.deleteTransactionById(id)
        }
    }

    fun insertCommitment(
        name: String,
        amount: Double,
        dueDate: Long,
        isIncoming: Boolean,
        category: String
    ) {
        viewModelScope.launch {
            repository.insertCommitment(
                Commitment(
                    name = name,
                    amount = amount,
                    dueDate = dueDate,
                    status = "PENDING",
                    isIncoming = isIncoming,
                    category = category
                )
            )
        }
    }

    fun deleteCommitment(id: Int) {
        viewModelScope.launch {
            repository.deleteCommitmentById(id)
        }
    }

    fun payCommitment(commitment: Commitment, paymentMethod: String) {
        viewModelScope.launch {
            // Update commitment status to PAID
            repository.updateCommitmentStatus(commitment.id, "PAID")

            // Automatically generate a matching book entry in our general ledger (Double Entry / Flow Sync)
            val txType = if (commitment.isIncoming) "INCOME" else "EXPENSE"
            val txDesc = if (commitment.isIncoming) {
                "Terima Pembayaran: ${commitment.name}"
            } else {
                "Selesai Bayar Komitmen: ${commitment.name}"
            }

            repository.insertTransaction(
                Transaction(
                    description = txDesc,
                    amount = commitment.amount,
                    type = txType,
                    category = commitment.category,
                    paymentMethod = paymentMethod,
                    date = System.currentTimeMillis()
                )
            )
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.clearAllTransactions()
            repository.clearAllCommitments()
            _chatMessages.update {
                listOf(
                    ChatMessage(
                        text = "Data anda telah dikosongkan secara sepenuhnya. Sila masukkan transaksi baru atau klik 'Muat Contoh Data' di dashboard. Bagaimana saya boleh bantu anda mula?",
                        isUser = false
                    )
                )
            }
        }
    }

    fun seedDemoData() {
        viewModelScope.launch {
            // Seeding beautiful accounting examples in BM
            val now = System.currentTimeMillis()
            val dayMs = 24 * 60 * 60 * 1000L

            repository.insertTransaction(Transaction(description = "Suntikan Modal Permulaan", amount = 15000.0, type = "CAPITAL", category = "Modal", paymentMethod = "Bank", date = now - 15 * dayMs))
            repository.insertTransaction(Transaction(description = "Jualan Produk bundle biskut", amount = 4250.0, type = "INCOME", category = "Jualan", paymentMethod = "Tunai", date = now - 12 * dayMs))
            repository.insertTransaction(Transaction(description = "Bayar sewa pejabat Mei", amount = 1500.0, type = "EXPENSE", category = "Sewa", paymentMethod = "Bank", date = now - 10 * dayMs))
            repository.insertTransaction(Transaction(description = "Invois Jualan Katering diselesaikan", amount = 3800.0, type = "INCOME", category = "Jualan", paymentMethod = "Bank", date = now - 8 * dayMs))
            repository.insertTransaction(Transaction(description = "Beli stok bahan mentah premium", amount = 2200.0, type = "EXPENSE", category = "Runcit & Stok", paymentMethod = "Bank", date = now - 5 * dayMs))
            repository.insertTransaction(Transaction(description = "Simpanan/Ambilan tunai peribadi", amount = 800.0, type = "WITHDRAWAL", category = "Ambilan", paymentMethod = "Tunai", date = now - 3 * dayMs))
            repository.insertTransaction(Transaction(description = "Bil utiliti & letrik kedai", amount = 450.0, type = "EXPENSE", category = "Utiliti", paymentMethod = "Tunai", date = now - 2 * dayMs))
            repository.insertTransaction(Transaction(description = "Kos kempen pemasaran FB Ads", amount = 600.0, type = "EXPENSE", category = "Pemasaran", paymentMethod = "Kad", date = now - dayMs))

            // Seeding ongoing commitments
            repository.insertCommitment(Commitment(name = "Bil Unifi Kedai Mei", amount = 149.0, dueDate = now + 4 * dayMs, status = "PENDING", isIncoming = false, category = "Utiliti"))
            repository.insertCommitment(Commitment(name = "Invois Pelanggan Restoran Amin", amount = 1850.0, dueDate = now + 6 * dayMs, status = "PENDING", isIncoming = true, category = "Jualan"))
            repository.insertCommitment(Commitment(name = "Gaji Pembantu Kedai (Fatimah)", amount = 1500.0, dueDate = now + 8 * dayMs, status = "PENDING", isIncoming = false, category = "Gaji"))
            repository.insertCommitment(Commitment(name = "Bayaran Supplier Plastik", amount = 350.0, dueDate = now + 2 * dayMs, status = "PENDING", isIncoming = false, category = "Runcit & Stok"))
        }
    }

    private fun seedDemoDataIfEmpty() {
        viewModelScope.launch {
            val existingTxs = repository.allTransactions.first()
            if (existingTxs.isEmpty()) {
                seedDemoData()
            }
        }
    }

    fun submitUserMessage(messageText: String) {
        if (messageText.isBlank()) return

        // Append user prompt first
        val userMsg = ChatMessage(text = messageText, isUser = true)
        _chatMessages.update { it + userMsg }

        _isChatLoading.value = true

        viewModelScope.launch {
            val txsList = transactions.value
            val comsList = commitments.value

            // Prepare history in proper Pair form for service context optimization
            val historyContext = _chatMessages.value
                .dropLast(1) // Drop current user message since it's sent as separate parameter
                .takeLast(10) // Limit to last 10 turns context window
                .map { Pair(it.text, it.isUser) }

            val response = GeminiService.getFinancialAdvice(
                userMessage = messageText,
                history = historyContext,
                transactions = txsList,
                commitments = comsList
            )

            val modelMsg = ChatMessage(text = response, isUser = false)
            _chatMessages.update { it + modelMsg }
            _isChatLoading.value = false
        }
    }
}
