package com.mypayment.gh.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import org.jetbrains.compose.resources.painterResource
import paymentapp.core.designsystem.generated.resources.Res
import paymentapp.core.designsystem.generated.resources.arrow_down
import paymentapp.core.designsystem.generated.resources.arrow_left
import paymentapp.core.designsystem.generated.resources.arrow_up
import paymentapp.core.designsystem.generated.resources.bell
import paymentapp.core.designsystem.generated.resources.card
import paymentapp.core.designsystem.generated.resources.check
import paymentapp.core.designsystem.generated.resources.check_circle
import paymentapp.core.designsystem.generated.resources.clock
import paymentapp.core.designsystem.generated.resources.copy
import paymentapp.core.designsystem.generated.resources.expand_down
import paymentapp.core.designsystem.generated.resources.expand_up
import paymentapp.core.designsystem.generated.resources.ic_file
import paymentapp.core.designsystem.generated.resources.ic_plus
import paymentapp.core.designsystem.generated.resources.mobile
import paymentapp.core.designsystem.generated.resources.phone
import paymentapp.core.designsystem.generated.resources.qr_code
import paymentapp.core.designsystem.generated.resources.send
import paymentapp.core.designsystem.generated.resources.info
import paymentapp.core.designsystem.generated.resources.search
import paymentapp.core.designsystem.generated.resources.settings
import paymentapp.core.designsystem.generated.resources.shield
import paymentapp.core.designsystem.generated.resources.user

object MLinkIcons {

    val Send: @Composable () -> Painter = { painterResource(Res.drawable.send) }
    val Phone: @Composable () -> Painter = { painterResource(Res.drawable.phone) }
    val CreditCard: @Composable () -> Painter = { painterResource(Res.drawable.card) }
    val Mobile: @Composable () -> Painter = { painterResource(Res.drawable.mobile) }
    val ArrowLeft: @Composable () -> Painter = { painterResource(Res.drawable.arrow_left) }
    val Plus: @Composable () -> Painter = { painterResource(Res.drawable.ic_plus) }
    val ArrowUp: @Composable () -> Painter = { painterResource(Res.drawable.arrow_up) }
    val ArrowDown: @Composable () -> Painter = { painterResource(Res.drawable.arrow_down) }
    val ExpandDown: @Composable () -> Painter = { painterResource(Res.drawable.expand_down) }
    val ExpandUp: @Composable () -> Painter = { painterResource(Res.drawable.expand_up) }
    val Clock: @Composable () -> Painter = { painterResource(Res.drawable.clock) }
    val History: @Composable () -> Painter = { painterResource(Res.drawable.clock) }
    val CheckCircle: @Composable () -> Painter = { painterResource(Res.drawable.check_circle) }
    val Check: @Composable () -> Painter = { painterResource(Res.drawable.check) }
    val User: @Composable () -> Painter = { painterResource(Res.drawable.user) }
    val Bell: @Composable () -> Painter = { painterResource(Res.drawable.bell) }
    val Shield: @Composable () -> Painter = { painterResource(Res.drawable.shield) }
    val Settings: @Composable () -> Painter = { painterResource(Res.drawable.settings) }
    val QRCode: @Composable () -> Painter = { painterResource(Res.drawable.qr_code) }
    val Copy: @Composable () -> Painter = { painterResource(Res.drawable.copy) }
    val Download: @Composable () -> Painter = { painterResource(Res.drawable.ic_file) }
    val Info: @Composable () -> Painter = { painterResource(Res.drawable.info) }
    val Search: @Composable () -> Painter = { painterResource(Res.drawable.search) }
    val Close: @Composable () -> Painter = { painterResource(Res.drawable.arrow_left) }
}
