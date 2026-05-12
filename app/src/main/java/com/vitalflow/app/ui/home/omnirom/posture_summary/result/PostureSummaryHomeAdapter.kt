package com.vitalflow.app.ui.home.omnirom.posture_summary.result

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.vitalflow.app.R
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.vitalflow.app.data.model.response.PostureSummaryResponse

data class InfoItem(
    val iconRes: Int,
    val color: Int,
    val title: String,
    val description: String,
    val lowerRange: Int,
    val upperRange: Int
)

val items = listOf(
    InfoItem(
        R.drawable.agile_achiever,
        R.color.color_48FF64,
        "Agile Achiever",
        "You're in top form! You move with ease, flexibility, and full range—perfect for peak performance. There's no limitation to your movement.",
        0,
        1
    ),
    InfoItem(
        R.drawable.balanced_mover,
        R.color.color_27AB60,
        "Balanced Mover",
        "Your posture is generally good, with just a few subtle deviations—often due to modern habits like long sitting or repetitive tasks. You're stable and functional, but there's room to improve your efficiency and comfort.",
        2,
        4
    ),
    InfoItem(
        R.drawable.compensating_contender,
        R.color.color_E5D456,
        "Compensating Contender",
        "Your body is working hard to stay functional, but it's relying on compensation patterns. These can lead to discomfort or fatigue over time.",
        5,
        7
    ),
    InfoItem(
        R.drawable.stiff_struggler,
        R.color.color_F99912,
        "Stiff Struggler",
        "Your posture shows more pronounced restrictions, often leading to stiff, awkward movement and chronic discomfort.",
        8,
        10
    ),
    InfoItem(
        R.drawable.collapsed_copor,
        R.color.color_E03D3D,
        "Collapsed Coper",
        "Your body shows signs of postural collapse. Daily tasks may feel fatiguing or uncomfortable, and movement lacks control.",
        11,
        14
    )
)

class PostureSummaryHomeAdapter(private val score: Int? = 0, private val context: Context) :
    RecyclerView.Adapter<PostureSummaryHomeAdapter.InfoViewHolder>() {

    private var postureAnalytics: List<PostureSummaryResponse.PostureAnalytic> = emptyList()

    fun submitPostureData(postureDaum: PostureSummaryResponse.PostureDaum) {
        this.postureAnalytics = postureDaum.postureAnalytics
        notifyDataSetChanged()
    }

    inner class InfoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val iconImageView: ImageView = itemView.findViewById(R.id.ivThumbnail)
        val titleTextView: TextView = itemView.findViewById(R.id.tvPersonaTitle)
        val descriptionTextView: TextView = itemView.findViewById(R.id.tvPersonaDesc)
        val personaItemView: MaterialCardView = itemView.findViewById(R.id.personaItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InfoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_posture_moment_score, parent, false)
        return InfoViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: InfoViewHolder,
        position: Int
    ) {
        val cardView = holder.personaItemView
        holder.iconImageView.setImageResource(items[position].iconRes)
        holder.titleTextView.text = items[position].title
        holder.descriptionTextView.text = items[position].description

        if (score!!.isBetween(items[position].lowerRange, items[position].upperRange)) {
            cardView.strokeColor = context.getColor(items[position].color)
            cardView.strokeWidth = 3
        }
    }

    override fun getItemCount(): Int = 5

    fun Int.isBetween(lower: Int, upper: Int): Boolean {
        val value = this.toDouble()
        return value >= lower.toDouble() && value <= upper.toDouble()
    }
}
