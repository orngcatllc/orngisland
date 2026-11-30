package fr.angel.dynamicisland.ui.island

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Spring.DampingRatioLowBouncy
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import fr.angel.dynamicisland.island.Island
import fr.angel.dynamicisland.island.IslandGravity
import fr.angel.dynamicisland.island.IslandSettings
import fr.angel.dynamicisland.island.IslandViewState
import fr.angel.dynamicisland.model.service.IslandOverlayService
import fr.angel.dynamicisland.ui.theme.DynamicIslandTheme
import fr.angel.dynamicisland.ui.theme.Theme

@OptIn(ExperimentalFoundationApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun IslandApp(
    islandOverlayService: IslandOverlayService
) {
    val context = LocalContext.current
    Theme.instance.Init()
    LaunchedEffect(Unit) {
        IslandSettings.instance.loadSettings(context = context)
    }

    val islandView = islandOverlayService.islandState
    val bindedPlugin = islandOverlayService.pluginManager.activePlugins.firstOrNull()

    val height by animateDpAsState(
        targetValue = islandView.height,
        animationSpec = spring(
            dampingRatio = DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "height"
    )
    val delayedHeightOnShrink by animateDpAsState(
        targetValue = islandView.height,
        animationSpec = if (islandView is IslandViewState.Expanded) {
            spring(
                dampingRatio = DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        } else tween(durationMillis = 1000, delayMillis = 1000),
        label = "delayedHeightOnShrink"
    )
    val width by animateDpAsState(
        targetValue = islandView.width,
        animationSpec = spring(
            dampingRatio = DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "width"
    )
    val cornerPercentage by animateFloatAsState(
        targetValue = islandView.cornerPercentage,
        label = "corner"
    )

    val clickModifier =
        if (islandView is IslandViewState.Opened || islandView is IslandViewState.Expanded) {
            Modifier
                .combinedClickable(
                    onClick = { bindedPlugin?.onClick() },
                    onLongClick = {
                        if (bindedPlugin?.canExpand() == true) {
                            islandOverlayService.expand()
                        }
                    }
                )
        } else {
            Modifier
        }

    val orangeIslandGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF1E130C),
            Color(0xFF3A1D08),
            Color(0xFF1E130C)
        )
    )
    val orangeBorderGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFFF6D00),
            Color(0xFFFFAB40),
            Color(0xFFFF6D00)
        )
    )
    AnimatedVisibility(
        visible = (Island.isScreenOn
                || IslandSettings.instance.showOnLockScreen)
                && (!Island.isInLandscape || IslandSettings.instance.showInLandscape),
        modifier = Modifier.wrapContentSize()
    ) {
        DynamicIslandTheme(
            darkTheme = true,
            style = Theme.instance.themeStyle
        ) {
            SharedTransitionLayout(
                modifier = Modifier.wrapContentSize()
            ) {
                Box(
                    modifier = Modifier.wrapContentSize(),
                    contentAlignment = when (IslandSettings.instance.gravity) {
                        IslandGravity.Center -> Alignment.TopCenter
                        IslandGravity.Left -> Alignment.TopStart
                        IslandGravity.Right -> Alignment.TopEnd
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = islandView.yPosition)
                            .width(width)
                            .height(delayedHeightOnShrink)
                            .offset(x = islandView.xPosition),
                        contentAlignment = when (IslandSettings.instance.gravity) {
                            IslandGravity.Center -> Alignment.TopCenter
                            IslandGravity.Left -> Alignment.TopStart
                            IslandGravity.Right -> Alignment.TopEnd
                        }
                    ) {
                        val borderModifier = Modifier.border(
                            width = 1.dp,
                            brush = orangeBorderGradient,
                            shape = RoundedCornerShape(cornerPercentage)
                        )

                        Card(
                            shape = RoundedCornerShape(cornerPercentage),
                            modifier = Modifier
                                .then(borderModifier)
                                .width(width)
                                .height(height)
                                .defaultMinSize(minHeight = height)
                                .then(clickModifier),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.Transparent,
                            )
                        ) {
                            val boxModifier = Modifier.fillMaxHeight()

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(orangeIslandGradient),
                                contentAlignment = Alignment.Center,
                            ) {
                                AnimatedContent(
                                    targetState = islandView,
                                    label = "IslandTransition"
                                ) { islandView ->
                                    if (islandView is IslandViewState.Expanded) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .sharedBounds(
                                                    sharedContentState = rememberSharedContentState(
                                                        key = "ExpandedContent",
                                                    ),
                                                    animatedVisibilityScope = this@AnimatedContent,
                                                )
                                                .clip(RoundedCornerShape(cornerPercentage))
                                        ) {
                                            bindedPlugin?.Composable(
                                                sharedTransitionScope = this@SharedTransitionLayout,
                                                animatedContentScope = this@AnimatedContent
                                            )
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(4.dp)
                                                .sharedBounds(
                                                    sharedContentState = rememberSharedContentState(
                                                        key = "ExpandedContent",
                                                    ),
                                                    animatedVisibilityScope = this@AnimatedContent
                                                )
                                                .clip(RoundedCornerShape(cornerPercentage)),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(
                                                modifier = boxModifier,
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                bindedPlugin?.LeftOpenedComposable(
                                                    sharedTransitionScope = this@SharedTransitionLayout,
                                                    animatedContentScope = this@AnimatedContent
                                                )
                                            }

                                            Box(
                                                modifier = boxModifier,
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                bindedPlugin?.RightOpenedComposable(
                                                    sharedTransitionScope = this@SharedTransitionLayout,
                                                    animatedContentScope = this@AnimatedContent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
