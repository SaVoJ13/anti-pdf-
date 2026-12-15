package com.savoj.volumpdf.ui.tools

import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.recyclerview.widget.RecyclerView
import com.savoj.volumpdf.databinding.ItemToolGroupHeaderBinding
import com.savoj.volumpdf.R
import com.savoj.volumpdf.databinding.ItemToolCardBinding
import com.savoj.volumpdf.databinding.ItemToolCardTallBinding

enum class ToolType {
    CREATE_BLANK,
    SCAN_DOCUMENT,
    ORGANIZE_PAGES,
    MERGE,
    SPLIT,
    ROTATE,
    DELETE_PAGES,
    IMAGES_TO_PDF,
    WATERMARK,
    PAGE_NUMBERS,
    COMPRESS
}

data class ToolDefinition(
    val type: ToolType,
    @get:StringRes val titleRes: Int,
    @get:StringRes val descRes: Int,
    @get:DrawableRes val iconRes: Int
)

class ToolsAdapter(
    private val onToolClicked: (ToolType) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val definitions = listOf(
        ToolDefinition(
            type = ToolType.CREATE_BLANK,
            titleRes = R.string.tool_create_blank_title,
            descRes = R.string.tool_create_blank_desc,
            iconRes = R.drawable.ic_note_add
        ),
        ToolDefinition(
            type = ToolType.SCAN_DOCUMENT,
            titleRes = R.string.tool_scan_title,
            descRes = R.string.tool_scan_desc,
            iconRes = R.drawable.ic_camera_scan
        ),
        ToolDefinition(
            type = ToolType.ORGANIZE_PAGES,
            titleRes = R.string.tool_organize_title,
            descRes = R.string.tool_organize_desc,
            iconRes = R.drawable.ic_organize_pages
        ),
        ToolDefinition(
            type = ToolType.MERGE,
            titleRes = R.string.tool_merge_title,
            descRes = R.string.tool_merge_desc,
            iconRes = R.drawable.ic_merge
        ),
        ToolDefinition(
            type = ToolType.SPLIT,
            titleRes = R.string.tool_split_title,
            descRes = R.string.tool_split_desc,
            iconRes = R.drawable.ic_split
        ),
        ToolDefinition(
            type = ToolType.ROTATE,
            titleRes = R.string.tool_rotate_title,
            descRes = R.string.tool_rotate_desc,
            iconRes = R.drawable.ic_rotate
        ),
        ToolDefinition(
            type = ToolType.DELETE_PAGES,
            titleRes = R.string.tool_delete_title,
            descRes = R.string.tool_delete_desc,
            iconRes = R.drawable.ic_delete_page
        ),
        ToolDefinition(
            type = ToolType.IMAGES_TO_PDF,
            titleRes = R.string.tool_images_to_pdf_title,
            descRes = R.string.tool_images_to_pdf_desc,
            iconRes = R.drawable.ic_image_to_pdf
        ),
        ToolDefinition(
            type = ToolType.WATERMARK,
            titleRes = R.string.tool_watermark_title,
            descRes = R.string.tool_watermark_desc,
            iconRes = R.drawable.ic_watermark
        ),
        ToolDefinition(
            type = ToolType.PAGE_NUMBERS,
            titleRes = R.string.tool_page_numbers_title,
            descRes = R.string.tool_page_numbers_desc,
            iconRes = R.drawable.ic_page_numbers
        ),
        ToolDefinition(
            type = ToolType.COMPRESS,
            titleRes = R.string.tool_compress_title,
            descRes = R.string.tool_compress_desc,
            iconRes = R.drawable.ic_compress
        )
    )

    private val toolsByType = definitions.associateBy { it.type }
    private val items = ToolGroupingLogic.buildItems()

    fun isHeader(position: Int): Boolean = items[position] is ToolListItem.Header

    /** Заголовок групи й широка картка займають усю ширину сітки; решта картки — по одній колонці. */
    fun isFullWidth(position: Int): Boolean = when (val item = items[position]) {
        is ToolListItem.Header -> true
        is ToolListItem.Tool -> item.fullWidth
    }

    override fun getItemViewType(position: Int): Int = when {
        isHeader(position) -> VIEW_HEADER
        isFullWidth(position) -> VIEW_TOOL_WIDE
        else -> VIEW_TOOL_TALL
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_HEADER) {
            HeaderViewHolder(ItemToolGroupHeaderBinding.inflate(inflater, parent, false))
        } else if (viewType == VIEW_TOOL_WIDE) {
            ToolViewHolder(ItemToolCardBinding.inflate(inflater, parent, false).let {
                ToolCardViews(it.root, it.ivToolIcon, it.iconContainer, it.tvToolTitle, it.tvToolDescription)
            })
        } else {
            ToolViewHolder(ItemToolCardTallBinding.inflate(inflater, parent, false).let {
                ToolCardViews(it.root, it.ivToolIcon, it.iconContainer, it.tvToolTitle, it.tvToolDescription)
            })
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is ToolListItem.Header -> (holder as HeaderViewHolder).bind(item.group)
            is ToolListItem.Tool -> (holder as ToolViewHolder).bind(toolsByType.getValue(item.type), item.group)
        }
    }

    override fun getItemCount(): Int = items.size

    class HeaderViewHolder(
        private val binding: ItemToolGroupHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(group: ToolGroup) {
            binding.tvToolGroupTitle.setText(group.titleRes)
        }
    }

    /** Спільні елементи широкої та високої картки інструмента. */
    class ToolCardViews(
        val root: View,
        val icon: ImageView,
        val iconContainer: View,
        val title: TextView,
        val description: TextView
    )

    inner class ToolViewHolder(
        private val views: ToolCardViews
    ) : RecyclerView.ViewHolder(views.root) {

        fun bind(tool: ToolDefinition, group: ToolGroup) {
            views.title.setText(tool.titleRes)
            views.description.setText(tool.descRes)
            views.icon.setImageResource(tool.iconRes)
            // «Оформити й оптимізувати» — зелений акцент (макет 04), решта — синій.
            val ctx = views.root.context
            val green = group == ToolGroup.ENHANCE
            views.iconContainer.background?.mutate()?.let {
                androidx.core.graphics.drawable.DrawableCompat.setTint(
                    it, com.google.android.material.color.MaterialColors.getColor(
                        views.root, if (green) com.google.android.material.R.attr.colorSecondaryContainer else com.google.android.material.R.attr.colorPrimaryContainer
                    )
                )
            }
            views.icon.setColorFilter(
                com.google.android.material.color.MaterialColors.getColor(
                    views.root, if (green) com.google.android.material.R.attr.colorOnSecondaryContainer else com.google.android.material.R.attr.colorOnPrimaryContainer
                )
            )
            views.root.setOnClickListener {
                onToolClicked(tool.type)
            }
        }
    }

    private companion object {
        const val VIEW_HEADER = 0
        const val VIEW_TOOL_WIDE = 1
        const val VIEW_TOOL_TALL = 2
    }
}
