package com.socialseller.hfreseller

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.socialseller.hfreseller.data.viewmodel.reseller.ResellerId
import com.socialseller.hfreseller.data.viewmodel.reseller.ResellerViewModel
import com.socialseller.hfreseller.databinding.ActivityResellerBinding
import com.socialseller.hfreseller.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ResellerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResellerBinding

    @Inject
    lateinit var preferenceManager: PreferenceManager

    private val resellerViewModel: ResellerViewModel by viewModels()
    var rid: String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityResellerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        preferenceManager = PreferenceManager(this)

        if (!preferenceManager.isLoggedIn){
            Toast.makeText(this, "Please login first before joining with reseller!!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }


        val data = intent?.data
        rid = data?.getQueryParameter("rid")



        if (!rid.isNullOrEmpty()) {

            if (preferenceManager.uuid == rid){
                startActivity(Intent(this, MainActivity::class.java))
                Toast.makeText(this, "Your are already registered with reseller!!", Toast.LENGTH_SHORT).show()
                finish()
            }

            Log.d("Banner images", "onCreate: rid $rid")

            resellerViewModel.getResellerWithUid(rid!!)
            observeResellerDetails()

        } else {
            Log.d("DeepLink", "RID missing")
        }



        binding.cancel.setOnClickListener {
            finish()
        }

        binding.close.setOnClickListener {
            finish()
        }

        binding.register.setOnClickListener {
            joinReseller()
        }



    }

    private fun joinReseller() {
        Log.d("Banner images", "joinReseller: ${rid}")
        resellerViewModel.joinResellerData(ResellerId(
            reseller_id = rid?.toIntOrNull() ?: 0
        ))

        lifecycleScope.launch {
            resellerViewModel.joinResellerData.collect { event ->
                event.getContentIfNotHandled()?.let { state ->
                    when{
                        state.isLoading -> {
                            binding.resellerData.visibility = View.GONE
                            binding.progressbar.visibility = View.VISIBLE

                        }
                        state.data != null ->{
                            val data = state.data.message
                            Toast.makeText(this@ResellerActivity, data, Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@ResellerActivity, MainActivity::class.java))
                            finish()

                        }
                        state.error != null -> {
                            Toast.makeText(this@ResellerActivity, "First login then join using link!!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

            }
        }
    }



    private fun observeResellerDetails() {

       lifecycleScope.launch {

           resellerViewModel.resellerData.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when{
                            state.isLoading -> {
                                binding.progressbar.visibility = View.VISIBLE

                            }
                            state.data != null ->{
                                binding.progressbar.visibility = View.GONE
                                binding.resellerData.visibility = View.VISIBLE
                                binding.text.text = "Do you want to register with ${state.data.data.name} (Reseller) ${state.data.data.id}"
                                rid = state.data.data.id.toString()
                                preferenceManager.resellerId = rid


                            }
                            state.error != null -> {
                                binding.progressbar.visibility = View.VISIBLE
                                binding.resellerData.visibility = View.GONE
                                Toast.makeText(this@ResellerActivity, "Something is wrong!!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
        }
    }
}