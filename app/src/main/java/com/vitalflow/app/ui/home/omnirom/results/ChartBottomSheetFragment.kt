package com.vitalflow.app.ui.home.omnirom.results

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.flexbox.FlexboxLayout
import com.google.gson.Gson
import com.vitalflow.app.R
import com.vitalflow.app.data.model.response.DaumSum
import com.vitalflow.app.databinding.FragmentChartBottomSheetBinding
import com.vitalflow.app.ui.base.BaseFragment
import com.vitalflow.app.utils.getThemedColor
import dagger.hilt.android.AndroidEntryPoint
import kotlin.math.roundToInt

@AndroidEntryPoint
class ChartBottomSheetFragment :
    BaseFragment<FragmentChartBottomSheetBinding, ChartBottomSheetViewModel>() {
    override val viewModel: ChartBottomSheetViewModel by viewModels()

    private val hiddenCategories = mutableSetOf<String>()
    private var latestChartValues: List<Float> = emptyList()

    private var iconSelectedCategory: String? = null

    private var lastPieItems: List<PieDataItem> = emptyList()

    override fun getFragmentBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentChartBottomSheetBinding {
        return FragmentChartBottomSheetBinding.inflate(inflater, container, false)
    }

    override fun onViewReady() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        init()
        observeViewModel()
    }

    private fun init() {

        setupViews()
        setupInitialPieChart()
        observeViewModel()

        val navController = findNavController()
        val chartSectionEntry = navController.getBackStackEntry(R.id.chartSection)
        val sessionId = chartSectionEntry.arguments?.getString("session_id")

        sessionId?.let { viewModel.fetchRomSessionData(it) }

        val chartValues = viewModel.chartData.value
        if (!chartValues.isNullOrEmpty()) {
            updatePieChart(chartValues)
        }
    }

    private fun setupViews() {
        // Back button navigation

        fun performBackNavigation() {
            val item_exerciseId = arguments?.getString("item_exerciseId")

            val bundle = Bundle()
            if (item_exerciseId != null) {
                bundle.putString(ARG_DAUM, item_exerciseId)
            }

            val navController = findNavController()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.chartFragment, true)
                .build()
            navController.navigate(
                R.id.action_chartFragment_to_datesFragment,
                bundle,
                navOptions
            )
        }

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                performBackNavigation()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
        binding.menuButton.setOnClickListener {
            performBackNavigation()
        }
    }

    private fun observeViewModel() {
        viewModel.chartData.observe(viewLifecycleOwner) { chartValues ->
            if (!chartValues.isNullOrEmpty()) {
                updatePieChart(chartValues)
            }
        }
    }

    private fun createLegend(items: List<PieDataItem>) {
        lastPieItems = items

        val legendContainer = binding.customLegend
        legendContainer.removeAllViews()

        items.forEachIndexed { index, item ->

            val row = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(20, 12, 20, 12)
                background = ContextCompat.getDrawable(context, R.drawable.legend_bg_chip)

                alpha = when {
                    iconSelectedCategory != null && iconSelectedCategory != item.type -> 0.3f
                    hiddenCategories.contains(item.type) -> 0.4f
                    else -> 1f
                }

                val params = FlexboxLayout.LayoutParams(
                    0,
                    FlexboxLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    flexGrow = 1f
                    flexBasisPercent = 0.45f
                    setMargins(12, 8, 12, 8)
                }
                layoutParams = params

                setOnClickListener {
                    if (iconSelectedCategory != null) return@setOnClickListener

                    if (hiddenCategories.contains(item.type)) {
                        hiddenCategories.remove(item.type)
                    } else if (hiddenCategories.size < items.size - 1) {
                        hiddenCategories.add(item.type)
                    }
                    updatePieChart(latestChartValues)
                }
            }

            val dot = View(requireContext()).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(item.color)
                }
                layoutParams = LinearLayout.LayoutParams(18, 18).apply {
                    marginEnd = 12
                }
            }

            val label = TextView(requireContext()).apply {
                text = item.type.replace("\n", " ")
                setTextColor(context.getThemedColor(R.attr.splashTextColor))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            }

            val infoIcon = ImageView(requireContext()).apply {
                setImageResource(R.drawable.octagon)
                layoutParams = LinearLayout.LayoutParams(40, 40).apply {
                    marginStart = 12
                }

                setOnClickListener {
                    handleIconClick(item)
                }
            }

            row.addView(dot)
            row.addView(label)
            row.addView(infoIcon)
            legendContainer.addView(row)
        }
    }


    private fun handleIconClick(item: PieDataItem) {

        if (iconSelectedCategory == item.type) {
            iconSelectedCategory = null
            hiddenCategories.clear()
            updatePieChart(latestChartValues)
            return
        }

        iconSelectedCategory = item.type

        hiddenCategories.clear()
        lastPieItems.forEach { data ->
            if (data.type != item.type) hiddenCategories.add(data.type)
        }

        updatePieChart(latestChartValues)
    }


    private fun setupInitialPieChart() {
        val pieChart = binding.pieChart

        pieChart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            setDrawEntryLabels(false)
            setDrawHoleEnabled(true)
            setHoleColor(Color.TRANSPARENT)
            setTransparentCircleColor(Color.WHITE)
            setTransparentCircleAlpha(50)
            holeRadius = 40f
            transparentCircleRadius = 45f

            setCenterText("58")
            setCenterTextColor(context.getThemedColor(R.attr.textDefault))
            setCenterTextSize(32f)
            setCenterTextTypeface(android.graphics.Typeface.DEFAULT_BOLD)

            legend.apply {
                isEnabled = true
                textColor = context.getThemedColor(R.attr.textDefault)
                textSize = 10f
                verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
                horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                orientation = Legend.LegendOrientation.HORIZONTAL
                setDrawInside(false)
                xEntrySpace = 8f
                yEntrySpace = 3f
                maxSizePercent = 0.95f
                isWordWrapEnabled = true
                formSize = 8f
            }

            setRotationAngle(0f)
            isRotationEnabled = false
            setTouchEnabled(false)
            setBackgroundColor(Color.TRANSPARENT)
        }
    }

    private fun updatePieChart(chartValues: List<Float>) {
        print("PPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPP")
        latestChartValues = chartValues
        val pieChart = binding.pieChart

        val categories = mapOf(
            "Optimal\nMobility" to Pair(90f to 100f, Color.parseColor("#52C41A")),
            "Functional\nMobility" to Pair(75f to 89.999f, Color.parseColor("#73D13D")),
            "Moderate\nRestriction" to Pair(60f to 74.999f, Color.parseColor("#FAAD14")),
            "Restricted\nMobility" to Pair(40f to 59.999f, Color.parseColor("#F59712")),
            "Severely\nRestricted" to Pair(20f to 39.999f, Color.parseColor("#F2615B")),
            "Critically\nImpaired" to Pair(0f to 19.999f, Color.parseColor("#D9363E"))
        )

        val totalScore = chartValues.sum()

        if (totalScore == 0f) {
            val entries = listOf(PieEntry(100f, "No Data"))
            val colors = listOf(Color.parseColor("#53389e"))

            val dataSet = PieDataSet(entries, "")
            dataSet.colors = colors
            dataSet.setDrawValues(false)

            pieChart.data = PieData(dataSet)
            pieChart.setCenterText("Total\n0")
            pieChart.invalidate()
            return
        }


        val categoryScores = mutableMapOf<String, Pair<Float, Int>>()
        chartValues.forEach { score ->
            val category = categories.entries.find { (_, range) ->
                val (low, high) = range.first
                score in low..high
            }?.key ?: "Unknown"

            val (sum, count) = categoryScores[category] ?: (0f to 0)
            categoryScores[category] = (sum + score) to (count + 1)
        }

        val rawPieData = categoryScores
            .map { (category, pair) ->
                val (sum, count) = pair
                val avg = if (count > 0) sum / count else 0f
                val percent = (avg / totalScore) * 100f

                Triple(category, avg, percent)
            }
            .filter { it.third > 0 }
            .map { (category, avg, percent) ->
                PieDataItem(
                    type = category,
                    rawValue = avg.toInt(),
                    exactPercent = percent,
                    color = categories[category]?.second ?: Color.GRAY
                )
            }


        createLegend(rawPieData)

        var filteredItems = if (iconSelectedCategory != null) {
            rawPieData.filter { it.type == iconSelectedCategory }
        } else {
            rawPieData.filter { it.type !in hiddenCategories }
        }

        if (filteredItems.isEmpty()) {
            pieChart.clear()
            pieChart.invalidate()
            return
        }

        val visibleTotal = filteredItems.sumOf { it.exactPercent.toDouble() }

        val recalculated = filteredItems.map {
            val newPercent = (it.exactPercent / visibleTotal) * 100f
            it.copy(exactPercent = newPercent.toFloat())
        }

        val roundedItems = roundPercentages(recalculated)

        val entries = roundedItems.map { PieEntry(it.roundedPercent.toFloat(), it.type) }
        val colors = roundedItems.map { it.color }

        val isTablet = resources.configuration.smallestScreenWidthDp >= 600

        val valueTextSize = if (isTablet) 18f else 14f
        val legendTextSize = if (isTablet) 16f else 10f


        val dataSet = PieDataSet(entries, "")
        dataSet.colors = colors
        dataSet.sliceSpace = 2f
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = valueTextSize
        dataSet.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float) = "${value.roundToInt()}%"
        }

        pieChart.data = PieData(dataSet)
        pieChart.legend.textSize = legendTextSize

        val overallScore = viewModel.overallScore.value ?: "0"
        pieChart.setCenterText("Total\n$overallScore")

        pieChart.invalidate()
        pieChart.animateY(800)
    }


    private fun roundPercentages(rawData: List<PieDataItem>): List<PieDataItem> {

        val safeList = rawData.toMutableList()

        var totalRounded = 0

        val roundedData = safeList.map { item ->
            val rounded = Math.floor(item.exactPercent.toDouble()).toInt()
            totalRounded += rounded
            item.copy(roundedPercent = rounded)
        }.toMutableList()

        val remaining = 100 - totalRounded

        val sortedByRemainder = safeList.mapIndexed { index, item ->
            index to (item.exactPercent - Math.floor(item.exactPercent.toDouble())).toFloat()
        }.sortedByDescending { it.second }

        for (i in 0 until remaining) {
            if (i < sortedByRemainder.size) {
                val index = sortedByRemainder[i].first
                roundedData[index] = roundedData[index].copy(
                    roundedPercent = roundedData[index].roundedPercent + 1
                )
            }
        }

        return roundedData
    }

    private data class PieDataItem(
        val type: String,
        val rawValue: Int,
        val exactPercent: Float,
        val color: Int,
        val roundedPercent: Int = 0
    )

    override fun onDestroyView() {
        super.onDestroyView()
        //   hideChartBottomNavigation()
        _binding = null
    }

    companion object {
        const val TAG = "ChartFragment"
        private const val ARG_DAUM_SUM = "daum_sum"
        private const val ARG_DAUM = "daum"
        fun newInstance(daumSum: DaumSum) = ChartBottomSheetFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_DAUM_SUM, Gson().toJson(daumSum))
            }
        }
    }
}
