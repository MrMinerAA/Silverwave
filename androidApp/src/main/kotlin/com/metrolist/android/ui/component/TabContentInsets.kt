package com.metrolist.android.ui.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.exclude
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.theme.LocalSilverwaveXpTheme
import com.metrolist.shared.ui.LocalIsTv

val TabTopBarHeight = 64.dp

@Composable
fun tabTopBarHeight(): Dp = if (LocalSilverwaveXpTheme.current && !LocalIsTv.current) 50.dp else TabTopBarHeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun tabContentTopPadding(): Dp =
    TopAppBarDefaults.windowInsets
        .exclude(WindowInsets.captionBar)
        .asPaddingValues()
        .calculateTopPadding() + tabTopBarHeight()
