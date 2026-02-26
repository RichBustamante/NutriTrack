package com.nutritrack.presentation.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nutritrack.domain.model.FoodItem
import com.nutritrack.domain.model.MealType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onNavigateBack: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    if (state.logSuccess) {
        LaunchedEffect(Unit) {
            viewModel.onDismissSuccess()
            onNavigateBack()
        }
    }

    state.selectedFood?.let { food ->
        LogFoodDialog(
            food = food,
            massGrams = state.massGrams,
            mealType = state.selectedMealType,
            onMassChange = viewModel::onMassChange,
            onMealTypeChange = viewModel::onMealTypeChange,
            onConfirm = { viewModel.onLogFood() },
            onDismiss = { viewModel.onFoodSelected(food.copy()) } // reset to same to close
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Food") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                label = { Text("Search food…") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Filled.Clear, "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 8.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.onQueryChange(state.query) }),
                singleLine = true,
            )

            if (state.isSearching) {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.results.isEmpty() && state.query.isNotEmpty()) {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("No results found", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(state.results, key = { "${it.barcode}-${it.name}" }) { food ->
                        FoodResultItem(food = food, onClick = { viewModel.onFoodSelected(food) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodResultItem(food: FoodItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(food.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                food.brand?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("%.0f kcal · P %.1fg · C %.1fg · F %.1fg per 100g".format(
                    food.caloriesPer100g, food.proteinPer100g, food.carbohydratesPer100g, food.fatPer100g
                ), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Icon(Icons.Filled.AddCircleOutline, "Add", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun LogFoodDialog(
    food: FoodItem,
    massGrams: String,
    mealType: MealType,
    onMassChange: (String) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val mass = massGrams.toDoubleOrNull() ?: 0.0
    val calories = food.caloriesPer100g * mass / 100

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(food.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                food.brand?.let { Text(it, style = MaterialTheme.typography.bodySmall) }

                OutlinedTextField(
                    value = massGrams,
                    onValueChange = onMassChange,
                    label = { Text("Mass (grams)") },
                    trailingIcon = { Text("g", modifier = Modifier.padding(end = 12.dp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (mass > 0) {
                    Text("≈ %.0f kcal · P %.1fg · C %.1fg · F %.1fg".format(
                        calories,
                        food.proteinPer100g * mass / 100,
                        food.carbohydratesPer100g * mass / 100,
                        food.fatPer100g * mass / 100,
                    ), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }

                // Meal type selector
                Text("Meal", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER, MealType.SNACK).forEach { type ->
                        FilterChip(
                            selected = mealType == type,
                            onClick = { onMealTypeChange(type) },
                            label = { Text(type.name.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, enabled = massGrams.toDoubleOrNull()?.let { it > 0 } == true) {
                Text("Log Food")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
