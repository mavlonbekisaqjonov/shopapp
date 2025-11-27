package uz.zero.shopapp.exception

import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.context.support.ResourceBundleMessageSource
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import uz.zero.shopapp.enum.ErrorCodes
import java.util.Locale

@ControllerAdvice
class ExceptionHandler(
    private val errorMessageSource: ResourceBundleMessageSource,
) {
    @ExceptionHandler(Throwable::class)
    fun handleOtherExceptions(exception: Throwable): ResponseEntity<Any> {
        when (exception) {
            is ShopAppException -> {
                return ResponseEntity.badRequest().body(exception.getErrorMessage(errorMessageSource))
            }

            else -> {
                exception.printStackTrace()
                return ResponseEntity.badRequest().body(
                    BaseMessage(
                        100, "Iltimos support bilan bog'laning"
                    )
                )
            }
        }
    }
}

sealed class ShopAppException(message: String? = null) : RuntimeException(message) {
    abstract fun errorCode(): ErrorCodes
    protected open fun getErrorMessageArguments(): Array<Any>? = null
    fun getErrorMessage(errorMessageSource: ResourceBundleMessageSource): BaseMessage {
        return BaseMessage(
            errorCode().code, errorMessageSource.getMessage(
                errorCode().toString(), getErrorMessageArguments(), Locale(LocaleContextHolder.getLocale().language)
            )
        )
    }
}

class CategoryNotFoundException : ShopAppException() {
    override fun errorCode() = ErrorCodes.CATEGORY_NOT_FOUND
}

class ProductNotFoundException : ShopAppException() {
    override fun errorCode() = ErrorCodes.PRODUCT_NOT_FOUND
}

class UserNotFoundException : ShopAppException() {
    override fun errorCode() = ErrorCodes.USER_NOT_FOUND
}

class TransactionNotFoundException : ShopAppException() {
    override fun errorCode() = ErrorCodes.TRANSACTION_NOT_FOUND
}

class InsufficientBalanceException : ShopAppException() {
    override fun errorCode() = ErrorCodes.INSUFFICIENT_BALANCE
}

class InsufficientStockException : ShopAppException() {
    override fun errorCode() = ErrorCodes.INSUFFICIENT_STOCK
}

class InvalidAmountException : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_AMOUNT
}

class UserAlreadyExists : ShopAppException() {
    override fun errorCode() = ErrorCodes.USER_ALREADY_EXISTS
}

class InvalidUsername : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_USERNAME
}

class InvalidFullnameException : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_FULL_NAME
}

class InvalidLocalizedNameException : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_LOCALIZED_NAME
}

class InvalidProductCountException : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_PRODUCT_COUNT
}

class InvalidOrderException : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_ORDER
}

class InvalidItemCountException : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_ITEM_COUNT
}

class InvalidPurchaseException : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_PURCHASE
}

class InvalidCategoryNameException : ShopAppException() {
    override fun errorCode(): ErrorCodes = ErrorCodes.INVALID_CATEGORY_NAME
}
