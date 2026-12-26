package com.github.bumblebee202111.doubean.feature.subjects.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.github.bumblebee202111.doubean.model.subject.SubjectModule
import com.github.bumblebee202111.doubean.model.subject.SubjectWithInterest
import com.github.bumblebee202111.doubean.ui.component.doubeanConnectedToggleButtonShapes
import kotlinx.coroutines.launch

@Composable
fun SubjectUnions(
    module: SubjectModule.SubjectUnions,
    onSubjectClick: (SubjectWithInterest<*>) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (module.subjectUnions.isEmpty()) return

    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState {
        module.subjectUnions.size
    }

    Column(modifier = modifier) {
        if (module.subjectUnions.size == 1) {
            SubjectModuleTitle(title = module.subjectUnions.first().title)
        } else {
            val toggleColors = FilledTonalToggleButtonDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            ) {
                module.subjectUnions.forEachIndexed { index, union ->
                    val isSelected = pagerState.currentPage == index
                    FilledTonalToggleButton(
                        checked = isSelected,
                        onCheckedChange = { checked ->
                            if (checked) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                        },
                        modifier = Modifier.semantics { role = Role.Tab },
                        shapes = doubeanConnectedToggleButtonShapes(
                            index = index,
                            count = module.subjectUnions.size,
                        ),
                        colors = toggleColors,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = union.title,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.padding(top = 12.dp),
            userScrollEnabled = false,
            key = { module.subjectUnions[it].title }
        ) { page ->
            val items = module.subjectUnions[page].collections
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                items(items = items, key = { it.id }) { subject ->
                    Box(Modifier.clickable { onSubjectClick(subject) }) {
                        SimpleSubjectItemContent(subject.subject)
                    }
                }
            }
        }
    }
}