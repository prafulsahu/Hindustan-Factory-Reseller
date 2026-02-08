package com.socialseller.hfreseller.ui.profile

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.data.model.user.UpdateUserRequest
import com.socialseller.hfreseller.data.viewmodel.profile.ProfileViewModel
import com.socialseller.hfreseller.databinding.FragmentProfileInfoBinding
import com.socialseller.hfreseller.utility.PreferenceManager
import com.socialseller.hfreseller.utility.ProgressDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class ProfileInfoFragment : Fragment() {

    private var _binding: FragmentProfileInfoBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var preferenceManager: PreferenceManager

    lateinit var progressDialog: ProgressDialog

    private val viewModel: ProfileViewModel by viewModels()


    private var imageUri: Uri? = null
    private var imageId: Int? = null

    private val pickImages =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uris ->
            uris?.let {
                imageUri = it
                uploadImage(it)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentProfileInfoBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        preferenceManager = PreferenceManager(requireContext())
        progressDialog = ProgressDialog(requireContext())

        binding.editImageBtn.setOnClickListener {
            pickImages.launch("image/*")
        }
        observeViewModel()

        updateUserObserve()

        binding.apply {
            nameET.setText(preferenceManager.name)
            emailET.setText(preferenceManager.email)
            phoneET.setText(preferenceManager.mobileNumber)
            backButton.setOnClickListener {
                findNavController().navigateUp()
            }
        }

        Glide.with(requireContext())
            .load(preferenceManager.avatar)
            .placeholder(R.drawable.dummy_image)
            .error(R.drawable.dummy_image)
            .into(binding.userAvatar)

        // ✅ Submit click
        binding.submitBtn.setOnClickListener {
            if (validateFields()) {
                val userId = preferenceManager.userId.toString()
                val request = UpdateUserRequest(
                    name = binding.nameET.text.toString().trim(),
                    email = binding.emailET.text.toString().trim(),
                    phone = binding.phoneET.text.toString().trim(),
                    AvatarId = imageId
                )

                viewModel.updateUser(userId, request)
            }
        }


    }

    private fun updateUserObserve() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.updateUser.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when{
                            state.isLoading -> {
                                progressDialog.show()
                            }
                            state.data != null -> {
                                progressDialog.dismiss()
                                Toast.makeText(requireContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show()
                                findNavController().navigateUp()
                            }
                            state.error != null -> {
                                progressDialog.dismiss()
                                Toast.makeText(requireContext(), "Something error in server!!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }

    // ✅ Validate user input before submitting
    private fun validateFields(): Boolean {
        val name = binding.nameET.text.toString().trim()
        val email = binding.emailET.text.toString().trim()
        val phone = binding.phoneET.text.toString().trim()

        return when {
            name.isEmpty() -> {
                binding.nameET.error = "Please enter name"
                false
            }

            email.isEmpty() -> {
                binding.emailET.error = "Please enter email"
                false
            }

            phone.isEmpty() -> {
                binding.phoneET.error = "Please enter phone number"
                false
            }

            imageId == null -> {
                Toast.makeText(
                    requireContext(),
                    "Please upload your profile image",
                    Toast.LENGTH_SHORT
                ).show()
                false
            }

            else -> true
        }
    }


    // ✅ Upload single image
    private fun uploadImage(uri: Uri) {
        val file = uriToFile(uri, requireContext())
        viewModel.fileUpload(file)
    }

    private fun uriToFile(uri: Uri, context: Context): File {
        val inputStream = context.contentResolver.openInputStream(uri)
        val tempFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
        tempFile.outputStream().use { outputStream ->
            inputStream?.copyTo(outputStream)
        }
        return tempFile
    }

    private fun observeViewModel() {
        lifecycleScope.launchWhenStarted {
            viewModel.fileUpload.collect { event ->
                event.getContentIfNotHandled()?.let { state ->
                    if (state.isLoading) {
                        progressDialog.show()
                    } else if (state.data != null) {
                        progressDialog.dismiss()
                        val ids = state.data.firstOrNull()?.id
                        preferenceManager.avatar = state.data.firstOrNull()?.url
                        imageId = ids
                        Toast.makeText(
                            requireContext(),
                            "Image uploaded successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (state.error != null) {
                        progressDialog.dismiss()
                        Toast.makeText(
                            requireContext(),
                            "Upload failed: ${state.error}",
                            Toast.LENGTH_SHORT
                        ).show()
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