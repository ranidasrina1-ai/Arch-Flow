/*
 * Copyright (C) 2025-2026 Flow | A-EDev
 *
 * This file is part of Flow (https://github.com/Flow-Tube/Flow).
 */

package io.github.ranidasrina1.archflow.ui.components.shared

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Vertical gap between the rows of a segmented track list.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val FlowSegmentedGap: Dp = ListItemDefaults.SegmentedGap

/**
 * Shape of row [index] in a segmented list of [count] rows: the outer rows carry the group's
 * rounded ends, the middle rows the small corners. The playing row keeps the group shape and is
 * told apart by its artwork colours instead.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun flowSegmentShape(
    index: Int,
    count: Int,
): Shape = ListItemDefaults.segmentedShapes(index = index, count = count).shape

private val GroupLargeCorner = 28.dp
private val GroupSmallCorner = 6.dp

/**
 * The ArchiveTune-style shape of a settings group: 28 dp ends on the first and last row, 6 dp
 * where rows meet, so a group reads as one soft card.
 */
@Composable
fun flowRowGroupShapeArchiveTune(
    index: Int,
    count: Int,
): Shape =
    when {
        count <= 1 ->
            RoundedCornerShape(GroupLargeCorner)
        index == 0 ->
            RoundedCornerShape(
                topStart = GroupLargeCorner,
                topEnd = GroupLargeCorner,
                bottomEnd = GroupSmallCorner,
                bottomStart = GroupSmallCorner,
            )
        index == count - 1 ->
            RoundedCornerShape(
                topStart = GroupSmallCorner,
                topEnd = GroupSmallCorner,
                bottomEnd = GroupLargeCorner,
                bottomStart = GroupLargeCorner,
            )
        else -> RoundedCornerShape(GroupSmallCorner)
    }
