package com.vitalflow.app.ui.home.omnirom.rom_menu

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.fragment.app.viewModels
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer

import com.vitalflow.app.R
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.databinding.TutorialFragmentBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TutorialFragment() : BaseFragment<TutorialFragmentBinding,TutorialViewModel>() {
    override val viewModel: TutorialViewModel  by viewModels()

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): TutorialFragmentBinding {
        return TutorialFragmentBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {


    }
    private fun observeViewModel() {

    }

    override fun onActive() {
        super.onActive()
        viewModel.initData()
        with(binding){

            if (viewModel?.videoUrl?.value != null) {
                //  val url = Uri.parse(viewModel?.videoUrl?.value)
                /* binding.videoView.setVideoPath(viewModel?.videoUrl?.value)
                 binding.videoView.start()*/
                playvideo(viewModel?.videoUrl?.value.toString())
            }else {
                Toast.makeText(requireContext(),
                    getString(R.string.can_play_at_this_moment), Toast.LENGTH_SHORT).show()
            }

        }
    }
    private fun playvideo(url: String) {
        if (_binding == null || !isAdded) {
            Log.w(TAG, "onResults: Fragment view destroyed or fragment not added, skipping UI update.")
            return
        }
        val player = ExoPlayer.Builder(requireContext()).build()
        binding.videoView.player = player

        binding.videoView.useController = false
        val mediaItem = MediaItem.fromUri(url)
        player.setMediaItem(mediaItem)
      //  player.playWhenReady = true
        player.prepare()
        player.play()

        (binding.videoView.player as ExoPlayer).addListener(object : Player.Listener {

            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_ENDED -> {
                        Log.d(TAG, "Video playback completed")

                    }
                    Player.STATE_READY -> Log.d(TAG, "Video is ready to play")
                    Player.STATE_BUFFERING -> Log.d(TAG, "Buffering video...")
                    Player.STATE_IDLE -> Log.d(TAG, "Player is idle")
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e("VideoDebug", "Error: ${error.message}")
                if (error.errorCode == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED) {
                    Log.e("VideoDebug", "Trying alternative playback method")
                    playWithSoftwareDecoder(url)

                } else {
                    viewModel.showMessage(getString(R.string.can_t_play_this_video_at_this_moment))
                }
            }
        })

    }

    @OptIn(UnstableApi::class)
    private fun playWithSoftwareDecoder(url: String) {
        if (_binding == null || !isAdded) {
            Log.w(TAG, "onResults: Fragment view destroyed or fragment not added, skipping UI update.")
            return
        }
        val renderersFactory = DefaultRenderersFactory(requireContext())
            .setEnableDecoderFallback(true) // Allows software decoder fallback

        val player = androidx.media3.exoplayer.ExoPlayer.Builder(requireContext(), renderersFactory).build()
        binding.videoView.player = player

        val mediaItem = MediaItem.fromUri(url)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()

        // Add listener for error handling & video completion
        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_READY -> {
                        Log.d("ExoPlayer", "Video is ready to play")
                    }
                    Player.STATE_ENDED -> {
                        Log.d("ExoPlayer", "Video playback completed")

                    }
                    Player.STATE_BUFFERING -> {
                        Log.d("ExoPlayer", "Buffering...")
                    }
                    Player.STATE_IDLE -> {
                        Log.d("ExoPlayer", "Player is idle")
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e("ExoPlayerError", "Playback error: ${error.message}", error)
                viewModel.showMessage("Error playing video: ${error.message}")

            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()

        _binding = null
    }
}
