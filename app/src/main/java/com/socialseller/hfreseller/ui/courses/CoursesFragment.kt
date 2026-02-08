package com.socialseller.hfreseller.ui.courses

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.socialseller.hfreseller.adapter.courses.VideoAdapter
import com.socialseller.hfreseller.data.model.courses.VideoItem
import com.socialseller.hfreseller.data.viewmodel.profile.ProfileViewModel
import com.socialseller.hfreseller.databinding.FragmentCoursesBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CoursesFragment : Fragment() {

    private var _binding: FragmentCoursesBinding? = null
    private val binding get() = _binding!!

    private val profileViewModel: ProfileViewModel by viewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentCoursesBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        profileViewModel.getTutorial()
        observeTutorial()


        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }

    }

    private fun observeTutorial() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                profileViewModel.tutorial.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when{
                            state.isLoading -> {

                            }
                            state.data != null -> {
                                val data = state.data.data
                                val sampleVideos = data.map { item ->
                                    VideoItem(
                                        title = item.name,
                                        description = item.description,
                                        thumbnailUrl = item.thumbnail.url,
                                        videoUrl = item.video_url
                                    )
                                }
                                binding.recyclerVideos.layoutManager = LinearLayoutManager(requireContext())
                                binding.recyclerVideos.adapter = VideoAdapter(requireContext(), sampleVideos)

                            }
                            state.error != null -> {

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