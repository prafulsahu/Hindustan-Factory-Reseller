package com.socialseller.hfreseller.networklayer

import com.socialseller.hfreseller.data.model.aboutme.AboutMeResponse
import com.socialseller.hfreseller.data.model.address.AddAddressRequest
import com.socialseller.hfreseller.data.model.address.AddAddressResponse
import com.socialseller.hfreseller.data.model.address.UserAddressResponse
import com.socialseller.hfreseller.data.model.auth.RegisterRequest
import com.socialseller.hfreseller.data.model.auth.RegisterResponse
import com.socialseller.hfreseller.data.model.auth.SendOtpRequest
import com.socialseller.hfreseller.data.model.auth.SendOtpResponse
import com.socialseller.hfreseller.data.model.auth.VerifyOtpRequest
import com.socialseller.hfreseller.data.model.auth.VerifyOtpResponse
import com.socialseller.hfreseller.data.model.booking.BookingRequest
import com.socialseller.hfreseller.data.model.booking.BookingResponse
import com.socialseller.hfreseller.data.model.booking.WithdrawMoneyFromWallet
import com.socialseller.hfreseller.data.model.buy.BuyRequestRazorPay
import com.socialseller.hfreseller.data.model.buy.BuyResponseRazorPay
import com.socialseller.hfreseller.data.model.cart.AddToCartRequest
import com.socialseller.hfreseller.data.model.cart.AddToCartResponse
import com.socialseller.hfreseller.data.model.check.CheckProductRequest
import com.socialseller.hfreseller.data.model.check.CheckProductResponse
import com.socialseller.hfreseller.data.model.courses.VideoResponse
import com.socialseller.hfreseller.data.model.global.GlobalDataResponse
import com.socialseller.hfreseller.data.model.helpandsupport.FactoryData
import com.socialseller.hfreseller.data.model.home.BannerResponse
import com.socialseller.hfreseller.data.model.home.CategoryResponse
import com.socialseller.hfreseller.data.model.home.CollectionResponse
import com.socialseller.hfreseller.data.model.myorder.MyOrderResponse
import com.socialseller.hfreseller.data.model.order.OrderRequest
import com.socialseller.hfreseller.data.model.order.OrderResponse
import com.socialseller.hfreseller.data.model.orderedproductdetails.OrderProductDetailsResponse
import com.socialseller.hfreseller.data.model.premiumplan.PremiumCheckOut
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlan
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanRequest
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyRequest
import com.socialseller.hfreseller.data.model.premiumplan.PremiumPlanVerifyResponse
import com.socialseller.hfreseller.data.model.product.ProductResponse
import com.socialseller.hfreseller.data.model.searchproduct.ProductResponsess
import com.socialseller.hfreseller.data.model.product.ProductResponses
import com.socialseller.hfreseller.data.model.productdetails.apiproductdetails.ProductDetailResponse
import com.socialseller.hfreseller.data.model.profile.AddMoneyRequest
import com.socialseller.hfreseller.data.model.profile.AddMoneyResponse
import com.socialseller.hfreseller.data.model.profile.BankDetailsResponse
import com.socialseller.hfreseller.data.model.profile.BankTransferRequest
import com.socialseller.hfreseller.data.model.profile.BankTransferResponse
import com.socialseller.hfreseller.data.model.profile.FileUploadResponse
import com.socialseller.hfreseller.data.model.profile.UPITransferRequest
import com.socialseller.hfreseller.data.model.reseller.ResellerDataResponse
import com.socialseller.hfreseller.data.model.resellerproduct.ResellerProductResponse
import com.socialseller.hfreseller.data.model.review.CreateReviewRequest
import com.socialseller.hfreseller.data.model.review.CreateReviewResponse
import com.socialseller.hfreseller.data.model.review.ProductReviewResponse
import com.socialseller.hfreseller.data.model.services.ServicesResponse
import com.socialseller.hfreseller.data.model.shorts.ShortsResponse
import com.socialseller.hfreseller.data.model.subcategory.SubcategoryResponse
import com.socialseller.hfreseller.data.model.user.UpdateUserRequest
import com.socialseller.hfreseller.data.model.wishlist.SelectedProductsRequest
import com.socialseller.hfreseller.data.viewmodel.reseller.JoinReseller
import com.socialseller.hfreseller.data.viewmodel.reseller.ResellerId
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("users/send-otp")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<SendOtpResponse>

    @POST("users/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<VerifyOtpResponse>

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id") id: String,
        @Body data: UpdateUserRequest
    ): Response<UpdateUserRequest>

    @POST("users")
    suspend fun register(@Body registerRequest: RegisterRequest): Response<RegisterResponse>

    @GET("banners")
    suspend fun getBanners(): Response<BannerResponse>

    @GET("categories")
    suspend fun getCategories(): Response<CategoryResponse>

    @GET("collections")
    suspend fun getCollections(): Response<CollectionResponse>

    @GET("products/{id}/trending")
    suspend fun trendingProduct(
        @Path("id") id: Int
    ): Response<ProductResponse>

    @GET("products/{productNumber}/random?description=false")
    suspend fun randomProducts(
        @Path("productNumber") productNumber: Int
    ): Response<ProductResponse>

    @GET("resellers/{id}/products")
    suspend fun getResellerProducts(
        @Path("id") id: String,
    ): Response<ResellerProductResponse>

    @GET("categories/{categoryId}/products")
    suspend fun categoryProducts(
        @Path("categoryId") categoryId: Int
    ): Response<ProductResponses>


    @GET("sub-categories/{subcategoryId}/products")
    suspend fun subcategoryProducts(
        @Path("subcategoryId") subcategoryId: Int
    ): Response<SubcategoryResponse>


    @GET("products/{productId}")
    suspend fun productDetails(
        @Path("productId") productId: Int,
        @Query("resellerId") rid: Int

    ): Response<ProductDetailResponse>

    @POST("products/wish-lists")
    suspend fun getWishListProduct(@Body request: SelectedProductsRequest): Response<ProductResponse>

    @POST("cart/add")
    suspend fun addToCart(@Body request: AddToCartRequest): Response<AddToCartResponse>

    @DELETE("cart/remove/{variantId}")
    suspend fun removeFromCart(@Path("variantId") variantId: Int): Response<AddToCartResponse>

    @DELETE("cart/empty")
    suspend fun emptyCart(): Response<AddToCartResponse>


    @GET("address/user-address")
    suspend fun getUserAddress(): Response<UserAddressResponse>

    @POST("address")
    suspend fun addUserAddress(@Body request: AddAddressRequest): Response<AddAddressResponse>

    @DELETE("address/{addressId}")
    suspend fun deleteUserAddressById(
        @Path("addressId") addressId: Int
    ): Response<AddAddressResponse>

    @POST("orders/checkout/razorpay")
    suspend fun placeOrder(@Body orderRequest: OrderRequest): Response<OrderResponse>

    @GET("orders")
    suspend fun getMyOrders(
        @Query("status") orderStatus: String? = null
    ): Response<MyOrderResponse>

    @GET("orders/{orderId}")
    suspend fun getOrderDetails(
        @Path("orderId") orderId: Int
    ): Response<OrderProductDetailsResponse>

    @GET("stories")
    suspend fun getStories(): Response<ShortsResponse>

    @GET("plans?active=true")
    suspend fun getPlans(): Response<PremiumPlan>

    @POST("subscriptions/checkout")
    suspend fun planCheckOut(@Body premiumPlanRequest: PremiumPlanRequest): Response<PremiumCheckOut>

    @POST("subscriptions/verify")
    suspend fun planVerify(@Body premiumPlanVerifyRequest: PremiumPlanVerifyRequest): Response<PremiumPlanVerifyResponse>

    @GET("tutorial")
    suspend fun getTutorial(): Response<VideoResponse>

    @GET("search/products")
    suspend fun searchProducts(
        @Query("pagination[page]") page: Int,
        @Query("pagination[pageSize]") pageSize: Int,
        @Query("qs") query: String
    ): Response<ProductResponsess>

    @GET("admin/bank-details")
    suspend fun getBankDetails(): Response<BankDetailsResponse>

    @POST("withdrawal-request")
    suspend fun requestWithdrawalUpi(@Body request: UPITransferRequest): Response<BankTransferResponse>

    @POST("withdrawal-request")
    suspend fun requestWithdrawalBank(@Body request: BankTransferRequest): Response<BankTransferResponse>

    @Multipart
    @POST("uploads")
    suspend fun uploadFile(
        @Part file: MultipartBody.Part
    ): Response<List<FileUploadResponse>>

    @POST("add-money-request")
    suspend fun addMoney(@Body request: AddMoneyRequest): Response<AddMoneyResponse>

    @GET("global-brands")
    suspend fun globalBrand(): Response<FactoryData>

    @GET("services")
    suspend fun getAllServices(): Response<ServicesResponse>

    @GET("product-reviews/products/{productId}")
    suspend fun getRatingAndReview(
        @Path("productId") productId: Int,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): Response<ProductReviewResponse>

    @POST("product-reviews")
    suspend fun addReview(@Body request: CreateReviewRequest): Response<CreateReviewResponse>

    // For Reseller validation -
    @GET("resellers/{id}")
    suspend fun getResellerWithUid(
        @Path("id") id: String,
    ): Response<ResellerDataResponse>

    @POST("users/join-reseller")
    suspend fun joinResellerData(
        @Body body: ResellerId,
    ): Response<JoinReseller>

    @GET("users/me")
    suspend fun aboutMe(): Response<AboutMeResponse>

    @POST("resellers/checkproducts")
    suspend fun checkProduct(@Body checkProductRequest: CheckProductRequest): Response<CheckProductResponse>

    @POST("Booking/book")
    suspend fun bookProduct(
        @Body request: BookingRequest
    ): Response<BookingResponse>

    @POST("orders/checkout/razorpay")
    suspend fun payOnline(
        @Body buyRequestRazorPay: BuyRequestRazorPay
    ): Response<BuyResponseRazorPay>

    @GET("globals")
    suspend fun getGlobalData(): Response<GlobalDataResponse>

    @POST("orders/verify/razorpay")
    suspend fun buyOrderVerify(
        @Body request: PremiumPlanVerifyRequest
    ): Response<PremiumPlanVerifyResponse>

    @POST("orders/checkout/wallet")
    suspend fun buyViaWallet(@Body buyRequestRazorPay: BuyRequestRazorPay): Response<BuyResponseRazorPay>

//    @POST("withdrawal-request")
//    suspend fun withMoneyFromWallet(@Body withdrawMoneyFromWallet: WithdrawMoneyFromWallet): Response<String>


}
