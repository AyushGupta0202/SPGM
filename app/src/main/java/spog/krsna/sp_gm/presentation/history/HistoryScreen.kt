package spog.krsna.sp_gm.presentation.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import spog.krsna.sp_gm.R
import spog.krsna.sp_gm.data.model.GitaDailyEntry

@Composable
fun HistoryScreen(
    onNavigateToEdit: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: HistoryViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    
    LaunchedEffect(state.navigateToEdit) {
        state.navigateToEdit?.let { dateKey ->
            viewModel.handleIntent(HistoryIntent.ClearNavigation)
            onNavigateToEdit(dateKey)
        }
    }
    
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header with back icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                
                Text(
                    stringResource(R.string.distribution_history),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Horizontal Scrollable Table
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    if (state.entries.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                stringResource(R.string.no_entries_yet),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        HorizontalScrollableTable(
                            entries = state.entries,
                            onEditClick = { dateKey ->
                                viewModel.handleIntent(HistoryIntent.NavigateToEdit(dateKey))
                            },
                            onDeleteClick = { dateKey ->
                                viewModel.handleIntent(HistoryIntent.DeleteEntry(dateKey))
                            }
                        )
                    }
                }
            }
            
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            state.error?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun HorizontalScrollableTable(
    entries: List<GitaDailyEntry>,
    onEditClick: (Long) -> Unit,
    onDeleteClick: (Long) -> Unit
) {
    val horizontalScrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(horizontalScrollState)
    ) {
        // Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TableHeaderCell(stringResource(R.string.date), modifier = Modifier.width(100.dp))
            TableHeaderCell(stringResource(R.string.hindi), modifier = Modifier.width(80.dp))
            TableHeaderCell(stringResource(R.string.english), modifier = Modifier.width(80.dp))
            TableHeaderCell(stringResource(R.string.total), modifier = Modifier.width(80.dp))
            TableHeaderCell(stringResource(R.string.actions), modifier = Modifier.width(120.dp))
        }
        
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            thickness = 2.dp
        )
        
        // Table Rows
        entries.forEach { entry ->
            TableRow(
                entry = entry,
                onEditClick = { onEditClick(entry.date) },
                onDeleteClick = { onDeleteClick(entry.date) }
            )
        }
    }
}

@Composable
fun TableHeaderCell(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier.padding(8.dp),
        textAlign = TextAlign.Center
    )
}

@Composable
fun TableRow(
    entry: GitaDailyEntry,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isToday = entry.date == GitaDailyEntry.getTodayDateKey()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isToday) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TableCell(
            text = GitaDailyEntry.formatDate(entry.date),
            modifier = Modifier.width(100.dp),
            isToday = isToday
        )
        TableCell(
            text = entry.hindi.toString(),
            modifier = Modifier.width(80.dp),
            isToday = isToday,
            isNumber = true
        )
        TableCell(
            text = entry.english.toString(),
            modifier = Modifier.width(80.dp),
            isToday = isToday,
            isNumber = true
        )
        TableCell(
            text = entry.total.toString(),
            modifier = Modifier.width(80.dp),
            isToday = isToday,
            isNumber = true,
            isTotal = true
        )
        
        // Actions column
        Row(
            modifier = Modifier.width(120.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onEditClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = stringResource(R.string.edit),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
    
    HorizontalDivider(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary,
        thickness = 2.dp
    )
}

@Composable
fun TableCell(
    text: String,
    modifier: Modifier = Modifier,
    isToday: Boolean = false,
    isNumber: Boolean = false,
    isTotal: Boolean = false
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = when {
            isTotal -> FontWeight.Bold
            isToday -> FontWeight.SemiBold
            else -> FontWeight.Normal
        },
        fontSize = when {
            isTotal -> 15.sp
            else -> 14.sp
        },
        color = when {
            isTotal && isToday -> MaterialTheme.colorScheme.primary
            isTotal -> MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
            isToday -> MaterialTheme.colorScheme.onSurface
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        },
        modifier = modifier.padding(8.dp),
        textAlign = TextAlign.Center
    )
}

