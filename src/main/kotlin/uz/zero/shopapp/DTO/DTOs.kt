package uz.zero.shopapp.DTO

import java.math.BigDecimal
import java.util.Date

data class CategoryCreateRequest(
    val name: String,
    val order: Long,
    val description: String
)

data class CategoryUpdateRequest(
    val name: String?,
    val order: Long?,
    val description: String?
)

data class CategoryResponse(
    val id: Long,
    val name: String,
    val order: Long,
    val description: String,
    val createdDate: Date,
    val modifiedDate: Date?
)

data class LocalizedNameRequest(
    val uz: String,
    val ru: String,
    val en: String
)

data class ProductCreateRequest(
    val name: LocalizedNameRequest,
    val count: Long,
    val categoryId: Long
)

data class ProductUpdateRequest(
    val name: LocalizedNameRequest?,
    val count: Long?,
    val categoryId: Long?
)

data class ProductResponse(
    val id: Long,
    val name: String,
    val nameRaw: LocalizedNameResponse,
    val count: Long,
    val category: CategoryResponse
)

data class LocalizedNameResponse(
    val uz: String,
    val ru: String,
    val en: String
)

data class DepositRequest(
    val amount: BigDecimal
)

data class DepositResponse(
    val newBalance: BigDecimal,
    val depositId: Long,
    val date: Date
)

data class UserCreateRequest(
    val fullname: String,
    val username: String,
    val balance: BigDecimal = BigDecimal.ZERO
)


data class UserDepositHistoryResponse(
    val id: Long,
    val amount: BigDecimal,
    val date: Date
)

data class UserPurchaseHistoryResponse(
    val id: Long,
    val totalAmount: BigDecimal,
    val date: Date
)

data class PurchaseItemRequest(
    val productId: Long,
    val count: Long
)

data class PurchaseRequest(
    val items: List<PurchaseItemRequest>
)

data class PurchaseResponse(
    val transactionId: Long,
    val userId: Long,
    val totalAmount: BigDecimal,
    val date: Date,
    val items: List<TransactionItemResponse>
)

data class TransactionItemResponse(
    val productId: Long,
    val productName: String,
    val count: Long,
    val amount: BigDecimal,
    val totalAmount: BigDecimal
)

data class AdminTransactionResponse(
    val id: Long,
    val user: UserShortResponse,
    val totalAmount: BigDecimal,
    val date: Date
)

data class UserShortResponse(
    val id: Long,
    val fullname: String,
    val username: String
)