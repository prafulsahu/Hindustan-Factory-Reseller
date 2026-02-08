package com.socialseller.hfreseller.utility

import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import com.socialseller.hfreseller.R

object ToastUtil {
    fun showFancyToast(context: Context, text: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            val inflater = LayoutInflater.from(context)
            val layout = inflater.inflate(R.layout.toast_success, null)

            val messageText = layout.findViewById<TextView>(R.id.message)
            messageText.text = text

            Toast(context).apply {
                duration = Toast.LENGTH_SHORT
                view = layout
                show()
            }
        }else{
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
        }

    }

    fun showWarningToast(context: Context, text: String) {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            val inflater = LayoutInflater.from(context)
            val layout = inflater.inflate(R.layout.toast_warning, null)

            val messageText = layout.findViewById<TextView>(R.id.message)
            messageText.text = text

            Toast(context).apply {
                duration = Toast.LENGTH_SHORT
                view = layout
                show()
            }
        }else{
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
        }


    }
}