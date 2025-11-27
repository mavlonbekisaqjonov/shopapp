package uz.zero.shopapp.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import uz.zero.shopapp.DTO.*
import uz.zero.shopapp.entity.*
import uz.zero.shopapp.exception.*
import uz.zero.shopapp.repository.*
import java.math.BigDecimal

@Service
class UserService(
    private val userRepository: UserRepository,
    private val userPaymentTransactionRepository: UserPaymentTransactionRepository,
    private val transactionRepository: TransactionRepository
) {

    @Transactional
    fun createUser(request: UserCreateRequest): UserShortResponse {
        val fullname = request.fullname.trim()
        val username = request.username.trim()

        if (fullname.isEmpty()) throw InvalidFullnameException()
        if (username.isEmpty()) throw InvalidUsername()
        if (username.length <= 3) throw InvalidUsername()
        if (request.balance < BigDecimal.ZERO) throw InvalidAmountException()

        if (userRepository.findAllNotDeleted().any { it.username == username }) {
            throw UserAlreadyExists()
        }

        val user = User(
            fullname = fullname,
            username = username,
            balance = request.balance
        )
        val savedUser = userRepository.save(user)

        return UserShortResponse(
            id = savedUser.id!!,
            fullname = savedUser.fullname,
            username = savedUser.username
        )
    }

    @Transactional
    fun deposit(userId: Long, request: DepositRequest): DepositResponse {
        val user = userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()
        if (request.amount <= BigDecimal.ZERO) throw InvalidAmountException()

        user.balance += request.amount
        userRepository.save(user)

        val tx = UserPaymentTransaction(user = user, amount = request.amount)
        val savedTx = userPaymentTransactionRepository.save(tx)

        return DepositResponse(newBalance = user.balance, depositId = savedTx.id!!, date = savedTx.date)
    }

    @Transactional(readOnly = true)
    fun getDepositHistory(userId: Long): List<UserDepositHistoryResponse> {
        val user = userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()
        return userPaymentTransactionRepository.findAllNotDeleted()
            .filter { it.user.id == user.id }
            .map { UserDepositHistoryResponse(it.id!!, it.amount, it.date) }
    }

    @Transactional(readOnly = true)
    fun getPurchaseHistory(userId: Long): List<UserPurchaseHistoryResponse> {
        val user = userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()
        return transactionRepository.findAllNotDeleted()
            .filter { it.user.id == user.id }
            .map { UserPurchaseHistoryResponse(it.id!!, it.totalAmount, it.date) }
    }
}


@Service
class CategoryService(private val categoryRepository: CategoryRepository) {

    @Transactional(readOnly = true)
    fun listAll(): List<CategoryResponse> =
        categoryRepository.findAllNotDeleted().map { it.toResponse() }

    @Transactional(readOnly = true)
    fun getById(id: Long): CategoryResponse =
        categoryRepository.findByIdAndDeletedFalse(id)?.toResponse() ?: throw CategoryNotFoundException()

    @Transactional
    fun create(request: CategoryCreateRequest): CategoryResponse {
        val name = request.name.trim()
        if (name.isEmpty()) throw InvalidCategoryNameException()
        if (request.order < 0) throw InvalidOrderException()

        val category = Category(name = name, order = request.order, description = request.description)
        return categoryRepository.save(category).toResponse()
    }

    @Transactional
    fun update(id: Long, request: CategoryUpdateRequest): CategoryResponse {
        val category = categoryRepository.findByIdAndDeletedFalse(id) ?: throw CategoryNotFoundException()
        request.name?.let {
            val n = it.trim()
            if (n.isEmpty()) throw InvalidCategoryNameException()
            category.name = n
        }
        request.order?.let {
            if (it < 0) throw InvalidOrderException()
            category.order = it
        }
        request.description?.let { category.description = it }
        return categoryRepository.save(category).toResponse()
    }

    @Transactional
    fun delete(id: Long) = categoryRepository.trash(id)

    private fun Category.toResponse() = CategoryResponse(
        id = this.id!!,
        name = this.name,
        order = this.order,
        description = this.description,
        createdDate = this.createdDate!!,
        modifiedDate = this.modifiedDate
    )
}


@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) {

    @Transactional(readOnly = true)
    fun listAll(): List<ProductResponse> = productRepository.findAllNotDeleted().map { it.toResponse() }

    @Transactional(readOnly = true)
    fun getById(id: Long): ProductResponse =
        productRepository.findByIdAndDeletedFalse(id)?.toResponse() ?: throw ProductNotFoundException()

    @Transactional
    fun create(request: ProductCreateRequest): ProductResponse {
        val nameReq = request.name
        if (nameReq.uz.isBlank() || nameReq.ru.isBlank() || nameReq.en.isBlank()) throw InvalidLocalizedNameException()
        if (request.count < 0) throw InvalidProductCountException()

        val category = categoryRepository.findByIdAndDeletedFalse(request.categoryId) ?: throw CategoryNotFoundException()

        val product = Product(
            name = LocalizedName(nameReq.uz.trim(), nameReq.ru.trim(), nameReq.en.trim()),
            count = request.count,
            category = category
        )
        return productRepository.save(product).toResponse()
    }

    @Transactional
    fun update(id: Long, request: ProductUpdateRequest): ProductResponse {
        val product = productRepository.findByIdAndDeletedFalse(id) ?: throw ProductNotFoundException()
        request.name?.let {
            if (it.uz.isBlank() || it.ru.isBlank() || it.en.isBlank()) throw InvalidLocalizedNameException()
            product.name = LocalizedName(it.uz.trim(), it.ru.trim(), it.en.trim())
        }
        request.count?.let {
            if (it < 0) throw InvalidProductCountException()
            product.count = it
        }
        request.categoryId?.let {
            product.category = categoryRepository.findByIdAndDeletedFalse(it) ?: throw CategoryNotFoundException()
        }
        return productRepository.save(product).toResponse()
    }

    @Transactional
    fun delete(id: Long) = productRepository.trash(id)

    private fun Product.toResponse(): ProductResponse {
        val cat = this.category ?: throw CategoryNotFoundException()
        return ProductResponse(
            id = this.id!!,
            name = this.name.localized(),
            nameRaw = LocalizedNameResponse(this.name.uz, this.name.ru, this.name.en),
            count = this.count,
            category = cat.toResponse()
        )
    }

    private fun Category.toResponse() = CategoryResponse(
        id = this.id!!,
        name = this.name,
        order = this.order,
        description = this.description,
        createdDate = this.createdDate!!,
        modifiedDate = this.modifiedDate
    )
}


@Service
class TransactionService(
    private val transactionRepository: TransactionRepository,
    private val transactionItemRepository: TransactionItemRepository,
    private val productRepository: ProductRepository,
    private val userRepository: UserRepository
) {

    @Transactional
    fun buy(userId: Long, request: PurchaseRequest): PurchaseResponse {
        val user = userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()

        if (request.items.isEmpty()) throw InvalidPurchaseException()

        val productMap = mutableMapOf<Long, Product>()
        val txItems = mutableListOf<TransactionItem>()

        for (item in request.items) {
            if (item.count <= 0) throw InvalidItemCountException()
            val product = productRepository.findByIdAndDeletedFalse(item.productId) ?: throw ProductNotFoundException()
            productMap[item.productId] = product
        }

        var totalAmount = BigDecimal.ZERO
        for (item in request.items) {
            val product = productMap[item.productId]!!
            if (product.count < item.count) throw InsufficientStockException()
            val amount = BigDecimal(item.count)
            totalAmount += amount
        }

        if (user.balance < totalAmount) throw InsufficientBalanceException()

        for (item in request.items) {
            val product = productMap[item.productId]!!
            product.count -= item.count
            productRepository.save(product)
        }

        val transaction = Transaction(user = user, totalAmount = totalAmount, items = mutableListOf())
        val itemsList = request.items.map { item ->
            val product = productMap[item.productId]!!
            TransactionItem(product = product, count = item.count, amount = BigDecimal(item.count), totalAmount = BigDecimal(item.count), transaction = transaction)
        }.toMutableList()

        user.balance -= totalAmount
        userRepository.save(user)

        transaction.items = itemsList
        transaction.totalAmount = totalAmount

        val savedTx = transactionRepository.save(transaction)

        val responseItems = savedTx.items.map {
            TransactionItemResponse(it.product.id!!, it.product.name.localized(), it.count, it.amount, it.totalAmount)
        }

        return PurchaseResponse(
            transactionId = savedTx.id!!,
            userId = user.id!!,
            totalAmount = totalAmount,
            date = savedTx.date,
            items = responseItems
        )
    }

    @Transactional(readOnly = true)
    fun getTransactionItems(txId: Long): List<TransactionItemResponse> {
        val tx = transactionRepository.findByIdAndDeletedFalse(txId) ?: throw TransactionNotFoundException()
        return tx.items.map {
            TransactionItemResponse(it.product.id!!, it.product.name.localized(), it.count, it.amount, it.totalAmount)
        }
    }

    @Transactional(readOnly = true)
    fun getAllTransactions(): List<AdminTransactionResponse> =
        transactionRepository.findAllNotDeleted().map {
            AdminTransactionResponse(it.id!!, UserShortResponse(it.user.id!!, it.user.fullname, it.user.username), it.totalAmount, it.date)
        }
}
