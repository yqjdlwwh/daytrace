package com.schedule.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schedule.app.R
import com.schedule.app.data.SupabaseProvider
import com.schedule.app.data.SupabaseCategoryRepository
import com.schedule.app.domain.model.Category
import com.schedule.app.ui.theme.ScheduleTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagementScreen(
    authTokenStore: com.schedule.app.data.auth.AuthTokenStore? = null,
    onBack: () -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    val useMockMode = isPreview || !SupabaseProvider.hasCloudConfig() || authTokenStore == null
    val categoryRepository = remember(authTokenStore) {
        authTokenStore?.let { SupabaseCategoryRepository(it) }
    }
    val scope = rememberCoroutineScope()
    var categories by remember { mutableStateOf(emptyList<Category>()) }
    var formState by remember { mutableStateOf(CategoryFormState()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    fun reloadCategories() {
        scope.launch {
            isLoading = true
            categoryRepository?.fetchCategories()
                ?.onSuccess {
                    categories = visibleCategories(it)
                    errorMessage = null
                }
                ?.onFailure {
                    errorMessage = it.message
                    categories = emptyList()
                }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        if (useMockMode) {
            categories = previewCategoryList
            formState = CategoryFormState(name = "项目", color = "#8FA3B0")
            errorMessage = null
            isLoading = false
        } else {
            reloadCategories()
        }
    }

    Scaffold(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(stringResource(R.string.category_management_title), style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                        Text("分类系统也同步到新的 iOS 原型风格", style = androidx.compose.material3.MaterialTheme.typography.labelMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = androidx.compose.foundation.shape.CircleShape,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            androidx.compose.foundation.layout.Box(modifier = Modifier.padding(10.dp)) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("统一分类入口", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                            Text("颜色、名称和排序会直接影响待办和四象限里的视觉层次。", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                Card(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = formState.name,
                            onValueChange = {
                                formState = formState.copy(name = it)
                                errorMessage = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.category_management_name_label)) },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = formState.color,
                            onValueChange = {
                                formState = formState.copy(color = it)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.category_management_color_label)) },
                            singleLine = true
                        )
                        if (!errorMessage.isNullOrBlank()) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                            )
                        }
                        Button(
                            onClick = {
                                when {
                                    !formState.isReadyToSave() -> errorMessage = formState.validationMessage()
                                    else -> {
                                        if (useMockMode) {
                                            val nextSortOrder = nextCategorySortOrder(categories)
                                            categories = categories + formState.toCategory(
                                                id = buildCategoryId(formState.name, categories),
                                                sortOrder = nextSortOrder
                                            )
                                            formState = CategoryFormState()
                                            errorMessage = null
                                            return@Button
                                        }
                                        scope.launch {
                                            isSaving = true
                                            val nextSortOrder = nextCategorySortOrder(categories)
                                            val category = formState.toCategory(
                                                id = buildCategoryId(formState.name, categories),
                                                sortOrder = nextSortOrder
                                            )
                                            categoryRepository?.saveCategory(category)
                                                ?.onSuccess {
                                                    formState = CategoryFormState()
                                                    errorMessage = null
                                                    reloadCategories()
                                                }
                                                ?.onFailure {
                                                    errorMessage = it.message
                                                }
                                            isSaving = false
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSaving,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(stringResource(R.string.category_management_add))
                        }
                    }
                }
            }

            if (categories.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.category_management_empty_hint),
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(categories) { category ->
                Card(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            val swatchColor = runCatching { Color(android.graphics.Color.parseColor(category.color ?: "#8FA3B0")) }
                                .getOrElse { Color(0xFF8FA3B0) }
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                    .background(swatchColor)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                            Column {
                                Text(category.name, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "#${category.sortOrder}",
                                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                if (useMockMode) {
                                    categories = categories.filterNot { it.id == category.id }
                                    return@OutlinedButton
                                }
                                scope.launch {
                                    categoryRepository?.deleteCategory(category.id)
                                        ?.onSuccess { reloadCategories() }
                                        ?.onFailure { errorMessage = it.message }
                                }
                            },
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                        ) {
                            Icon(Icons.Outlined.Delete, contentDescription = null)
                            Text(
                                text = stringResource(R.string.category_management_delete),
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
                ) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        }
    }
}

private fun buildCategoryId(name: String, categories: List<Category>): String {
    val normalized = name.trim().lowercase()
        .replace(Regex("\\s+"), "-")
        .replace(Regex("[^a-z0-9\\u4e00-\\u9fa5-]+"), "")
    val base = if (normalized.isBlank()) "category" else normalized
    val existingIds = categories.map { it.id }.toSet()

    var candidate = base
    var suffix = 1
    while (candidate in existingIds) {
        candidate = "$base-$suffix"
        suffix += 1
    }
    return candidate
}

private val previewCategoryList = emptyList<Category>()

@Preview(showBackground = true, widthDp = 420, heightDp = 920)
@Composable
private fun CategoryManagementScreenPreview() {
    ScheduleTheme {
        CategoryManagementScreen()
    }
}
