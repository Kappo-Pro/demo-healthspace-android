package com.vitalflow.app.ui.home.omnirom.intro

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.databinding.ItemSampleVideosBinding

class SampleVideosAdapter(
    private val items: List<OmniRomExerciseResponse.Exercise>,
    private val onItemClick: (OmniRomExerciseResponse.Exercise) -> Unit
) : RecyclerView.Adapter<SampleVideosAdapter.SampleVideosViewHolder>() {
    val TAG = "Samplevideo adapter"
    private var currentlyPlayingPlayer: androidx.media3.exoplayer.ExoPlayer? = null // Track the currently playing player
    private var currentlyPlayingPosition: Int = -1 // Track the currently playing position

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SampleVideosViewHolder {
        val binding = ItemSampleVideosBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SampleVideosViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SampleVideosViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount(): Int = items.size

    inner class SampleVideosViewHolder(
        private val binding: ItemSampleVideosBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var player: androidx.media3.exoplayer.ExoPlayer? = null

        fun bind(item: OmniRomExerciseResponse.Exercise, position: Int) {
            binding.apply {
                data = item

                val videoUrl = getVideoUrl(item)
                val context = binding.root.context

                if (!item.image?.url.isNullOrEmpty()) {
                    Glide.with(context).load(item.image?.url).into(ivScreenshot)
                } else if (!videoUrl.isNullOrEmpty()) {
                    Glide.with(context).asBitmap().load(videoUrl).frame(1000000).into(ivScreenshot)
                }

                if (item.isClicked == true) {
                    clDetails.visibility = View.VISIBLE
                    clList.visibility = View.GONE

                    if (!videoUrl.isNullOrEmpty()) {
                        initializePlayer(videoUrl)
                        videoView.visibility = View.VISIBLE
                        videoLoader.visibility = View.VISIBLE
                        ivScreenshot.visibility = View.GONE
                        videoOverlay.visibility = View.GONE
                    }
                } else {
                    clDetails.visibility = View.GONE
                    clList.visibility = View.VISIBLE

                    releasePlayer()
                    videoView.visibility = View.GONE
                    videoLoader.visibility = View.GONE
                    ivScreenshot.visibility = View.VISIBLE
                }

                // Click listener
                root.setOnClickListener {
                    val previousPosition = currentlyPlayingPosition

                    if (previousPosition != -1 && previousPosition != adapterPosition) {
                        items[previousPosition].isClicked = false
                        notifyItemChanged(previousPosition)
                    }

                    // Toggle the clicked state of the current item
                    item.isClicked = !item.isClicked!!

                    // Update current playing position
                    currentlyPlayingPosition = if (item.isClicked == true) adapterPosition else -1

                    // Callback
                    onItemClick(item)

                // Notify current item changed
                    notifyItemChanged(adapterPosition)
                }

                ivReplay.setOnClickListener {
                    binding.videoOverlay.visibility = View.GONE
                    binding.videoView.visibility = View.VISIBLE

                    player?.seekTo(0)
                    player?.play()
                }
                executePendingBindings()
            }
        }



        @OptIn(UnstableApi::class)
        private fun initializePlayer(url: String) {
            val context = binding.videoView.context

            val trackSelector = DefaultTrackSelector(context).apply {
                setParameters(buildUponParameters().setMaxVideoSizeSd())
            }
            player = ExoPlayer.Builder(context)
                .setTrackSelector(trackSelector)
                .build()

            currentlyPlayingPlayer = player
            binding.videoView.player = player
            binding.videoView.useController = false

            val mediaItem = MediaItem.fromUri(url)
            player?.apply {
                setMediaItem(mediaItem)
                prepare()
                playWhenReady = true
                repeatMode = Player.REPEAT_MODE_OFF
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        when (state) {
                            Player.STATE_READY -> binding.videoLoader.visibility = View.GONE
                            Player.STATE_BUFFERING -> binding.videoLoader.visibility = View.VISIBLE
                            Player.STATE_ENDED, Player.STATE_IDLE -> {
                                binding.videoLoader.visibility = View.GONE
                                binding.ivScreenshot.visibility = View.VISIBLE
                                binding.videoView.visibility = View.GONE
                                binding.videoOverlay.visibility = View.VISIBLE
                            }
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        Log.e("PlayerError", error.message ?: "Unknown")
                        binding.videoLoader.visibility = View.GONE
                        binding.ivScreenshot.visibility = View.VISIBLE
                        binding.videoView.visibility = View.GONE
                        binding.videoOverlay.visibility = View.VISIBLE
                        //binding.videoView.visibility = View.GONE
                    }
                })
            }
        }


        private fun getVideoUrl(item: OmniRomExerciseResponse.Exercise): String? {
            return when (val video = item.video) {
                is String -> item.video.toString()
                is Map<*, *> -> video["url"] as? String
                is OmniRomExerciseResponse.Video -> video.url
                else -> null
            }
        }


        private fun updatePlayerState(url: String, isPlaying: Boolean) {
            if (player != null) {
                if (isPlaying) {
//                    binding.videoLoader.visibility = View.VISIBLE
//                    binding.videoView.visibility = View.VISIBLE
//                    binding.ivScreenshot.visibility = View.GONE
                    player?.play()
                } else {
//                    binding.videoLoader.visibility = View.GONE
//                    binding.videoView.visibility = View.GONE
//                    binding.ivScreenshot.visibility = View.VISIBLE
                    player?.pause()
                }
            }
        }

        fun releasePlayer() {
            player?.release()
            player = null
        }
    }

    override fun onViewRecycled(holder: SampleVideosViewHolder) {
        super.onViewRecycled(holder)
        holder.releasePlayer()
    }

    private fun stopCurrentlyPlayingVideo(): Int {
        currentlyPlayingPlayer?.pause()
        currentlyPlayingPlayer?.release()
        currentlyPlayingPlayer = null

        val previousPosition = currentlyPlayingPosition
        if (previousPosition != -1) {
            items[previousPosition].isClicked = false
            currentlyPlayingPosition = -1
        }
        return previousPosition
    }


}
