package com.socialseller.hfreseller.ui.services

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.hfreseller.adapter.service.ServicesAdapter
import com.socialseller.hfreseller.data.viewmodel.profile.ProfileViewModel
import com.socialseller.hfreseller.databinding.FragmentServicesBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ServicesFragment : Fragment() {

    private var _binding: FragmentServicesBinding? = null
    private val binding get() = _binding!!

    private val profileViewModel: ProfileViewModel by viewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentServicesBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

        profileViewModel.getAllServices()
        observeServices()
    }

    private fun observeServices() {

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.services.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when{
                            state.isLoading -> {
                                binding.shimmerService.visibility = View.VISIBLE
                            }
                            state.data != null -> {

                                binding.shimmerService.visibility = View.GONE
                                val servicesList = state.data.services
                                Log.d("Service Fragment", "observeServices: $servicesList")
                                if (!servicesList.isEmpty()){
                                    val adapter = ServicesAdapter(servicesList) { service ->
                                        // Handle click — e.g., open detail screen
                                        Toast.makeText(
                                            requireContext(),
                                            "Clicked: ${service.name}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    binding.myServices.visibility = View.VISIBLE
                                    binding.myServices.layoutManager = LinearLayoutManager(requireContext())
                                    binding.myServices.adapter = adapter
                                }else{
                                    binding.emptyWishList.visibility = View.VISIBLE
                                }

                            }
                            state.error != null -> {
                                binding.shimmerService.visibility = View.GONE
                                binding.emptyWishList.visibility = View.VISIBLE
                            }
                        }
                    }

                }
            }
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}