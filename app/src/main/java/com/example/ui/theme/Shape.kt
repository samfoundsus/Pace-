package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Material 3 Expressive shape scale with generous rounded geometry and crisp inner corners
 * for grouped tonal containers.
 */
object ExpressiveShapeTokens {
    val GroupedOuterCorner = 28.dp
    val GroupedInnerCorner = 4.dp
    val GroupedGap = 2.dp
    val SelectedOptionCorner = 20.dp
    val UnselectedOptionCorner = 12.dp
    val ActionPillCorner = 32.dp
    val ActionMorphCorner = 16.dp
    val ActionPressedCorner = 14.dp
}

val SpeedTestShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/**
 * Expressive grouped list-tile shape with 28dp outer corners and 4dp inner corners.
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
