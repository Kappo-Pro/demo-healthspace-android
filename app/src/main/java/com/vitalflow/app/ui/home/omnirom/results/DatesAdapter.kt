package com.vitalflow.app.ui.home.omnirom.results

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.databinding.ItemDateBinding
import kotlin.math.abs

class DatesAdapter(private val onDateAction: (DaumSum, ActionType) -> Unit) :
    ListAdapter<DaumSum, DatesAdapter.ViewHolder>(DIFF_CALLBACK) {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDateBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemDateBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var isExpanded = false
        private var actionWidth = 500f
        private var startX = 0f
        private var startY = 0f
        private var isScrolling = false

        private var isSwipeEnabled = true

        private val gestureDetector =
            GestureDetector(binding.root.context, object : GestureDetector.SimpleOnGestureListener() {
                override fun onScroll(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    distanceX: Float,
                    distanceY: Float
                ): Boolean {
                    if (abs(distanceX) > abs(distanceY)) {
                        val currentTranslationX = binding.foregroundContent.translationX
                        val newTranslationX =
                            (currentTranslationX - distanceX).coerceIn(-actionWidth, 0f)
                        binding.foregroundContent.translationX = newTranslationX
                        return true
                    }
                    return false
                }

                override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                    val pos = bindingAdapterPosition
                    if (pos == RecyclerView.NO_POSITION) return true

                    // Close swipe if open
                    if (isExpanded) {
                        closeSwipe()
                        return true
                    }

                    // Otherwise, handle main item click
                        onDateAction(getItem(pos), ActionType.VIEW_CHART)
                    return true
                }
            })

        init {
            setupIconClicks()
            setupSwipeGesture()
        }

        private fun setupIconClicks() {
            // Only trigger actions when swipe is expanded
            val iconClick: (ActionType, () -> Unit) -> Unit = { type, closeAction ->
                binding.root.setOnClickListener(null) // Prevent accidental root click interference
                closeAction()
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION && isExpanded) {
                    onDateAction(getItem(position), type)
                }
            }

            binding.iconEdit.setOnClickListener {
                if (!isExpanded || !isSwipeEnabled) return@setOnClickListener
                onDateAction(getItem(bindingAdapterPosition), ActionType.EDIT_SESSION)
                closeSwipe()
            }

            binding.iconDownload.setOnClickListener {
                if (!isExpanded || !isSwipeEnabled) return@setOnClickListener
                onDateAction(getItem(bindingAdapterPosition), ActionType.DOWNLOAD_PDF)
                closeSwipe()
            }

            binding.iconQr.setOnClickListener {
                if (!isExpanded || !isSwipeEnabled) return@setOnClickListener
                onDateAction(getItem(bindingAdapterPosition), ActionType.SHOW_QR)
                closeSwipe()
            }

            binding.iconEmail.setOnClickListener {
                if (!isExpanded|| !isSwipeEnabled) return@setOnClickListener
                onDateAction(getItem(bindingAdapterPosition), ActionType.SEND_MAIL)
                closeSwipe()
            }
        }

        fun bind(session: DaumSum) {
            binding.session = session
            binding.executePendingBindings()
            binding.foregroundContent.translationX = 0f
            isExpanded = false

            actionWidth = if (session.completed == false) 150f else 450f

            isSwipeEnabled = if (session.completed == false) {
                session.romPatientResults?.isEmpty() != true
            } else {
                true
            }

            binding.root.alpha = if (isSwipeEnabled) 1f else 0.5f
        }

        @SuppressLint("ClickableViewAccessibility")
        private fun setupSwipeGesture() {
            binding.root.setOnTouchListener { view, event ->
                if (!isSwipeEnabled) return@setOnTouchListener false // Disable touch entirely
                gestureDetector.onTouchEvent(event)

                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.x
                        startY = event.y
                        isScrolling = false
                        true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val deltaX = event.x - startX
                        val deltaY = event.y - startY

                        if (!isScrolling && abs(deltaX) > abs(deltaY) && abs(deltaX) > 10) {
                            isScrolling = true
                            view.parent.requestDisallowInterceptTouchEvent(true)
                        }
                        isScrolling
                    }

                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        val currentTranslationX = binding.foregroundContent.translationX
                        if (currentTranslationX < -actionWidth / 2) openSwipe() else closeSwipe()
                        view.parent.requestDisallowInterceptTouchEvent(false)
                        isScrolling = false
                        true
                    }

                    else -> false
                }
            }
        }

        private fun openSwipe() {
            if (!isExpanded) {
                animateTranslationX(binding.foregroundContent.translationX, -actionWidth)
                isExpanded = true
            }
        }

        private fun closeSwipe() {
            if (isExpanded || binding.foregroundContent.translationX != 0f) {
                animateTranslationX(binding.foregroundContent.translationX, 0f)
                isExpanded = false
            }
        }

        private fun animateTranslationX(from: Float, to: Float) {
            ValueAnimator.ofFloat(from, to).apply {
                duration = 200
                addUpdateListener { animation ->
                    binding.foregroundContent.translationX = animation.animatedValue as Float
                }
                start()
            }
        }
    }

    sealed class ActionType {
        data object VIEW_CHART : ActionType()
        data object DOWNLOAD_PDF : ActionType()
        data object SHOW_QR : ActionType()
        data object EDIT_SESSION : ActionType()
        data object SEND_MAIL : ActionType()
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<DaumSum>() {
            override fun areItemsTheSame(oldItem: DaumSum, newItem: DaumSum) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: DaumSum, newItem: DaumSum) = oldItem == newItem
        }
    }
}

