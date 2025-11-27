package uz.zero.shopapp.enum

enum class ErrorCode(val code: Int) {
    PRODUCT_NOT_FOUND(201),
    USER_NOT_FOUND(202),
    INSUFFICIENT_BALANCE(203),
    USERNAME_ALREADY_EXISTS(204),
    INVALID_AMOUNT(205),
}