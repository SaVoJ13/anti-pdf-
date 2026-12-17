package com.savoj.volumpdf.ui.tools.picker

enum class PickerMode { SPLIT, ROTATE, DELETE }

/** Чиста логіка вибору сторінок на мініатюрах (R-6). Індекси 0-базові. */
object PagePickerLogic {
    fun toggle(selected: Set<Int>, index: Int): Set<Int> =
        if (index in selected) selected - index else selected + index

    fun all(total: Int): Set<Int> = (0 until total).toSet()

    /** Чи можна виконати дію: розділити/повернути — хоча б одна сторінка; видалити — не всі й не жодної. */
    fun canRun(mode: PickerMode, selectedCount: Int, total: Int): Boolean = when (mode) {
        PickerMode.SPLIT, PickerMode.ROTATE -> selectedCount in 1..total
        PickerMode.DELETE -> selectedCount in 1 until total
    }

    fun sortedIndices(selected: Set<Int>): List<Int> = selected.sorted()

    fun validAngle(degrees: Int): Boolean = degrees == 90 || degrees == 180 || degrees == 270
}
