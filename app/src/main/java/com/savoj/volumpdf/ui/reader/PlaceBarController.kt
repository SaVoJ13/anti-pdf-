package com.savoj.volumpdf.ui.reader

import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageButton
import androidx.appcompat.widget.TooltipCompat
import androidx.core.view.ViewCompat
import androidx.core.view.isVisible
import com.savoj.volumpdf.R
import com.savoj.volumpdf.databinding.ActivityReaderBinding
import com.savoj.volumpdf.util.hapticTick

/**
 * Нижня панель режиму «Редагувати» і темна картка параметрів (D6, рішення Власника 2026-12-03).
 * Рішення «що видно / що робить натискання / що в картці» приймає чиста [EditToolbarLogic]; тут лише Android-прив'язка.
 * Дані (інструмент, колір, розмір) лишаються у [ReaderViewModel] і [PlaceEditor]: формат збереження не змінюється.
 */
class PlaceBarController(
    private val b: ActivityReaderBinding,
    private val vm: ReaderViewModel,
    private val host: Host
) {
    interface Host {
        /** Панель змінила інструмент (режим уже записано у [ReaderViewModel.editBar]). */
        fun onToolChanged(previous: BarTool, now: BarTool)
        fun openSignature()
        fun applySize(value: Float)
        fun applyColor(rgb: Int)
        /** Фон шрифту (`0` — без фону): виділеному тексту або для нового тексту. */
        fun applyTextBg(argb: Int)
        fun applyPreset(preset: InkPreset)
        fun rotateImage(deltaDeg: Int)
        fun fitImage()
        fun pickCustomColor(currentRgb: Int, onPicked: (Int) -> Unit)
        /** Картку відкрито (користувач знайшов параметри — одноразова підказка більше не потрібна). */
        fun onCardOpened()
        /** Перемалювати панель після зміни, яку зробив контролер. */
        fun refresh()
    }

    private val res = b.root.resources
    private val animMs = res.getInteger(R.integer.place_anim_ms).toLong()
    private val density = res.displayMetrics.density

    private var cardOpen = false
    val isCardOpen: Boolean get() = cardOpen
    private var syncing = false

    /** Яка палітра зараз у сітці кольорів: звичайна чи хайлайтера (перебудовується при зміні). */
    private var gridIsHighlighter: Boolean? = null
    private var swatches: List<SwatchView> = emptyList()
    private var customSwatch: SwatchView? = null
    private var bgSwatches: List<SwatchView> = emptyList()
    private var bgCustomSwatch: SwatchView? = null

    private val paletteNames = intArrayOf(
        R.string.color_black, R.string.color_red, R.string.color_orange, R.string.color_yellow, R.string.color_green,
        R.string.color_blue, R.string.color_indigo, R.string.color_purple, R.string.color_gray
    )
    private val highlighterNames = intArrayOf(
        R.string.color_yellow, R.string.color_green, R.string.color_cyan, R.string.color_pink, R.string.color_orange,
        R.string.color_purple, R.string.color_blue, R.string.color_red, R.string.color_gray
    )

    private val toolButtons: Map<BarTool, ImageButton> = mapOf(
        BarTool.TEXT to b.btnBarText,
        BarTool.CHECK to b.btnBarCheck,
        BarTool.CROSS to b.btnBarCross,
        BarTool.SIGNATURE to b.btnBarSignature,
        BarTool.PEN to b.btnBarPen,
        BarTool.HIGHLIGHTER to b.btnBarHighlighter,
        BarTool.ERASER to b.btnBarEraser,
        BarTool.SELECT to b.btnBarSelect
    )

    init {
        toolButtons.forEach { (tool, button) -> button.setOnClickListener { onToolTap(tool) } }
        b.btnModeToggle.setOnClickListener { onModeToggle() }
        b.btnPlaceUndo.setOnClickListener { vm.edit { PlaceEditor.undo(it) } }
        b.btnPlaceRedo.setOnClickListener { vm.edit { PlaceEditor.redo(it) } }
        b.btnOptionsClose.setOnClickListener { setCard(false) }
        b.placeCardScrim.setOnClickListener { setCard(false) }

        b.placeSizeSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser && !syncing) {
                b.tvSizeValue.text = res.getString(R.string.place_size_format, PlaceMarkupLogic.formatSize(value))
                host.applySize(value)
            }
        }
        b.btnSizeMinus.setOnClickListener { stepCurrentSize(-1) }
        b.btnSizePlus.setOnClickListener { stepCurrentSize(1) }

        b.placeInkPresetGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked || syncing) return@addOnButtonCheckedListener
            host.applyPreset(if (checkedId == R.id.btnInkMarker) InkPreset.MARKER else InkPreset.PEN)
        }
        b.switchStraighten.setOnCheckedChangeListener { _, checked -> if (!syncing) vm.straightenInk = checked }
        b.btnOptRotateLeft.setOnClickListener { host.rotateImage(-90) }
        b.btnOptRotateRight.setOnClickListener { host.rotateImage(90) }
        b.btnOptFitPage.setOnClickListener { host.fitImage() }

        buildBgSwatches()
    }

    // --- взаємодія --------------------------------------------------------------------------------

    private fun onToolTap(tool: BarTool) {
        val state = vm.editor.value
        val before = vm.editBar
        val selOptions = state.selected?.let { EditToolbarLogic.sections(before.active, it).isNotEmpty() } ?: false
        val r = EditToolbarLogic.onToolTap(before, tool, cardOpen, selOptions, vm.armedSignature != null)
        if (r.toolChanged) {
            b.root.hapticTick()
            vm.editBar = r.state
            host.onToolChanged(before.active, r.state.active)
        }
        setCard(r.cardOpen)
        if (r.openSignature) host.openSignature()
        render(vm.editor.value)
    }

    private fun onModeToggle() {
        val before = vm.editBar
        val next = EditToolbarLogic.toggleMode(before)
        b.root.hapticTick()
        vm.editBar = next
        setCard(false)
        host.onToolChanged(before.active, next.active)
        render(vm.editor.value)
    }

    /** Закриває картку (наприклад, при виході з режиму); без анімації, якщо [animate] = false. */
    fun closeCard(animate: Boolean = true) = setCard(false, animate)

    private fun setCard(open: Boolean, animate: Boolean = true) {
        if (open == cardOpen && (open == b.placeOptionsCard.isVisible)) return
        cardOpen = open
        val card = b.placeOptionsCard
        card.animate().cancel()
        if (open) {
            bindCard(vm.editor.value)
            b.placeCardScrim.visibility = View.VISIBLE
            card.visibility = View.VISIBLE
            card.scrollTo(0, 0)
            if (animate) {
                card.alpha = 0f
                card.translationY = 16f * density
                card.animate().alpha(1f).translationY(0f).setDuration(animMs).start()
            } else {
                card.alpha = 1f
                card.translationY = 0f
            }
            host.onCardOpened()
        } else {
            b.placeCardScrim.visibility = View.GONE
            if (animate && card.isVisible) {
                card.animate().alpha(0f).translationY(16f * density).setDuration(animMs)
                    .withEndAction { if (!cardOpen) card.visibility = View.GONE }.start()
            } else {
                card.visibility = View.GONE
            }
        }
    }

    // --- відображення -----------------------------------------------------------------------------

    /** Узгоджує панель і картку зі станом редактора та поточним інструментом. */
    fun render(state: PlaceEditorState) {
        val bar = vm.editBar
        val visible = EditToolbarLogic.tools(bar.mode).toSet()
        toolButtons.forEach { (tool, button) ->
            button.visibility = if (tool in visible) View.VISIBLE else View.GONE
            button.isSelected = tool == bar.active
        }
        bindStyleBadge(state)
        val toDraw = bar.mode == EditMode.FILL
        b.btnModeToggle.setImageResource(if (toDraw) R.drawable.ic_brush else R.drawable.ic_checklist)
        val toggleLabel = res.getString(if (toDraw) R.string.edit_mode_to_draw else R.string.edit_mode_to_fill)
        b.btnModeToggle.contentDescription = toggleLabel
        TooltipCompat.setTooltipText(b.btnModeToggle, toggleLabel)
        b.btnPlaceUndo.isEnabled = state.canUndo
        b.btnPlaceRedo.isEnabled = state.canRedo
        val sections = EditToolbarLogic.sections(bar.active, state.selected)
        if (!EditToolbarLogic.cardStillValid(cardOpen, vm.placeModeActive, sections)) {
            if (cardOpen) setCard(false)
        } else if (cardOpen) {
            bindCard(state)
        }
    }

    private fun bindStyleBadge(state: PlaceEditorState) {
        val active = vm.editBar.active
        val badge = EditToolbarLogic.styleBadge(active, state.selected, vm.toolColor, vm::placeSize)
        toolButtons.forEach { (tool, button) ->
            val shown = badge?.takeIf { tool == active }
            val size = shown?.sizePt?.let { res.getString(R.string.place_size_format, PlaceMarkupLogic.formatSize(it)) }
            button.foreground = shown?.let {
                ToolStyleDrawable(it.colorArgb, size, b.root.context.getColor(R.color.place_card_on), density)
            }
            val color = shown?.colorArgb?.let { res.getString(colorName(it, state.selected)) }
            ViewCompat.setStateDescription(button, listOfNotNull(color, size).joinToString(", ").ifEmpty { null })
        }
    }

    private fun colorName(argb: Int, selected: PendingMarkup?): Int {
        val highlighter = if (selected != null) EditToolbarLogic.isHighlighter(selected)
        else vm.editBar.active == BarTool.HIGHLIGHTER
        val palette = if (highlighter) EditToolbarLogic.HIGHLIGHTER_PALETTE else PlaceBarLogic.PALETTE
        val names = if (highlighter) highlighterNames else paletteNames
        val index = palette.indexOfFirst { (it and 0xFFFFFF) == (argb and 0xFFFFFF) }
        return if (index >= 0) names[index] else R.string.color_custom
    }

    private fun titleOf(tool: BarTool): Int = when (tool) {
        BarTool.TEXT -> R.string.place_tool_text
        BarTool.CHECK -> R.string.place_tool_check
        BarTool.CROSS -> R.string.place_tool_cross
        BarTool.SIGNATURE -> R.string.place_tool_signature
        BarTool.PEN -> R.string.brush_pen
        BarTool.HIGHLIGHTER -> R.string.brush_highlighter
        BarTool.ERASER -> R.string.edit_tool_eraser
        BarTool.SELECT -> R.string.place_slot_select
    }

    private fun titleOf(item: PendingMarkup): Int = when (item.tool) {
        PlaceTool.INK -> if (EditToolbarLogic.isHighlighter(item)) R.string.brush_highlighter else R.string.brush_pen
        PlaceTool.TEXT -> R.string.place_tool_text
        PlaceTool.CHECK -> R.string.place_tool_check
        PlaceTool.CROSS -> R.string.place_tool_cross
        PlaceTool.SIGNATURE -> R.string.place_tool_signature
        PlaceTool.IMAGE -> R.string.place_tool_image
        PlaceTool.HAND -> R.string.place_slot_select
    }

    private fun bindCard(state: PlaceEditorState) {
        val sel = state.selected
        val active = vm.editBar.active
        val visible = EditToolbarLogic.sections(active, sel).toSet()
        syncing = true
        try {
            b.tvOptionsTitle.setText(if (sel != null) titleOf(sel) else titleOf(active))
            b.placeInkPresetGroup.visibility = vis(CardSection.INK_TYPE in visible)
            b.placeSecSize.visibility = vis(CardSection.SIZE in visible)
            b.placeSecStraighten.visibility = vis(CardSection.STRAIGHTEN in visible)
            b.placeColorGrid.visibility = vis(CardSection.COLOR in visible)
            b.placeSecTextBg.visibility = vis(CardSection.TEXT_BG in visible)
            b.placeImageBlock.visibility = vis(CardSection.IMAGE_CONTROLS in visible)
            val textTarget = (sel?.tool ?: EditToolbarLogic.placeToolOf(active)) == PlaceTool.TEXT
            b.tvColorLabel.visibility = vis(CardSection.COLOR in visible && textTarget)

            if (CardSection.SIZE in visible) bindSize(sel?.tool ?: EditToolbarLogic.placeToolOf(active), sel)
            if (CardSection.COLOR in visible) {
                val highlighter = if (sel != null) EditToolbarLogic.isHighlighter(sel) else active == BarTool.HIGHLIGHTER
                ensureColorGrid(highlighter)
                bindColors(sel?.color ?: vm.toolColor)
            }
            if (CardSection.TEXT_BG in visible) bindBg(sel?.bgColor ?: vm.placeTextBgColor)
            if (CardSection.INK_TYPE in visible) {
                val preset = if (sel?.tool == PlaceTool.INK) presetOf(sel) else vm.inkPreset
                b.placeInkPresetGroup.clearChecked()
                when (preset) {
                    InkPreset.MARKER -> b.placeInkPresetGroup.check(R.id.btnInkMarker)
                    InkPreset.PEN -> b.placeInkPresetGroup.check(R.id.btnInkPen)
                    else -> Unit
                }
            }
            if (CardSection.STRAIGHTEN in visible) b.switchStraighten.isChecked = vm.straightenInk
            if (CardSection.IMAGE_CONTROLS in visible && sel != null) {
                b.tvImageRotationAngle.text = res.getString(R.string.image_rotation_angle, sel.rotationDeg)
            }
        } finally {
            syncing = false
        }
    }

    private fun vis(v: Boolean) = if (v) View.VISIBLE else View.GONE

    private fun bindSize(target: PlaceTool, sel: PendingMarkup?) {
        val min = PlaceMarkupLogic.sizeMin(target)
        val max = PlaceMarkupLogic.sizeMax(target)
        val value = (sel?.sizePt ?: vm.placeSize(target)).coerceIn(min, max)
        val s = b.placeSizeSlider
        s.stepSize = 0f
        // Спершу розширюємо межі, щоб значення не опинилось поза діапазоном, потім виставляємо точні.
        s.valueFrom = minOf(min, s.valueFrom, value)
        s.valueTo = maxOf(max, s.valueTo, value)
        s.value = value
        s.valueFrom = min
        s.valueTo = max
        val label = if (target == PlaceTool.INK) R.string.place_width_label else R.string.place_size_label
        b.tvSizeLabel.setText(label)
        b.tvSizeValue.text = res.getString(R.string.place_size_format, PlaceMarkupLogic.formatSize(value))
        s.contentDescription = res.getString(label)
    }

    private fun stepCurrentSize(deltaSign: Int) {
        val sel = vm.editor.value.selected
        val target = sel?.tool ?: EditToolbarLogic.placeToolOf(vm.editBar.active)
        val current = sel?.sizePt ?: vm.placeSize(target)
        val next = PlaceBarLogic.stepSize(target, current, deltaSign)
        if (next != current) host.applySize(next)
    }

    // --- кольори ----------------------------------------------------------------------------------

    /** Сітка кольорів: звичайна палітра або палітра хайлайтера; перебудовується лише при зміні. */
    private fun ensureColorGrid(highlighter: Boolean) {
        if (gridIsHighlighter == highlighter) return
        gridIsHighlighter = highlighter
        val grid = b.placeColorGrid
        val palette = if (highlighter) EditToolbarLogic.HIGHLIGHTER_PALETTE else PlaceBarLogic.PALETTE
        val names = if (highlighter) highlighterNames else paletteNames
        val list = palette.mapIndexed { i, color ->
            SwatchView(grid.context).apply {
                swatchColor = color
                contentDescription = res.getString(names[i])
                setOnClickListener { hapticTick(); host.applyColor(color); host.refresh() }
            }
        }
        val custom = SwatchView(grid.context).apply {
            rainbow = true
            contentDescription = res.getString(R.string.color_custom)
            setOnClickListener {
                host.pickCustomColor(vm.editor.value.selected?.color ?: vm.toolColor) { rgb ->
                    host.applyColor(0xFF000000.toInt() or rgb)
                    host.refresh()
                }
            }
        }
        swatches = list
        customSwatch = custom
        fillGrid(grid, list + custom)
    }

    private fun bindColors(argb: Int) {
        val rgb = argb and 0xFFFFFF
        val palette = if (gridIsHighlighter == true) EditToolbarLogic.HIGHLIGHTER_PALETTE else PlaceBarLogic.PALETTE
        var any = false
        swatches.forEachIndexed { i, v ->
            v.picked = (palette[i] and 0xFFFFFF) == rgb
            any = any || v.picked
        }
        customSwatch?.picked = !any
    }

    /** Фон шрифту: 7 кольорів і «без фону» з [PlaceBarLogic.TEXT_BG_PALETTE] + власний. */
    private fun buildBgSwatches() {
        val grid = b.placeTextBgGrid
        val list = PlaceBarLogic.TEXT_BG_PALETTE.map { preset ->
            SwatchView(grid.context).apply {
                swatchColor = preset
                contentDescription = res.getString(
                    if ((preset ushr 24) == 0) R.string.color_none else R.string.place_text_bg_color_toggle
                )
                setOnClickListener { hapticTick(); host.applyTextBg(preset); host.refresh() }
            }
        }
        val custom = SwatchView(grid.context).apply {
            rainbow = true
            contentDescription = res.getString(R.string.color_custom)
            setOnClickListener {
                val cur = vm.editor.value.selected?.bgColor ?: vm.placeTextBgColor
                host.pickCustomColor(if ((cur ushr 24) == 0) 0xFFFFFFFF.toInt() else cur) { rgb ->
                    host.applyTextBg(0xFF000000.toInt() or rgb)
                    host.refresh()
                }
            }
        }
        bgSwatches = list
        bgCustomSwatch = custom
        fillGrid(grid, list + custom)
    }

    private fun bindBg(argb: Int) {
        val transparent = (argb ushr 24) == 0
        PlaceBarLogic.TEXT_BG_PALETTE.forEachIndexed { i, preset ->
            bgSwatches[i].picked = if ((preset ushr 24) == 0) transparent
            else !transparent && (preset and 0xFFFFFF) == (argb and 0xFFFFFF)
        }
        bgCustomSwatch?.picked = PlaceBarLogic.isCustomBgColor(argb)
    }

    /** П'ять колонок (два рядки); кружечки 48 dp. GridLayout очищується перед заповненням (урок 18). */
    private fun fillGrid(grid: GridLayout, views: List<View>) {
        val size = res.getDimensionPixelSize(R.dimen.place_swatch_size)
        grid.removeAllViews()
        grid.columnCount = PlaceBarLogic.GRID_COLUMNS
        views.forEach { grid.addView(it, ViewGroup.LayoutParams(size, size)) }
    }

    /** Тип ручки виділеного штриха за товщиною; null — власна товщина. */
    private fun presetOf(stroke: PendingMarkup): InkPreset? = when (stroke.sizePt) {
        InkPreset.PEN.widthPt -> InkPreset.PEN
        InkPreset.MARKER.widthPt -> InkPreset.MARKER
        else -> null
    }

    // --- розмір картки ----------------------------------------------------------------------------

    /** Ширина картки: не більше 400 dp ([R.dimen.place_card_max_width]) і не ширше доступного вікна з полями. */
    fun updateCardWidth(availablePx: Int) {
        val lp = b.placeOptionsCard.layoutParams
        val width = EditToolbarLogic.cardWidthPx(
            availablePx, res.getDimensionPixelSize(R.dimen.place_card_max_width),
            res.getDimensionPixelSize(R.dimen.place_card_margin)
        )
        if (lp.width != width) {
            lp.width = width
            b.placeOptionsCard.layoutParams = lp
        }
    }
}
