package com.talipblnd.habittracker.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.ui.legal.LegalDocumentType
import com.talipblnd.habittracker.ui.locale.LanguageSwitcher
import com.talipblnd.habittracker.ui.locale.findActivity
import com.talipblnd.habittracker.ui.theme.HabitColors
import kotlinx.coroutines.launch
import kotlin.math.abs

private data class OnboardingPage(
    val titleRes: Int,
    val bodyRes: Int
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    onOpenLegal: (LegalDocumentType) -> Unit = {},
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val pageIndex by viewModel.pageIndex.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val authMessage by viewModel.authMessage.collectAsStateWithLifecycle()
    val finished by viewModel.finished.collectAsStateWithLifecycle()
    val languageMode by viewModel.languageMode.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val pages = remember {
        listOf(
            OnboardingPage(R.string.onboarding_page1_title, R.string.onboarding_page1_body),
            OnboardingPage(R.string.onboarding_page2_title, R.string.onboarding_page2_body),
            OnboardingPage(R.string.onboarding_page3_title, R.string.onboarding_page3_body)
        )
    }
    val pagerState = rememberPagerState(
        initialPage = pageIndex,
        pageCount = { OnboardingViewModel.PAGE_COUNT }
    )
    val isLastPage = pagerState.currentPage == OnboardingViewModel.PAGE_COUNT - 1
    val surfaceColor = MaterialTheme.colorScheme.surface
    val titleColor = MaterialTheme.colorScheme.onSurface
    val bodyColor = MaterialTheme.colorScheme.onSurfaceVariant
    val skyColor = onboardingSkyColorFor(
        currentPage = pagerState.currentPage,
        pageOffsetFraction = pagerState.currentPageOffsetFraction
    )

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }

    LaunchedEffect(pagerState.currentPage) {
        viewModel.onPageChanged(pagerState.currentPage)
    }

    LaunchedEffect(pageIndex) {
        if (pagerState.currentPage != pageIndex) {
            pagerState.animateScrollToPage(pageIndex)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceColor)
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceColor)
            .navigationBarsPadding()
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(skyColor),
            userScrollEnabled = !authBusy
        ) { page ->
            val pageOffset =
                (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val absOffset = abs(pageOffset).coerceIn(0f, 1f)
            val textParallaxPx = with(density) { pageOffset * -42.dp.toPx() }
            val textAlpha = (1f - absOffset * 1.25f).coerceIn(0f, 1f)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceColor)
            ) {
                OnboardingHeroScene(
                    page = page,
                    pageOffset = pageOffset,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.58f)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.42f)
                        .background(surfaceColor)
                        .padding(horizontal = 32.dp)
                        .graphicsLayer {
                            translationX = textParallaxPx
                            alpha = textAlpha
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(pages[page].titleRes),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 33.sp
                        ),
                        color = titleColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(pages[page].bodyRes),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            lineHeight = 24.sp
                        ),
                        color = bodyColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(surfaceColor)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = isLastPage,
                transitionSpec = {
                    (fadeIn(tween(240)) + slideInVertically(tween(260)) { it / 4 }) togetherWith
                        (fadeOut(tween(160)) + slideOutVertically(tween(180)) { -it / 6 })
                },
                label = "onboardingActions"
            ) { showLastPageCtas ->
                if (showLastPageCtas) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OnboardingPageIndicator(
                            currentPage = pagerState.currentPage,
                            pageCount = OnboardingViewModel.PAGE_COUNT,
                            onSelectPage = { target ->
                                if (!authBusy) {
                                    scope.launch { pagerState.animateScrollToPage(target) }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        if (authMessage != null) {
                            Text(
                                text = authMessage ?: stringResource(R.string.error_generic),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                        GoogleSignInButton(
                            busy = authBusy,
                            enabled = !authBusy && activity != null,
                            onClick = { activity?.let(viewModel::signInWithGoogle) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = { if (!authBusy) viewModel.continueWithoutAccount() },
                            enabled = !authBusy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.onboarding_continue_without_account),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        OnboardingLegalFooter(
                            enabled = !authBusy,
                            onOpenLegal = onOpenLegal
                        )
                    }
                } else {
                    OnboardingBottomBar(
                        currentPage = pagerState.currentPage,
                        pageCount = OnboardingViewModel.PAGE_COUNT,
                        onSkip = { viewModel.continueWithoutAccount() },
                        onPrev = {
                            scope.launch { viewModel.previousPage() }
                        },
                        onNext = {
                            scope.launch { viewModel.nextPage() }
                        },
                        onSelectPage = { target ->
                            scope.launch { pagerState.animateScrollToPage(target) }
                        }
                    )
                }
            }
        }
    }
        LanguageSwitcher(
            languageMode = languageMode,
            onSelect = viewModel::setLanguageMode,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 16.dp)
        )
    }
}

@Composable
private fun OnboardingBottomBar(
    currentPage: Int,
    pageCount: Int,
    onSkip: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSelectPage: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = if (currentPage == 0) onSkip else onPrev,
            modifier = Modifier.width(84.dp)
        ) {
            Text(
                text = stringResource(
                    if (currentPage == 0) R.string.onboarding_skip else R.string.onboarding_prev
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            OnboardingPageIndicator(
                currentPage = currentPage,
                pageCount = pageCount,
                onSelectPage = onSelectPage
            )
        }

        Button(
            onClick = onNext,
            modifier = Modifier
                .width(92.dp)
                .height(42.dp),
            shape = RoundedCornerShape(22.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 2.dp,
                pressedElevation = 4.dp
            )
        ) {
            Text(
                text = stringResource(R.string.onboarding_next),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun OnboardingPageIndicator(
    currentPage: Int,
    pageCount: Int,
    onSelectPage: (Int) -> Unit
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.outline

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = currentPage == index
            val width by animateDpAsState(
                targetValue = if (selected) 24.dp else 8.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "dotWidth"
            )
            val color by animateColorAsState(
                targetValue = if (selected) activeColor else inactiveColor,
                animationSpec = tween(220),
                label = "dotColor"
            )
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(RoundedCornerShape(50))
                    .background(color)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onSelectPage(index) }
            )
        }
    }
}

@Composable
private fun GoogleSignInButton(
    busy: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val containerColor = if (isDarkTheme) MaterialTheme.colorScheme.surfaceVariant else Color.White
    val contentColor = if (isDarkTheme) MaterialTheme.colorScheme.onSurface else Color(0xFF3C4043)
    val borderColor = if (isDarkTheme) MaterialTheme.colorScheme.outline else Color(0xFFDADCE0)

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = BorderStroke(1.dp, borderColor)
    ) {
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
                color = HabitColors.Primary
            )
        } else {
            Image(
                painter = painterResource(R.drawable.ic_google_g),
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.onboarding_sign_in_google),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun OnboardingLegalFooter(
    enabled: Boolean,
    onOpenLegal: (LegalDocumentType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(R.string.legal_onboarding_prefix),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.legal_privacy_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clickable(enabled = enabled) {
                        onOpenLegal(LegalDocumentType.PRIVACY_POLICY)
                    }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            )
            Text(
                text = "•",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.legal_terms_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clickable(enabled = enabled) {
                        onOpenLegal(LegalDocumentType.TERMS_OF_SERVICE)
                    }
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            )
        }
    }
}
