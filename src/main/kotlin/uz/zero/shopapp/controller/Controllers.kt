package uz.zero.shopapp.controller

import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import uz.zero.shopapp.DTO.CategoryCreateRequest
import uz.zero.shopapp.DTO.CategoryResponse
import uz.zero.shopapp.DTO.CategoryUpdateRequest
import uz.zero.shopapp.DTO.DepositRequest
import uz.zero.shopapp.DTO.ProductCreateRequest
import uz.zero.shopapp.DTO.ProductUpdateRequest
import uz.zero.shopapp.DTO.PurchaseRequest
import uz.zero.shopapp.DTO.UserCreateRequest
import uz.zero.shopapp.service.CategoryService
import uz.zero.shopapp.service.ProductService
import uz.zero.shopapp.service.TransactionService
import uz.zero.shopapp.service.UserService

@RestController
@RequestMapping("/category")
class CategoryController(private val categoryService: CategoryService) {

    @GetMapping
    fun listCategories(): List<CategoryResponse> = categoryService.listAll()

    @GetMapping("/{id}")
    fun getCategory(@PathVariable id: Long): CategoryResponse = categoryService.getById(id)

    @PostMapping
    fun createCategory(@RequestBody request: CategoryCreateRequest): CategoryResponse =
        categoryService.create(request)

    @PutMapping("/{id}")
    fun updateCategory(@PathVariable id: Long, @RequestBody request: CategoryUpdateRequest): CategoryResponse =
        categoryService.update(id, request)

    @DeleteMapping("/{id}")
    fun deleteCategory(@PathVariable id: Long) = categoryService.delete(id)
}

@RestController
@RequestMapping("/product")
class ProductController(private val productService: ProductService) {

    @GetMapping
    fun listProducts() = productService.listAll()

    @GetMapping("/{id}")
    fun getProduct(@PathVariable id: Long) = productService.getById(id)

    @PostMapping
    fun createProduct(@RequestBody request: ProductCreateRequest) = productService.create(request)

    @PutMapping("/{id}")
    fun updateProduct(@PathVariable id: Long, @RequestBody request: ProductUpdateRequest) = productService.update(id, request)

    @DeleteMapping("/{id}")
    fun deleteProduct(@PathVariable id: Long) = productService.delete(id)
}

@RestController
@RequestMapping("/user")
class UserController(private val userService: UserService) {

    @PostMapping("/")
    fun createUser(@RequestBody request: UserCreateRequest) = userService.createUser(request)

    @PostMapping("/{id}/deposit")
    fun deposit(@PathVariable id: Long, @RequestBody request: DepositRequest) =
        userService.deposit(id, request)

    @GetMapping("/{id}/deposit-history")
    fun depositHistory(@PathVariable id: Long) = userService.getDepositHistory(id)

    @GetMapping("/{id}/purchase-history")
    fun purchaseHistory(@PathVariable id: Long) = userService.getPurchaseHistory(id)
}


@RestController
@RequestMapping("/transaction")
class TransactionController(private val transactionService: TransactionService) {

    @PostMapping("/buy")
    fun buy(@RequestParam userId: Long, @RequestBody request: PurchaseRequest) = transactionService.buy(userId, request)

    @GetMapping("/{txId}/items")
    fun items(@PathVariable txId: Long) = transactionService.getTransactionItems(txId)
}

@RestController
@RequestMapping("/admin")
class AdminController(private val transactionService: TransactionService) {

    @GetMapping("/transactions")
    fun allTransactions() = transactionService.getAllTransactions()
}
