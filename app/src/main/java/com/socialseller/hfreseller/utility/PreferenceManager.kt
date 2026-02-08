package com.socialseller.hfreseller.utility

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class PreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
){

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_EMAIL = "email"
        private const val KEY_NAME = "name"
        private const val KEY_USER_ID = "userId"
        private const val KEY_MOBILE = "mobileNumber"
        private const val KEY_IS_PREMIUM = "isPremium"
        private const val KEY_AVATAR = "avatar"
        private const val KEY_WALLET_BALANCE = "walletBalance"
        private const val KEY_WISHLIST_IDS = "wishlist_ids"
        private const val KEY_PLAN_ID = "planId"
        private const val RESELLER_ID = "resellerId"
        private const val RESELLER_UUID = "uuid"
    }

    private val prefs = context.getSharedPreferences("hindustan_prefs", Context.MODE_PRIVATE)

    var token : String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) = prefs.edit { putString(KEY_TOKEN, value) }

    var resellerId : String?
        get() = prefs.getString(RESELLER_ID, null)
        set(value) = prefs.edit { putString(RESELLER_ID, value) }
    var uuid : String?
        get() = prefs.getString(RESELLER_UUID, null)
        set(value) = prefs.edit { putString(RESELLER_UUID, value) }

    var email : String?
        get() = prefs.getString(KEY_EMAIL, null)
        set(value) = prefs.edit { putString(KEY_EMAIL, value) }

    var name : String?
        get() = prefs.getString(KEY_NAME, null)
        set(value) = prefs.edit { putString(KEY_NAME, value) }

    var userId : Int
        get() = prefs.getInt(KEY_USER_ID, 0)
        set(value) = prefs.edit { putInt(KEY_USER_ID, value) }

    var mobileNumber : String?
        get() = prefs.getString(KEY_MOBILE, null)
        set(value) = prefs.edit { putString(KEY_MOBILE, value) }

    var isPremium : Boolean
        get() = prefs.getBoolean(KEY_IS_PREMIUM, false)
        set(value) = prefs.edit { putBoolean(KEY_IS_PREMIUM, value) }

    var avatar : String?
        get() = prefs.getString(KEY_AVATAR, null)
        set(value) = prefs.edit { putString(KEY_AVATAR, value) }

    var planId : Int
        get() = prefs.getInt(KEY_PLAN_ID, 0)
        set(value) = prefs.edit { putInt(KEY_PLAN_ID, value) }



    var walletBalance : Int
        get() = prefs.getInt(KEY_WALLET_BALANCE, 0)
        set(value) = prefs.edit { putInt(KEY_WALLET_BALANCE, value) }

    fun logout(){
        prefs.edit { clear() }
    }

    val isLoggedIn: Boolean
        get() = !token.isNullOrEmpty()

    // --------------------------
    // ✅ For Wish List
    // --------------------------

    /** Save a list of Int product IDs to SharedPreferences */
    fun saveWishList(ids: List<Int>) {
        val csv = ids.joinToString(",")  // e.g. "1,2,3,4"
        prefs.edit {
            putString(KEY_WISHLIST_IDS, csv)
        }
    }

    /** Retrieve the wishlist product IDs as a List<Int> */
    fun getWishList(): List<Int> {
        val csv = prefs.getString(KEY_WISHLIST_IDS, null) ?: return emptyList()
        return csv.split(",")
            .filter { it.isNotBlank() }
            .mapNotNull { it.toIntOrNull() }
    }

    /** Add a single product ID to wishlist */
    fun addToWishList(productId: Int) {
        val list = getWishList().toMutableList()
        if (!list.contains(productId)) {
            list.add(productId)
            saveWishList(list)
        }
    }

    /** Remove a product ID from wishlist */
    fun removeFromWishList(productId: Int) {
        val list = getWishList().toMutableList()
        if (list.contains(productId)) {
            list.remove(productId)
            saveWishList(list)
        }
    }

    /** Check if a product is already in wishlist */
    fun isInWishList(productId: Int): Boolean {
        return getWishList().contains(productId)
    }

    /** Clear wishlist */
    fun clearWishList() {
        prefs.edit { remove(KEY_WISHLIST_IDS) }
    }
}