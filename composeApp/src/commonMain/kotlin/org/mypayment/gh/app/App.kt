package org.mypayment.gh.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.mypayment.gh.feature.account.presentation.AddAccountEffect
import org.mypayment.gh.feature.account.presentation.AddAccountScreen
import org.mypayment.gh.feature.account.presentation.AddAccountViewModel
import org.mypayment.gh.feature.auth.presentation.PhoneNumberEffect
import org.mypayment.gh.feature.auth.presentation.PhoneNumberScreen
import org.mypayment.gh.feature.auth.presentation.PhoneNumberViewModel
import org.mypayment.gh.feature.dashboard.presentation.DashboardScreen
import org.mypayment.gh.feature.dashboard.presentation.DashboardViewModel
import org.mypayment.gh.feature.request.presentation.CreateRequestIntent
import org.mypayment.gh.feature.request.presentation.CreateRequestViewModel
import org.mypayment.gh.feature.share.platform.ClipboardManager
import org.mypayment.gh.feature.share.platform.FileManager
import org.mypayment.gh.feature.share.platform.ShareManager
import org.mypayment.gh.feature.share.presentation.SharePaymentIntent
import org.mypayment.gh.feature.share.presentation.SharePaymentScreenWrapper
import org.mypayment.gh.feature.share.presentation.SharePaymentViewModel
import org.mypayment.gh.feature.verification.presentation.VerificationEffect
import org.mypayment.gh.feature.verification.presentation.VerificationIntent
import org.mypayment.gh.feature.verification.presentation.VerificationScreen
import org.mypayment.gh.feature.verification.presentation.VerificationViewModel

// Navigation Routes
@Serializable
object PhoneNumberRoute

@Serializable
data class VerificationRoute(val phoneNumber: String,val requestId: String)

@Serializable
object DashboardRoute

@Serializable
object AddAccountRoute

@Serializable
data class SharePaymentRoute(val id: String,
                             val amount: String,
                             val allowPayerAmount: Boolean,
                             val description: String,
                             val accountId: Long,
                             val paymentLink: String)

@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()

        AppNavHost(
            navController = navController,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = PhoneNumberRoute,
        modifier = modifier
    ) {
        // Phone Number Entry Screen
        composable<PhoneNumberRoute> {
            val viewModel = koinViewModel<PhoneNumberViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()

            // Handle navigation effects
            LaunchedEffect(Unit) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        is PhoneNumberEffect.NavigateToVerification -> {
                            navController.navigate(VerificationRoute(effect.phoneNumber,effect.requestId)) {
                                // Don't add to back stack if you don't want users going back
                                // launchSingleTop = true
                            }
                        }
                    }
                }
            }


            PhoneNumberScreen(
                state = state,
                effect = viewModel.effect,
                commonEffect = viewModel.commonEffect,
                onNavigateToVerification = { phoneNumber,requestId ->
                    navController.navigate(VerificationRoute(phoneNumber, requestId ))
                },
                action = viewModel::sendIntent
            )
        }

        // Verification Screen
        composable<VerificationRoute> { backStackEntry ->
            val args = backStackEntry.toRoute<VerificationRoute>()
            val viewModel = koinViewModel<VerificationViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()

            // Set phone number from navigation args
            LaunchedEffect(args.phoneNumber) {
                viewModel.sendIntent(VerificationIntent.Initialize(phoneNumber = args.phoneNumber, requestId = args.requestId))
            }

            // Handle navigation effects
            LaunchedEffect(Unit) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        is VerificationEffect.NavigateToAddAccount -> {
                            navController.navigate(AddAccountRoute) {
                                // Clear back stack so user can't go back
                                popUpTo(PhoneNumberRoute) { inclusive = true }
                            }
                        }
                        is VerificationEffect.NavigateToDashboard -> {
                            navController.navigate(DashboardRoute) {
                                // Clear back stack so user can't go back
                                popUpTo(PhoneNumberRoute) { inclusive = true }
                            }
                        }
                        is VerificationEffect.ShowResendSuccess -> {
                            // Show success message
                            println("Resend success")
                        }
                    }
                }
            }

            VerificationScreen(
                state = state,
                effect = viewModel.effect,
                commonEffect = viewModel.commonEffect,
                action = viewModel::sendIntent,
                onVerificationSuccess = { isNewUser ->
                    if (isNewUser) {
                        navController.navigate(AddAccountRoute) {
                            popUpTo(PhoneNumberRoute) { inclusive = true }
                        }
                    } else {
                        navController.navigate(DashboardRoute) {
                            popUpTo(PhoneNumberRoute) { inclusive = true }
                        }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }


        composable<DashboardRoute> {
            val viewModel = koinViewModel<DashboardViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()

            Scaffold(
                contentWindowInsets = WindowInsets.statusBars
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    DashboardScreen(
                        state = state,
                        effect = viewModel.effect,
                        commonEffect = viewModel.commonEffect,
                        action = viewModel::sendIntent,
                        onNavigateToAddAccount = {
                            navController.navigate(AddAccountRoute)
                        },
                        onNavigateToShare = { requestId,amount,allowPayerAmount,description,accountId,paymentLink ->
                            println("********************************************************: requestId:${requestId}")
                            navController.navigate(SharePaymentRoute(
                                id = requestId,
                                amount = amount,
                                allowPayerAmount = allowPayerAmount,
                                description = description,
                                accountId = accountId,
                                paymentLink = paymentLink
                            ))
                        }
                    )
                }
            }
        }


        composable<AddAccountRoute> {
            val viewModel = koinViewModel<AddAccountViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()

            // Get the Dashboard ViewModel from the back stack
            val dashboardEntry = remember(navController) {
                navController.getBackStackEntry(DashboardRoute)
            }

            val createRequestViewModel = koinViewModel<CreateRequestViewModel>(
                viewModelStoreOwner = dashboardEntry
            )

            // Listen for AccountAdded effect and send to Dashboard
            LaunchedEffect(Unit) {
                viewModel.effect.collect { effect ->
                    when (effect) {
                        AddAccountEffect.NavigateBack -> {
                            navController.popBackStack()
                        }
                        is AddAccountEffect.AccountAdded -> {
                            createRequestViewModel.sendIntent(CreateRequestIntent.OnAccountAdded(effect.account))
                        }
                        else -> {}
                    }
                }
            }

            AddAccountScreen(
                state = state,
                commonEffect = viewModel.commonEffect,
                action = viewModel::sendIntent,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }


        composable<SharePaymentRoute> { backStackEntry ->
            val args = backStackEntry.toRoute<SharePaymentRoute>()
            val viewModel = koinViewModel<SharePaymentViewModel>()
            val state by viewModel.state.collectAsStateWithLifecycle()

            val clipboardManager = koinInject<ClipboardManager>()
            val shareManager = koinInject<ShareManager>()
            val fileManager = koinInject<FileManager>()

            // Set phone number from navigation args
            LaunchedEffect(args) {
                viewModel.sendIntent(SharePaymentIntent.Initialize(
                    accountId = args.accountId,
                    id = args.id,
                    amount =  args.amount,
                    allowPayerAmount = args.allowPayerAmount,
                    description =  args.description,
                    paymentLink =  args.paymentLink
                ))
            }

            SharePaymentScreenWrapper(
                state = state,
                effect = viewModel.effect,
                commonEffect = viewModel.commonEffect,
                action = viewModel::sendIntent,
                clipboardManager = clipboardManager,
                shareManager = shareManager,
                fileManager = fileManager,
                onNavigateBack = {
                    navController.popBackStack()
                },
                modifier = Modifier
            )
        }
    }
}


