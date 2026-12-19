package com.catchu.app.feature.auth

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.catchu.app.R
import com.catchu.app.core.designsystem.component.CatchUTopAppBar
import com.catchu.app.core.designsystem.component.PlaceholderContent
import com.catchu.app.core.designsystem.theme.CatchUTheme

/** Placeholder until Day 6 (Google via Credential Manager) and Day 7 (Facebook Login). */
@Composable
fun SocialSignInScreen(onNavigateBack: () -> Unit, viewModel: PlaceholderSignInViewModel = hiltViewModel()) {
    val failed by viewModel.failed.collectAsStateWithLifecycle()
    SocialSignInContent(
        failed = failed,
        onGoogle = viewModel::signInWithGoogle,
        onFacebook = viewModel::signInWithFacebook,
        onNavigateBack = onNavigateBack
    )
}

@Composable
fun SocialSignInContent(
    failed: Boolean,
    onGoogle: () -> Unit,
    onFacebook: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CatchUTopAppBar(title = stringResource(R.string.auth_social_title), onNavigateBack = onNavigateBack)
        }
    ) { innerPadding ->
        PlaceholderContent(
            title = stringResource(R.string.auth_social_title),
            description = stringResource(R.string.auth_social_description),
            modifier = Modifier.padding(innerPadding)
        ) {
            OutlinedButton(onClick = onGoogle) { Text(text = stringResource(R.string.auth_social_google)) }
            OutlinedButton(onClick = onFacebook) { Text(text = stringResource(R.string.auth_social_facebook)) }
            if (failed) SignInError()
        }
    }
}

@Composable
internal fun SignInError() {
    Text(text = stringResource(R.string.auth_sign_in_error), color = MaterialTheme.colorScheme.error)
}

@Preview
@Composable
private fun SocialSignInScreenPreview() {
    CatchUTheme { SocialSignInContent(failed = true, onGoogle = {}, onFacebook = {}, onNavigateBack = {}) }
}
