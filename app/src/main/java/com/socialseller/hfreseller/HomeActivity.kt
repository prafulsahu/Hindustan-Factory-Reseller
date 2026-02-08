package com.socialseller.hfreseller

import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import com.socialseller.hfreseller.data.viewmodel.cart.CartViewModel
import com.socialseller.hfreseller.databinding.ActivityHomeBinding
import com.socialseller.hfreseller.ui.buyproduct.BuyProductFragment
import com.socialseller.hfreseller.ui.profile.ProfileFragment
import com.socialseller.hfreseller.utility.NetworkUtils
import com.socialseller.hfreseller.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.jvm.java

@AndroidEntryPoint
class HomeActivity : AppCompatActivity(), PaymentResultWithDataListener {

    lateinit var binding: ActivityHomeBinding
    private lateinit var navController: NavController

    // Use Hilt to inject the same ViewModel
    private lateinit var cartViewModel: CartViewModel
    @Inject
    lateinit var preferenceManager: PreferenceManager

    private var backPressedTime: Long = 0
    private val backPressInterval = 2000 // 2 seconds
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLink(intent)
        Log.d("HomeActivity one", "handleDeepLink 1: invocked")
        Toast.makeText(this, "invocked", Toast.LENGTH_SHORT).show()

    }
    private fun handleDeepLink(intent: Intent?) {
        val data = intent?.data
        Log.d("HomeActivity one", "handleDeepLink 2:  $data")
        Log.d("HomeActivity one", "handleDeepLink 2:  invocked")
//        Toast.makeText(this, "invocked", Toast.LENGTH_SHORT).show()

        if (data != null) {
            val pid = data.getQueryParameter("pid")
            Log.d("HomeActivity one", "PID: $pid")

            if (!pid.isNullOrEmpty()) {
                openProductDetails(pid)
            }
        }
    }

    private fun openProductDetails(pid: String) {
        val bundle = Bundle().apply {
            putInt("productId", pid.toInt())
        }
        navController.navigate(R.id.productDetailsFragment, bundle)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
        preferenceManager = PreferenceManager(this)
        if (preferenceManager.resellerId == null){
            startActivity(Intent(this, NoResellerActivity::class.java))
            finish()
        }

        // ✅ Get same ViewModel instance tied to Activity scope
        cartViewModel = ViewModelProvider(this)[CartViewModel::class.java]

        // ✅ Setup NavController with BottomNav
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
        //cartFragment

        binding.bottomNavigation.apply {
            setupWithNavController(navController)

            // ✅ Prevent fragment reload on reselection
            setOnItemReselectedListener { /* no-op */ }
        }

        val bottomNavigation = binding.bottomNavigation
        val badge = bottomNavigation.getOrCreateBadge(R.id.cartFragment)
        badge.isVisible = true


        lifecycleScope.launchWhenStarted {
            cartViewModel.cartItems.collect { items ->
                val count = items.size
                if (count > 0) {
                    badge.isVisible = true
                    badge.number = count
                } else {
                    badge.clearNumber()
                    badge.isVisible = false
                }
            }
        }
        noInternet()
        handleDeepLink(intent)

        // ✅ Back press handling
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                handleCustomBackPress()
            }
        })

        val hiddenFragment = setOf(
            R.id.searchFragment,
            R.id.servicesFragment,
            R.id.categoryProductFragment,
            R.id.productDetailsFragment,
            R.id.addressFragment,
            R.id.myOrderFragment,
            R.id.orderProductDetailsFragment,
            R.id.coursesFragment,
            R.id.wishListFragment,
            R.id.savedAddressFragment,
            R.id.helpAndSupportFragment,
            R.id.noInternetFragment,
            R.id.profileInfoFragment,
            R.id.buyProductFragment
        )
        navController.addOnDestinationChangedListener { _, destination, _ ->

            val shouldHide = destination.id in hiddenFragment
            binding.bottomNavigation.visibility = if (shouldHide) View.GONE else View.VISIBLE
        }


    }

    private val backPressFragments = setOf(
        R.id.searchFragment,
        R.id.servicesFragment,
        R.id.categoryProductFragment,
        R.id.productDetailsFragment,
        R.id.addressFragment,
        R.id.myOrderFragment,
        R.id.orderProductDetailsFragment,
        R.id.coursesFragment,
        R.id.wishListFragment,
        R.id.savedAddressFragment,
        R.id.helpAndSupportFragment,
        R.id.noInternetFragment,
        R.id.buyProductFragment
    )
    private fun handleCustomBackPress(){
        val currentDest = navController.currentDestination?.id ?: return

        when{
            // Case 1: If we are on one of the special fragments → just navigate up
            currentDest in backPressFragments -> {
                navController.navigateUp()
            }

            // Case 2: If not on home → switch to home tab
            currentDest != R.id.homeFragment -> {
                binding.bottomNavigation.selectedItemId = R.id.homeFragment
            }

            // Case 3: Already on home → double press to exit
            else -> {
                if (backPressedTime + backPressInterval > System.currentTimeMillis()) {
                    finish() // Exit app
                } else {
                    Toast.makeText(this, "Press back again to exit", Toast.LENGTH_SHORT).show()
                }
                backPressedTime = System.currentTimeMillis()
            }
        }

    }

    private fun noInternet() {
        // ✅ Check at startup
        if (!NetworkUtils.isNetworkAvailable(this)) {
            navController.navigate(
                R.id.noInternetFragment,
                null,
                NavOptions.Builder()
                    .setPopUpTo(navController.graph.startDestinationId, true)
                    .build()
            )
            binding.bottomNavigation.visibility = View.GONE
        }

        // ✅ Listen for network changes
        val connectivityManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        connectivityManager.registerDefaultNetworkCallback(object :
            ConnectivityManager.NetworkCallback() {

            override fun onAvailable(network: Network) {
                runOnUiThread {
                    if (navController.currentDestination?.id == R.id.noInternetFragment) {
                        navController.navigate(R.id.homeFragment) // go back to last fragment
                        binding.bottomNavigation.visibility = View.VISIBLE
                    }
                }
            }

            override fun onLost(network: Network) {
                runOnUiThread {
                    if (navController.currentDestination?.id != R.id.noInternetFragment) {
                        navController.navigate(
                            R.id.noInternetFragment,
                            null,
                            NavOptions.Builder()
                                .setPopUpTo(navController.graph.startDestinationId, true)
                                .build()
                        )
                        binding.bottomNavigation.visibility = View.GONE
                    }
                }
            }
        })
    }

    // Extension functions to show/hide BottomNavigation
    private fun com.google.android.material.bottomnavigation.BottomNavigationView.show() {
        this.animate().translationY(0f).setDuration(200)
    }

    private fun com.google.android.material.bottomnavigation.BottomNavigationView.hide() {
        this.animate().translationY(this.height.toFloat()).setDuration(200)
    }

    override fun onPaymentSuccess(p0: String?, p1: PaymentData?) {
        // Delegate to fragment if needed
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
        val fragment = navHost?.childFragmentManager?.primaryNavigationFragment
        when (fragment) {
            is ProfileFragment -> fragment.onPaymentSuccess(p0, p1)
            is BuyProductFragment -> fragment.onPaymentSuccess(p0, p1)
        }
    }

    override fun onPaymentError(p0: Int, p1: String?, p2: PaymentData?) {
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
        val fragment = navHost?.childFragmentManager?.primaryNavigationFragment
        when (fragment) {
            is ProfileFragment -> fragment.onPaymentError(p0, p1, p2)
            is BuyProductFragment -> fragment.onPaymentError(p0, p1, p2)
        }
    }


}