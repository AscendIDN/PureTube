package ui.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puretube.R
import ui.theme.InterFont

private val PureWhite = Color(0xFFFFFFFF)
private val FieldFillLight = Color(0xFFF6F6F6)
private val BorderLight = Color(0xFFE2E2E2)
private val TextPrimaryLight = Color(0xFF0F0F0F)
private val TextSecondaryLight = Color(0xFF606060)
private val TextMutedLight = Color(0xFF9A9A9A)
private val AccentRed = Color(0xFFE53935)
private val AccentRedSoft = Color(0xFFFFEBEE)

@Composable
fun LoginScreen(
    onLoginSuccess: (email: String) -> Unit = {},
    onSwitchToSignUpClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
    onContinueWithAccountClick: () -> Unit = {},
    onContinueWithPhoneClick: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    fun submitLogin() {
        val cleanEmail = email.trim()

        emailError = when {
            cleanEmail.isBlank() -> "Email wajib diisi."
            !cleanEmail.contains("@") || !cleanEmail.substringAfter("@", "").contains(".") ->
                "Masukkan alamat email yang valid."
            else -> null
        }
        passwordError = if (password.length < 6) "Password minimal 6 karakter." else null

        if (emailError == null && passwordError == null) {
            focusManager.clearFocus()
            onLoginSuccess(cleanEmail)
        }
    }

    @Composable
    fun loginFieldColors(hasError: Boolean) = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = if (hasError) AccentRedSoft.copy(alpha = 0.25f) else FieldFillLight,
        unfocusedContainerColor = if (hasError) AccentRedSoft.copy(alpha = 0.22f) else FieldFillLight,
        errorContainerColor = AccentRedSoft.copy(alpha = 0.35f),
        focusedBorderColor = if (hasError) AccentRed else Color.Transparent,
        unfocusedBorderColor = if (hasError) AccentRed else Color.Transparent,
        errorBorderColor = AccentRed,
        focusedTextColor = TextPrimaryLight,
        unfocusedTextColor = TextPrimaryLight,
        errorTextColor = TextPrimaryLight,
        cursorColor = AccentRed
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome Back",
            fontFamily = InterFont,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            color = TextPrimaryLight,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Log in to PureTube and experience smarter,\nseamless video streaming.",
            fontFamily = InterFont,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = TextSecondaryLight,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Email address
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Email address",
                fontFamily = InterFont,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = TextPrimaryLight
            )
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = null
                },
                placeholder = {
                    Text(
                        text = "Enter your email",
                        fontFamily = InterFont,
                        fontSize = 14.sp,
                        color = TextMutedLight
                    )
                },
                isError = emailError != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = loginFieldColors(emailError != null),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            )
            if (emailError != null) {
                Text(
                    text = emailError!!,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = AccentRed,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Password
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Password",
                fontFamily = InterFont,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = TextPrimaryLight
            )
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = null
                },
                placeholder = {
                    Text(
                        text = "••••••",
                        fontFamily = InterFont,
                        fontSize = 14.sp,
                        color = TextMutedLight
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Image(
                            painter = painterResource(
                                id = if (passwordVisible) R.drawable.blind else R.drawable.visibility
                            ),
                            contentDescription = if (passwordVisible) "Sembunyikan password" else "Tampilkan password",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                isError = passwordError != null,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { submitLogin() }
                ),
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = loginFieldColors(passwordError != null),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            )
            if (passwordError != null) {
                Text(
                    text = passwordError!!,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = AccentRed,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Forgot password?",
            fontFamily = InterFont,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = TextPrimaryLight,
            modifier = Modifier.clickable(onClick = onForgotPasswordClick)
        )

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = { submitLogin() },
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentRed,
                contentColor = PureWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Log in",
                fontFamily = InterFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = PureWhite
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = 1.dp,
                color = BorderLight
            )
            Text(
                text = "Or",
                fontFamily = InterFont,
                fontSize = 13.sp,
                color = TextSecondaryLight
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = 1.dp,
                color = BorderLight
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedButton(
            onClick = onContinueWithAccountClick,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, BorderLight),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = PureWhite,
                contentColor = TextPrimaryLight
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Continue with Account",
                fontFamily = InterFont,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = TextPrimaryLight
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onContinueWithPhoneClick,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, BorderLight),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = PureWhite,
                contentColor = TextPrimaryLight
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Phone,
                    contentDescription = null,
                    tint = TextPrimaryLight,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Continue with Phone",
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = TextPrimaryLight
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = TextSecondaryLight, fontWeight = FontWeight.Normal)) {
                    append("Don't have an account? ")
                }
                withStyle(SpanStyle(color = TextPrimaryLight, fontWeight = FontWeight.Bold)) {
                    append("Sign up")
                }
            },
            fontFamily = InterFont,
            fontSize = 13.sp,
            modifier = Modifier.clickable(onClick = onSwitchToSignUpClick)
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLoginScreen() {
    MaterialTheme {
        LoginScreen()
    }
}
