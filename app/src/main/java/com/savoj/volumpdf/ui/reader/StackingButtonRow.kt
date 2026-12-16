package com.savoj.volumpdf.ui.reader

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout

/**
 * Дві кнопки поруч, поки обидва написи вміщуються в один рядок; інакше одна під одною на всю ширину.
 * Так довгі переклади й великий шрифт не обрізаються.
 */
class StackingButtonRow @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    LinearLayout(context, attrs) {

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (childCount == 2 && MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED) {
            arrange(MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight)
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    private fun arrange(available: Int) {
        val density = resources.displayMetrics.density
        val gap = (GAP_DP * density).toInt()
        val unspecified = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        val first = getChildAt(0)
        val second = getChildAt(1)
        first.measure(unspecified, unspecified)
        second.measure(unspecified, unspecified)
        val sideBySide = fitsSideBySide(first.measuredWidth, second.measuredWidth, available - gap)
        place(first, sideBySide, FIRST_WEIGHT, 0, 0)
        place(second, sideBySide, SECOND_WEIGHT, if (sideBySide) gap else 0, if (sideBySide) 0 else (4 * density).toInt())
        val wanted = if (sideBySide) HORIZONTAL else VERTICAL
        if (orientation != wanted) orientation = wanted
    }

    private fun place(view: View, sideBySide: Boolean, share: Float, start: Int, top: Int) {
        val lp = view.layoutParams as LayoutParams
        lp.width = if (sideBySide) 0 else LayoutParams.MATCH_PARENT
        lp.weight = if (sideBySide) share else 0f
        lp.marginStart = start
        lp.topMargin = top
    }

    companion object {
        private const val GAP_DP = 12
        private const val FIRST_WEIGHT = 1f
        private const val SECOND_WEIGHT = 2f

        /** Чи вміститься кожна кнопка у свою частку ширини (1 : 2) без перенесення напису. */
        fun fitsSideBySide(first: Int, second: Int, available: Int): Boolean {
            val total = FIRST_WEIGHT + SECOND_WEIGHT
            return first <= available * FIRST_WEIGHT / total && second <= available * SECOND_WEIGHT / total
        }
    }
}
