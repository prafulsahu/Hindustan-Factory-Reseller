package com.socialseller.hfreseller.ui.bottommodelsheet

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.socialseller.hfreseller.adapter.review.SelectedImageAdapter
import com.socialseller.hfreseller.data.model.review.CreateReviewRequest
import com.socialseller.hfreseller.data.viewmodel.profile.ProfileViewModel
import com.socialseller.hfreseller.data.viewmodel.review.ProductReviewViewModel
import com.socialseller.hfreseller.databinding.BottomsheetAddReviewBinding
import com.socialseller.hfreseller.utility.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class AddReviewBottomSheet(
    private val productId: Int
) : BottomSheetDialogFragment() {

    private var _binding: BottomsheetAddReviewBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels() // you already have file upload + addReview
    private val productViewModel: ProductReviewViewModel by viewModels() // you already have file upload + addReview
    private val imageUris = mutableListOf<Uri>()
    private val uploadedIds = mutableListOf<Int>()

    @Inject
    lateinit var preferenceManager: PreferenceManager
    private lateinit var adapter: SelectedImageAdapter

    private val pickImages =
        registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
            uris?.let {
                imageUris.addAll(it)
                adapter.submitList(imageUris.toList())
                uploadImages()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomsheetAddReviewBinding.inflate(inflater, container, false)
        preferenceManager = PreferenceManager(requireContext())
        setupRecycler()
        setupListeners()
        observeViewModel()
        return binding.root
    }

    private fun setupRecycler() {
        adapter = SelectedImageAdapter()
        binding.rvImages.adapter = adapter
        binding.rvImages.layoutManager =
            LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
    }

    private fun setupListeners() {
        binding.btnAddImage.setOnClickListener {
            pickImages.launch("image/*")
        }

        binding.btnSubmit.setOnClickListener {
            submitReview()
        }
    }

    private fun uploadImages() {
        imageUris.forEach { uri ->
            val file = uriToFile(uri, requireContext())
            viewModel.fileUpload(file)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launchWhenStarted {
            viewModel.fileUpload.collect { event ->
                event.getContentIfNotHandled()?.let { state ->
                    if (state.isLoading) {
                        Toast.makeText(requireContext(), "Uploading...", Toast.LENGTH_SHORT).show()
                    } else if (state.data != null) {
                        val ids = state.data.map { it.id }
                        uploadedIds.addAll(ids)
                    } else if (state.error != null) {
                        Toast.makeText(requireContext(), state.error, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        lifecycleScope.launchWhenStarted {
            productViewModel.addReview.collect { event ->
                event.getContentIfNotHandled()?.let { state ->
                    if (state.isLoading) {
                        Toast.makeText(requireContext(), "Submitting...", Toast.LENGTH_SHORT).show()
                    } else if (state.data != null) {
                        Toast.makeText(
                            requireContext(),
                            "Review added successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                        dismiss()
                    } else if (state.error != null) {
                        Toast.makeText(requireContext(), state.error, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun submitReview() {
        val rating = binding.ratingBar.rating.toInt()
        val title = binding.etTitle.text.toString()
        val review = binding.etReview.text.toString()
        val name = preferenceManager.name ?: "Anonymous"
        val createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        val request = CreateReviewRequest(
            rating = rating,
            review = review,
            title = title,
            name = name,
            createdAt = createdAt,
            gallery = uploadedIds,
            ProductId = productId
        )

        productViewModel.addReview(request)
    }

    private fun uriToFile(uri: Uri, context: Context): File {
        val inputStream = context.contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
        tempFile.outputStream().use { outputStream ->
            inputStream?.copyTo(outputStream)
        }
        return tempFile
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}