package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class BottomNavDestination(
    val index: Int,
    val label: String,
    val contentDescription: String,
    val icon: ImageVector,
    val testTag: String
)

private val bottomDestinations = listOf(
    BottomNavDestination(
        index = 0,
        label = "Sermão",
        contentDescription = "Meu Sermão",
        icon = Icons.Default.EditNote,
        testTag = "nav_item_editor"
    ),
    BottomNavDestination(
        index = 1,
        label = "Estudo",
        contentDescription = "Estudo Bíblico",
        icon = Icons.Default.AutoStories,
        testTag = "nav_item_bible"
    ),
    BottomNavDestination(
        index = 2,
        label = "Salvos",
        contentDescription = "Sermões Salvos",
        icon = Icons.Default.Bookmark,
        testTag = "nav_item_saved"
    ),
    BottomNavDestination(
        index = 3,
        label = "Homilética",
        contentDescription = "Homilética",
        icon = Icons.Default.Lightbulb,
        testTag = "nav_item_homiletics"
    ),
    BottomNavDestination(
        index = 4,
        label = "Portais",
        contentDescription = "Portais Pregue a Palavra e Rec Online",
        icon = Icons.Default.Public,
        testTag = "nav_item_portals"
    ),
    BottomNavDestination(
        index = 5,
        label = "Parceiros",
        contentDescription = "Contribuição Voluntária aos Parceiros",
        icon = Icons.Default.VolunteerActivism,
        testTag = "nav_item_partners"
    )
)

@Composable
fun AppBottomNavigationBar(
    selectedNavIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bottom_navigation_bar"),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            val useHorizontalScroll = maxWidth < 360.dp
            val itemWidth = if (useHorizontalScroll) 62.dp else maxWidth / bottomDestinations.size

            val rowModifier = if (useHorizontalScroll) {
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }

            Row(
                modifier = rowModifier.padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomDestinations.forEach { dest ->
                    val isSelected = selectedNavIndex == dest.index
                    Column(
                        modifier = Modifier
                            .width(itemWidth)
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                role = Role.Tab,
                                onClick = { onSelectTab(dest.index) }
                            )
                            .padding(horizontal = 2.dp, vertical = 4.dp)
                            .testTag(dest.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(46.dp)
                                .height(28.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        Color.Transparent
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = dest.icon,
                                contentDescription = dest.contentDescription,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = dest.label,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}
