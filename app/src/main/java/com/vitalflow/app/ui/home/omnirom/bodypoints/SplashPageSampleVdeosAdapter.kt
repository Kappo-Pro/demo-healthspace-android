package com.vitalflow.app.ui.home.omnirom.bodypoints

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
import com.vitalflow.app.data.model.response.OmniROMProgramResponse

import com.vitalflow.app.data.model.response.OmniRomExerciseResponse
import com.vitalflow.app.databinding.ItemSplashPageSampleVideosBinding

class SplashPageSampleVdeosAdapter(
    private val items: List<OmniROMProgramResponse.Exercise>?,
    private val onItemClick: (OmniROMProgramResponse.Exercise) -> Unit
) : RecyclerView.Adapter<SplashPageSampleVdeosAdapter.SampleVideosViewHolder>() {
    val TAG = "Samplevideo adapter"
    private var currentlyPlayingPlayer: androidx.media3.exoplayer.ExoPlayer? = null // Track the currently playing player
    private var currentlyPlayingPosition: Int = -1 // Track the currently playing position

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SampleVideosViewHolder {
        val binding = ItemSplashPageSampleVideosBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SampleVideosViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SampleVideosViewHolder, position: Int) {
        items?.get(position)?.let {
            holder.bind(it, position)
        }

    }

    override fun getItemCount(): Int = items?.size ?: 0

    inner class SampleVideosViewHolder(
        private val binding: ItemSplashPageSampleVideosBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var player: androidx.media3.exoplayer.ExoPlayer? = null

        fun bind(item: OmniROMProgramResponse.Exercise, position: Int) {
            binding.apply {
                data = item
                val imageURl = item.OmniRomExerciseId?.image?.formats?.thumbnail?.url ?: item.OmniRomExerciseId?.image?.formats?.large?.url ?:
                item.OmniRomExerciseId?.image?.formats?.medium?.url ?: item.OmniRomExerciseId?.image?.formats?.small?.url
                val videoUrl = getVideoUrl(item.OmniRomExerciseId)
                val context = binding.root.context

                if (!imageURl.isNullOrEmpty()) {
                    Glide.with(context).load(imageURl).into(ivScreenshot)
                }
            else if (!videoUrl.isNullOrEmpty()) {
                    Glide.with(context).asBitmap().load(videoUrl).frame(1000000).into(ivScreenshot)
                }

                Log.d("omniromData","omniromData ${item.OmniRomExerciseId?.image?.formats?.thumbnail?.url}")

              //  Glide.with(context).load(item.OmniRomExerciseId?.image?.formats?.thumbnail?.url).into(ivScreenshot)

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
                        items?.get(previousPosition)?.isClicked = false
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



        private fun getVideoUrl(item: OmniROMProgramResponse.OmniRomExerciseId?): String? {
            return item?.video?.url?.takeIf { it.startsWith("http") }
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
}
