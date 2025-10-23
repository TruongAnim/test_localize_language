package com.truonganim.testlocalize.ui.language

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.truonganim.testlocalize.R
import com.truonganim.testlocalize.ui.base.BaseActivity
import com.truonganim.testlocalize.ui.theme.TestLocalizeTheme
import com.truonganim.testlocalize.utils.LocaleHelper

class LanguageActivity : BaseActivity() {

    private val viewModel: LanguageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TestLocalizeTheme {
                LanguageScreen(
                    viewModel = viewModel,
                    onLanguageSaved = {
                        Toast.makeText(
                            this,
                            getString(R.string.language_saved),
                            Toast.LENGTH_SHORT
                        ).show()
                        // Set result and finish to notify MainActivity
                        setResult(Activity.RESULT_OK)
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageScreen(
    viewModel: LanguageViewModel,
    onLanguageSaved: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onLanguageSaved()
            viewModel.resetSavedState()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.language_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        LanguageContent(
            modifier = Modifier.padding(innerPadding),
            selectedLanguage = uiState.selectedLanguage,
            onLanguageSelected = { viewModel.selectLanguage(it) },
            onSaveClicked = { viewModel.saveLanguage() }
        )
    }
}

@Composable
fun LanguageContent(
    modifier: Modifier = Modifier,
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onSaveClicked: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.language_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Language options
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LanguageOption(
                languageCode = LocaleHelper.LANGUAGE_ENGLISH,
                languageName = stringResource(R.string.language_english),
                isSelected = selectedLanguage == LocaleHelper.LANGUAGE_ENGLISH,
                onSelected = { onLanguageSelected(LocaleHelper.LANGUAGE_ENGLISH) }
            )
            
            LanguageOption(
                languageCode = LocaleHelper.LANGUAGE_VIETNAMESE,
                languageName = stringResource(R.string.language_vietnamese),
                isSelected = selectedLanguage == LocaleHelper.LANGUAGE_VIETNAMESE,
                onSelected = { onLanguageSelected(LocaleHelper.LANGUAGE_VIETNAMESE) }
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Save button
        Button(
            onClick = onSaveClicked,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = stringResource(R.string.save_button),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun LanguageOption(
    languageCode: String,
    languageName: String,
    isSelected: Boolean,
    onSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .selectable(
                selected = isSelected,
                onClick = onSelected,
                role = Role.RadioButton
            ),
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        tonalElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = null,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary
                )
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Text(
                text = languageName,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

