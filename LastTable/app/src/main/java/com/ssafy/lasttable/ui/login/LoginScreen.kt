package com.ssafy.lasttable.ui.login

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.lasttable.R
import com.ssafy.lasttable.ui.theme.DarkGray
import com.ssafy.lasttable.ui.theme.EmailGray
import com.ssafy.lasttable.ui.theme.MainBrown

@Composable
fun LoginScreen(
    onGoogleLoginClick: () -> Unit = {},
    onEmailLoginClick: () -> Unit = {},
    onSignUpClick: () -> Unit = {},
    onInquiryClick: () -> Unit = {},
) {
    val brown = MainBrown
    val emailBtnGray = EmailGray

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1.2f))

            Text(
                text = "초밥으로 행복을 더하는 순간",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = brown
            )
            Spacer(Modifier.height(10.dp))

            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "App Logo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
            )

            Spacer(Modifier.weight(1.0f))

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val widthFraction = 0.8f

                val googlePainter = painterResource(id = R.drawable.ic_google_login)
                val ratio = remember(googlePainter) {
                    val w = googlePainter.intrinsicSize.width
                    val h = googlePainter.intrinsicSize.height
                    if (w > 0f && h > 0f) (w / h) else 6.5f
                }

                val buttonWidth: Dp = maxWidth * widthFraction
                val buttonHeight: Dp = buttonWidth / ratio

                val commonButtonModifier = Modifier
                    .width(buttonWidth)
                    .height(buttonHeight)

                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    SpeechBubble(
                        text = "3초만에 시작하기 🚀",
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    GoogleLoginImageButton(
                        buttonRes = R.drawable.ic_google_login,
                        onClick = onGoogleLoginClick,
                        modifier = commonButtonModifier,
                        corner = 0.dp
                    )

                    Spacer(Modifier.height(16.dp))

                    EmailLoginButton(
                        text = "이메일로 로그인",
                        onClick = onEmailLoginClick,
                        borderColor = emailBtnGray,
                        textColor = emailBtnGray,
                        modifier = commonButtonModifier
                    )
                }
            }

            Spacer(Modifier.weight(0.9f))

            BottomLinks(
                onSignUpClick = onSignUpClick,
                onInquiryClick = onInquiryClick,
                textColor = emailBtnGray
            )

            Spacer(Modifier.height(70.dp))
        }
    }
}

@Composable
fun GoogleLoginImageButton(
    @DrawableRes buttonRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    corner: Dp = 0.dp
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(corner),
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Image(
            painter = painterResource(id = buttonRes),
            contentDescription = "Google Login",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
    }
}

@Composable
private fun EmailLoginButton(
    text: String,
    onClick: () -> Unit,
    borderColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(5.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = textColor
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor) ,
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp)
        ) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Filled.Email,
                contentDescription = "Email",
                modifier = Modifier.size(26.dp),
                tint = textColor
            )
            Spacer(Modifier.width(40.dp))
            Text(
                text = text,
                fontSize = 16.sp,
                color = textColor
            )
        }
    }
}

@Composable
private fun BottomLinks(
    onSignUpClick: () -> Unit,
    onInquiryClick: () -> Unit,
    textColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        TextButton(onClick = { onSignUpClick() }) {
            Text("회원가입", color = textColor)
        }
        Text(" | ", color = textColor)
        TextButton(onClick = onInquiryClick) { Text("문의하기", color = textColor) }
    }
}

@Composable
fun SpeechBubble(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFFF0EAE6),
    textColor: Color = Color(0xFF2B2B2B)
) {
    // ✅ 둥실 애니메이션 (Y축으로 살짝 위아래)
    val infiniteTransition = rememberInfiniteTransition(label = "bubble")
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f, // 위로 10px
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetY"
    )

    Column(
        modifier = modifier.offset { IntOffset(0, offsetY.roundToInt()) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = backgroundColor,
            shadowElevation = 8.dp,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp)
        ) {
            Text(
                text = text,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        Canvas(modifier = Modifier.size(width = 18.dp, height = 10.dp)) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2f, size.height)
                close()
            }
            drawPath(path = path, color = backgroundColor)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun LoginScreenPreview() {
    Surface(color = Color.White) { LoginScreen() }
}
