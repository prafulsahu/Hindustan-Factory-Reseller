package com.socialseller.hfreseller.utility

import android.content.Context
import android.view.ContextThemeWrapper
import androidx.annotation.DrawableRes
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.productdetails.apiproductdetails.Product
import com.socialseller.hfreseller.networklayer.NetworkModule
import kotlin.collections.forEach

object MyUtils {

    fun makeShareTexts(data: MutableList<Product>): String {
        var msg = ""
        data.forEach { product ->
            msg += formatData(
                product.id,
                product.name,
                product.variants.map { variant ->
                    ProductVariantShare(variant.name, variant.price!!.toDouble())
                }
            )
        }
        return msg
    }
    data class ProductVariantShare(val name: String, val price: Double)

    private fun formatData(
        id: Int,
        name: String,
        productVariants: List<ProductVariantShare>
    ): String = buildString {
        append("*${name}*")
        appendLine();appendLine()
        if (productVariants.isNotEmpty()) {
            append("*Variants:*")
            appendLine()
            productVariants?.forEach { v ->
                append("    ${v.name} : _₹${v.price}_ only")
                appendLine()
                append("${NetworkModule.BASE_URL}redirect/products?pid=$id")
                appendLine()
                append("________________________________")
                appendLine();appendLine()
            }
        }
    }

    fun showDialog(
        context: Context,
        title: String,
        message: String,
        positiveButtonAction: (() -> Unit)?,
        @DrawableRes icon: Int? = null,
        showCancelButton: Boolean = true,
        positiveButtonText: String = "Confirm",
    ) {
        val themedContext =
            ContextThemeWrapper(context, R.style.ThemeOverlay_MaterialComponents_Dialog)
        MaterialAlertDialogBuilder(themedContext)
            .setTitle(title)
            .also { dialog ->
                icon?.let { icon ->
                    dialog.setIcon(icon)
                }
            }
            .setMessage(message)
            .setCancelable(true)
            .setPositiveButton(positiveButtonText) { d, _ ->
                if (positiveButtonAction != null) {
                    positiveButtonAction()
                }
            }
            .also {
                if (showCancelButton)
                    it.setNegativeButton("Cancel") { d, _ ->

                    }
            }
            .show()
    }
}