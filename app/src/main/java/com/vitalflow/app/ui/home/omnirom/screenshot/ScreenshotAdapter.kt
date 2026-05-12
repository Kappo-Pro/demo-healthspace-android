import android.graphics.drawable.Drawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.data.model.response.RomPatientResultSum
import com.vitalflow.app.databinding.ItemScreenshotBinding
import javax.inject.Inject

class ScreenshotAdapter @Inject constructor() :
    ListAdapter<RomPatientResultSum, ScreenshotAdapter.ScreenshotViewHolder>(
        object : DiffUtil.ItemCallback<RomPatientResultSum>() {
            override fun areItemsTheSame(oldItem: RomPatientResultSum, newItem: RomPatientResultSum) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: RomPatientResultSum, newItem: RomPatientResultSum) =
                oldItem == newItem
        }
    ) {

    private var onScreenshotClickListener: ((String) -> Unit)? = null
    private var currentDaumSum: DaumSum? = null
    private val exerciseTitleMap = mutableMapOf<String, String>()

    fun setOnScreenshotClickListener(listener: (String) -> Unit) {
        onScreenshotClickListener = listener
    }

    inner class ScreenshotViewHolder(
        private val binding: ItemScreenshotBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RomPatientResultSum) {
            val resultWithTitle = ensureTitlePresent(item)
            binding.romResult = resultWithTitle
            binding.imageLoadingProgressBar.visibility = View.VISIBLE
            binding.ScreenshotImage.setImageDrawable(null)

            binding.apply {
                if (!resultWithTitle.screenshot.isNullOrEmpty()) {
                    Glide.with(ScreenshotImage.context)
                        .load(resultWithTitle.screenshot)
                        .listener(object : RequestListener<Drawable> {
                            override fun onLoadFailed(
                                e: GlideException?,
                                model: Any?,
                                target: Target<Drawable>,
                                isFirstResource: Boolean
                            ): Boolean {
                                imageLoadingProgressBar.visibility = View.GONE
                                return false
                            }

                            override fun onResourceReady(
                                resource: Drawable,
                                model: Any,
                                target: Target<Drawable>,
                                dataSource: DataSource,
                                isFirstResource: Boolean
                            ): Boolean {
                                imageLoadingProgressBar.visibility = View.GONE
                                return false
                            }
                        })
                        .into(ScreenshotImage)

                    ScreenshotImage.setOnClickListener {
                        onScreenshotClickListener?.invoke(resultWithTitle.screenshot!!)
                    }
                } else {
                    imageLoadingProgressBar.visibility = View.GONE
                    ScreenshotImage.setImageResource(R.drawable.placeholder_image)

                }

                exerciseNameText.text = resultWithTitle.title ?: "Untitled Exercise"

                val value = resultWithTitle.results?.firstOrNull()?.value ?: 0
                angleText.text = "$value°"

                executePendingBindings()
            }
        }
    }

    private fun ensureTitlePresent(item: RomPatientResultSum): RomPatientResultSum {
        if (!item.title.isNullOrEmpty()) {
            return item
        }

        val exerciseId = item.results?.firstOrNull()?.romProgramExerciseId
        val mappedTitle = exerciseId?.let { exerciseTitleMap[it] }

        if (!mappedTitle.isNullOrEmpty()) {
            return item.copy(title = mappedTitle)
        }

        currentDaumSum?.romProgram?.exercises?.forEach { exercise ->
            if (item.results?.any { it.romProgramExerciseId == exercise.id } == true) {
                val title = exercise.strapiOmniRomExercise?.name
                if (!title.isNullOrEmpty()) {
                    exerciseId?.let {
                        exerciseTitleMap[it] = title
                    }
                    return item.copy(title = title)
                }
            }
        }

        return item
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScreenshotViewHolder {
        val binding = ItemScreenshotBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ScreenshotViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ScreenshotViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun submitList(list: List<RomPatientResultSum>?) {
        if (list == null) {
            super.submitList(null)
            return
        }
        val processedList = list.map { ensureTitlePresent(it) }
        super.submitList(ArrayList(processedList))
    }

    fun submitData(daumSumList: List<DaumSum>) {
        if (daumSumList.isNotEmpty()) {
            currentDaumSum = daumSumList.firstOrNull()

            currentDaumSum?.let { daumSum ->
                populateExerciseTitleMap(daumSum)

                daumSum.romPatientResults?.forEachIndexed { index, result ->
                    Log.d("ScreenshotAdapter", "Result $index - ID: ${result.id}, Has Screenshot: ${!result.screenshot.isNullOrEmpty()}")
                }
            }

            val romResults = daumSumList.flatMap { it.romPatientResults?.filterNotNull() ?: emptyList() }
            submitList(romResults)
        } else {
            submitList(emptyList())
        }
    }

    private fun populateExerciseTitleMap(daumSum: DaumSum) {
        exerciseTitleMap.clear()
        daumSum.romProgram?.exercises?.forEach { exercise ->
            val exerciseName = exercise.strapiOmniRomExercise?.name
            if (!exerciseName.isNullOrEmpty()) {
                exercise.id?.let { id ->
                    exerciseTitleMap[id] = exerciseName
                }
            }
        }
        daumSum.romPatientResults?.forEach { patientResult ->
            if (!patientResult.title.isNullOrEmpty()) {
                patientResult.results?.forEach { result ->
                    result.romProgramExerciseId?.let { id ->
                        exerciseTitleMap[id] = patientResult.title!!
                    }
                }
            }
        }
    }
}
