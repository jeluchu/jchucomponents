package com.jeluchu.jchucomponents.charts

import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/** Pure helpers shared by the charts: scale, average and hit testing. They have no UI dependencies. */
public object JchuChartMath {

    private val NiceSteps = doubleArrayOf(1.0, 2.0, 2.5, 5.0, 10.0)

    /**
     * Rounds [value] up to a figure that makes tidy gridlines (1, 2, 2.5 or 5 times a power of ten),
     * never below [minimum].
     */
    public fun niceMax(value: Double, minimum: Double = 4.0): Double {
        if (!value.isFinite() || value <= minimum) return minimum
        val magnitude = 10.0.pow(floor(log10(value)))
        return NiceSteps.first { it * magnitude >= value } * magnitude
    }

    /**
     * Average of [values] starting at the first one above zero, so the empty stretch before something
     * started (a new account, a new product) does not drag the average down. Zero when all are empty.
     */
    public fun averageFromFirstActive(values: List<Double>): Double {
        val first = values.indexOfFirst { it > 0.0 }
        if (first < 0) return 0.0
        return values.drop(first).average()
    }

    /** Index of the slot under [x] when [width] is split into [count] equal slots; clamped to the ends. */
    public fun slotIndexAt(x: Float, width: Float, count: Int): Int {
        if (count <= 0 || width <= 0f) return 0
        return (x / (width / count)).toInt().coerceIn(0, count - 1)
    }

    /** Index of the point nearest to [x] when [count] points are spread edge to edge over [width]. */
    public fun nearestPointIndex(x: Float, width: Float, count: Int): Int {
        if (count <= 1 || width <= 0f) return 0
        return (x / width * (count - 1)).let { kotlin.math.round(it).toInt() }.coerceIn(0, count - 1)
    }

    /** Share of [part] in [total] from 0 to 1; zero when there is nothing to share. */
    public fun fraction(part: Double, total: Double): Float =
        if (total <= 0.0) 0f else (part / total).toFloat().coerceIn(0f, 1f)
}
