package com.socialseller.hfreseller.ui.shorts

import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.ui.PlayerView
import com.socialseller.hfreseller.R
import com.socialseller.hfreseller.adapter.stories.ReelsAdapter
import com.socialseller.hfreseller.data.model.stories.Reel
import com.socialseller.hfreseller.data.viewmodel.stories.StoriesViewModel
import com.socialseller.hfreseller.databinding.FragmentShortsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ShortsFragment : Fragment() {

    private var _binding: FragmentShortsBinding? = null
    private val binding get() = _binding!!

    private val storiesViewModel: StoriesViewModel by viewModels()
    private var exoPlayer: ExoPlayer? = null
    private var currentPlayerView: PlayerView? = null
    private var currentPosition = 0
    private var reelsList: List<Reel> = emptyList()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentShortsBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup status bar
        WindowCompat.setDecorFitsSystemWindows(requireActivity().window, true)
        requireActivity().window.statusBarColor =
            ContextCompat.getColor(requireContext(), R.color.app_color)
        WindowInsetsControllerCompat(requireActivity().window, view)
            .isAppearanceLightStatusBars = false


        exoPlayer = ExoPlayer.Builder(requireContext())
            .build()

        exoPlayer?.volume = 1f // Ensure volume is on
        // RecyclerView
        val layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.recyclerReels.layoutManager =  layoutManager

        // Snap to each video like TikTok
        val snapHelper = PagerSnapHelper()
        snapHelper.attachToRecyclerView(binding.recyclerReels)

        storiesViewModel.getStories()
        observeStories()

//        binding.backButton.setOnClickListener {
//            findNavController().navigateUp()
//        }


        // Detect page changes (vertical swipes)
        binding.recyclerReels.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    val view = snapHelper.findSnapView(layoutManager)
                    val position = layoutManager.getPosition(view!!)
                    if (position != currentPosition) {
                        playReelAt(position)
                    }
                }
            }
        })
    }

    private fun observeStories() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                storiesViewModel.stories.collect { event ->
                    event.getContentIfNotHandled()?.let { state ->
                        when{
                            state.isLoading -> {
                                binding.progressBar.visibility = View.VISIBLE
                            }
                            state.data != null -> {
                                binding.progressBar.visibility = View.GONE
                                val data = state.data.data
                                reelsList = data.map {
                                    Reel(reelUrl = it.VideoUrl, products = it.products)
                                }
                                val navController = findNavController()
                                val adapter = ReelsAdapter(reelsList,navController) { playerView, position ->
                                    // When item binds, attach shared player if it’s the current one
                                    if (position == currentPosition) {
                                        attachPlayerToView(playerView, position)
                                    }
                                }
                                binding.recyclerReels.adapter = adapter

                                // Start playback of first reel
                                if (reelsList.isNotEmpty()) {
                                    binding.recyclerReels.post {
                                        playReelAt(0)
                                    }
                                }

                            }
                            state.error != null -> {
                                binding.progressBar.visibility = View.GONE
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        exoPlayer?.release()
        exoPlayer = null
        _binding = null
    }

    override fun onPause() {
        super.onPause()
        exoPlayer?.pause()
    }

    override fun onResume() {
        super.onResume()
        exoPlayer?.playWhenReady = true
    }

    private fun playReelAt(position: Int) {
        if (reelsList.isEmpty()) return

        val reel = reelsList[position]
        val uri = Uri.parse(reel.reelUrl)

        currentPosition = position
        exoPlayer?.setMediaItem(MediaItem.fromUri(uri))
        exoPlayer?.prepare()
        exoPlayer?.playWhenReady = true

        // Find visible view holder and attach player
        val holder = binding.recyclerReels.findViewHolderForAdapterPosition(position)
        if (holder != null) {
            val playerView = holder.itemView.findViewById<PlayerView>(R.id.playerView)
            attachPlayerToView(playerView, position)
        }
    }

    private fun attachPlayerToView(playerView: PlayerView, position: Int) {
        if (currentPlayerView == playerView) return
        currentPlayerView?.player = null
        playerView.player = exoPlayer
        currentPlayerView = playerView
    }
}