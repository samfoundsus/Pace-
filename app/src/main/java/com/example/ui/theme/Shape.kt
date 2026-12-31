package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Compact Expressive shape scale: generous 24–28dp outer corners, crisp 4dp inner corners,
 * 4dp gap between grouped items, pill main actions, and compact 40dp/32dp controls.
 */
object ExpressiveShapeTokens {
    val GroupedOuterCorner = 24.dp
    val GroupedInnerCorner = 4.dp
    val GroupedGap = 4.dp
    val SelectedOptionCorner = 20.dp
    val UnselectedOptionCorner = 12.dp
    val ActionPillCorner = 24.dp
    val ActionMorphCorner = 16.dp
    val ActionPressedCorner = 12.dp
    val SegmentHeight = 40.dp
    val SegmentOuterCorner = 20.dp
    val SegmentInnerCorner = 4.dp
    val ChipHeight = 32.dp
    val MainButtonHeight = 48.dp
    val ScreenHorizontalPadding = 16.dp
    val SectionSpacing = 24.dp
}

val SpeedTestShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Expressive grouped list-tile shape with 24dp outer corners and 4dp inner corners.
 */
fun expressiveGroupedTileShape(index: Int, count: Int): Shape = when {
    count <= 1 -> RoundedCornerShape(ExpressiveShapeTokens.GroupedOuterCorner)
    index == 0 -> RoundedCornerShape(
        topStart = ExpressiveShapeTokens.GroupedOuterCorner,
        topEnd = ExpressiveShapeTokens.GroupedOuterCorner,
        bottomStart = ExpressiveShapeTokens.GroupedInnerCorner,
        bottomEnd = ExpressiveShapeTokens.GroupedInnerCorner,
    )
    index == count - 1 -> RoundedCornerShape(
        topStart = ExpressiveShapeTokens.GroupedInnerCorner,
        topEnd = ExpressiveShapeTokens.GroupedInnerCorner,
        bottomStart = ExpressiveShapeTokens.GroupedOuterCorner,
        bottomEnd = ExpressiveShapeTokens.GroupedOuterCorner,
    )
    else -> RoundedCornerShape(ExpressiveShapeTokens.GroupedInnerCorner)
}
