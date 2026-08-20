package com.schedule.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.schedule.app.data.SupabaseProvider
import com.schedule.app.data.auth.AuthSubmitResult
import com.schedule.app.data.auth.AuthTokenStore
import com.schedule.app.data.auth.SupabaseAuthRepository
import com.schedule.app.data.auth.isEmailConfirmationRequiredMessage
import com.schedule.app.data.auth.interpretAuthResponse
import com.schedule.app.data.auth.shouldThrottleAuthSubmit
import com.schedule.app.data.auth.validateLoginInput
import com.schedule.app.data.auth.validateSignUpInput
import kotlinx.coroutines.launch

@Composable
fun LoginDialog(
    authTokenStore: AuthTokenStore,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showResetPasswordDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<AuthStatusMessage?>(null) }
    var lastSubmitAt by remember { mutableLongStateOf(0L) }
    val scope = rememberCoroutineScope()
    val authRepository = remember {
        SupabaseAuthRepository(SupabaseProvider.url, SupabaseProvider.publishableKey)
    }

    AuthDialogScaffold(
        title = "",
        subtitle = "登录后同步任务、分类和云端设置",
        primaryLabel = "登录",
        loadingLabel = "登录中",
        isLoading = isLoading,
        statusMessage = statusMessage,
        onDismiss = onDismiss,
        onSubmit = {
            val now = System.currentTimeMillis()
            if (shouldThrottleAuthSubmit(lastSubmitAt, now)) {
                statusMessage = AuthStatusMessage("操作太快了，请稍后再试")
                return@AuthDialogScaffold
            }
            validateLoginInput(email, password)?.let {
                statusMessage = AuthStatusMessage(it)
                return@AuthDialogScaffold
            }

            lastSubmitAt = now
            isLoading = true
            statusMessage = null
            scope.launch {
                authRepository.signIn(email, password)
                    .onSuccess { response ->
                        when (val result = interpretAuthResponse(response, "登录失败，请检查邮箱和密码")) {
                            is AuthSubmitResult.SignedIn -> {
                                authTokenStore.saveTokens(
                                    result.accessToken,
                                    result.refreshToken,
                                    result.userId,
                                    result.email,
                                    result.nickname
                                )
                                onSuccess()
                            }

                            is AuthSubmitResult.Message -> {
                                statusMessage = AuthStatusMessage(result.text, result.isSuccess)
                            }
                        }
                    }
                    .onFailure { error ->
                        statusMessage = AuthStatusMessage(error.message ?: "网络连接异常，请稍后再试")
                    }
                isLoading = false
            }
        }
    ) {
        AuthEmailField(
            value = email,
            onValueChange = {
                email = it
                statusMessage = null
            }
        )
        AuthPasswordField(
            label = "密码",
            value = password,
            isVisible = passwordVisible,
            onVisibilityChange = { passwordVisible = !passwordVisible },
            onValueChange = {
                password = it
                statusMessage = null
            }
        )
        TextButton(
            onClick = { showResetPasswordDialog = true },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("忘记密码？")
        }
    }

    if (showResetPasswordDialog) {
        ResetPasswordDialog(
            initialEmail = email,
            onDismiss = { showResetPasswordDialog = false }
        )
    }
}

@Composable
fun SignUpDialog(
    authTokenStore: AuthTokenStore,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<AuthStatusMessage?>(null) }
    var lastSubmitAt by remember { mutableLongStateOf(0L) }
    val scope = rememberCoroutineScope()
    val authRepository = remember {
        SupabaseAuthRepository(SupabaseProvider.url, SupabaseProvider.publishableKey)
    }

    AuthDialogScaffold(
        title = "创建账号",
        subtitle = "只需邮箱和密码。注册成功后会自动登录。",
        primaryLabel = "注册并登录",
        loadingLabel = "注册中",
        isLoading = isLoading,
        statusMessage = statusMessage,
        onDismiss = onDismiss,
        onSubmit = {
            val now = System.currentTimeMillis()
            if (shouldThrottleAuthSubmit(lastSubmitAt, now)) {
                statusMessage = AuthStatusMessage("操作太快了，请稍后再试")
                return@AuthDialogScaffold
            }
            validateSignUpInput(email, password, confirmPassword)?.let {
                statusMessage = AuthStatusMessage(it)
                return@AuthDialogScaffold
            }

            lastSubmitAt = now
            isLoading = true
            statusMessage = null
            scope.launch {
                authRepository.signUp(email, password)
                    .onSuccess { response ->
                        val signUpResult = interpretAuthResponse(response, "注册失败，请稍后再试")
                        val result = if (signUpResult is AuthSubmitResult.Message && signUpResult.isSuccess) {
                            authRepository.signIn(email, password)
                                .getOrElse { response }
                                .let {
                                    interpretAuthResponse(
                                        it,
                                        "注册已提交，但当前 Supabase 仍要求邮箱验证。请在 Supabase 关闭 Confirm email 后再试。"
                                    )
                                }
                        } else {
                            signUpResult
                        }

                        val resolvedResult = if (
                            result is AuthSubmitResult.Message &&
                            signUpResult is AuthSubmitResult.Message &&
                            signUpResult.isSuccess &&
                            isEmailConfirmationRequiredMessage(result.text)
                        ) {
                            AuthSubmitResult.Message(
                                "当前项目应为注册后直接登录，但 Supabase 仍开启了 Confirm email。请到 Supabase Dashboard 的 Authentication 配置里关闭 Confirm email 后重试。"
                            )
                        } else {
                            result
                        }

                        when (resolvedResult) {
                            is AuthSubmitResult.SignedIn -> {
                                authTokenStore.saveTokens(
                                    resolvedResult.accessToken,
                                    resolvedResult.refreshToken,
                                    resolvedResult.userId,
                                    resolvedResult.email,
                                    nickname
                                )
                                onSuccess()
                            }

                            is AuthSubmitResult.Message -> {
                                statusMessage = AuthStatusMessage(resolvedResult.text, resolvedResult.isSuccess)
                            }
                        }
                    }
                    .onFailure { error ->
                        statusMessage = AuthStatusMessage(error.message ?: "网络连接异常，请稍后再试")
                    }
                isLoading = false
            }
        }
    ) {
        AuthNicknameField(
            value = nickname,
            onValueChange = {
                nickname = it
                statusMessage = null
            }
        )
        AuthEmailField(
            value = email,
            onValueChange = {
                email = it
                statusMessage = null
            }
        )
        AuthPasswordField(
            label = "密码",
            value = password,
            isVisible = passwordVisible,
            onVisibilityChange = { passwordVisible = !passwordVisible },
            onValueChange = {
                password = it
                statusMessage = null
            }
        )
        Text(
            text = "至少 6 位字符，建议混合字母和数字",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp)
        )
        AuthPasswordField(
            label = "确认密码",
            value = confirmPassword,
            isVisible = confirmPasswordVisible,
            onVisibilityChange = { confirmPasswordVisible = !confirmPasswordVisible },
            onValueChange = {
                confirmPassword = it
                statusMessage = null
            }
        )
    }
}

@Composable
fun ChangePasswordDialog(
    authTokenStore: AuthTokenStore,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<AuthStatusMessage?>(null) }
    val scope = rememberCoroutineScope()
    val authRepository = remember {
        SupabaseAuthRepository(SupabaseProvider.url, SupabaseProvider.publishableKey)
    }

    AuthDialogScaffold(
        title = "修改密码",
        subtitle = "新密码保存后，下次登录请使用新密码。",
        primaryLabel = "保存新密码",
        loadingLabel = "保存中",
        isLoading = isLoading,
        statusMessage = statusMessage,
        onDismiss = onDismiss,
        onSubmit = {
            validateSignUpInput(authTokenStore.getUserEmail().orEmpty(), password, confirmPassword)?.let {
                statusMessage = AuthStatusMessage(it)
                return@AuthDialogScaffold
            }
            val accessToken = authTokenStore.getAccessToken()
            if (accessToken.isNullOrBlank()) {
                statusMessage = AuthStatusMessage("登录已过期，请重新登录后再修改密码")
                return@AuthDialogScaffold
            }

            isLoading = true
            statusMessage = null
            scope.launch {
                authRepository.updatePassword(accessToken, password)
                    .onSuccess {
                        statusMessage = AuthStatusMessage("密码已更新", isSuccess = true)
                    }
                    .onFailure { error ->
                        statusMessage = AuthStatusMessage(error.message ?: "修改密码失败，请稍后再试")
                    }
                isLoading = false
            }
        }
    ) {
        AuthPasswordField(
            label = "新密码",
            value = password,
            isVisible = passwordVisible,
            onVisibilityChange = { passwordVisible = !passwordVisible },
            onValueChange = {
                password = it
                statusMessage = null
            }
        )
        AuthPasswordField(
            label = "确认新密码",
            value = confirmPassword,
            isVisible = confirmPasswordVisible,
            onVisibilityChange = { confirmPasswordVisible = !confirmPasswordVisible },
            onValueChange = {
                confirmPassword = it
                statusMessage = null
            }
        )
    }
}

@Composable
fun ResetPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit
) {
    var email by remember { mutableStateOf(initialEmail.trim()) }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<AuthStatusMessage?>(null) }
    var lastSubmitAt by remember { mutableLongStateOf(0L) }
    var resetStep by remember { mutableStateOf(1) }
    var verifiedAccessToken by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val authRepository = remember {
        SupabaseAuthRepository(SupabaseProvider.url, SupabaseProvider.publishableKey)
    }

    AuthDialogScaffold(
        title = "重置密码",
        subtitle = when (resetStep) {
            1 -> "输入邮箱后，我们会发送 8 位验证码。"
            2 -> "输入邮箱收到的 8 位验证码。"
            else -> "验证码已通过，请设置新密码。"
        },
        primaryLabel = when (resetStep) {
            1 -> "发送验证码"
            2 -> "验证验证码"
            else -> "保存新密码"
        },
        loadingLabel = "处理中",
        isLoading = isLoading,
        statusMessage = statusMessage,
        onDismiss = onDismiss,
        onSubmit = {
            val now = System.currentTimeMillis()
            if (shouldThrottleAuthSubmit(lastSubmitAt, now)) {
                statusMessage = AuthStatusMessage("操作太快了，请稍后再试")
                return@AuthDialogScaffold
            }
            lastSubmitAt = now

            when (resetStep) {
                1 -> {
                    validateRecoveryEmail(email)?.let {
                        statusMessage = AuthStatusMessage(it)
                        return@AuthDialogScaffold
                    }
                    isLoading = true
                    statusMessage = null
                    scope.launch {
                        authRepository.sendPasswordRecoveryCode(email)
                            .onSuccess {
                                statusMessage = AuthStatusMessage("验证码已发送，请查看邮箱。", isSuccess = true)
                                code = ""
                                resetStep = 2
                            }
                            .onFailure { error ->
                                statusMessage = AuthStatusMessage(error.message ?: "发送验证码失败，请稍后再试")
                            }
                        isLoading = false
                    }
                }

                2 -> {
                    validateRecoveryCode(code)?.let {
                        statusMessage = AuthStatusMessage(it)
                        return@AuthDialogScaffold
                    }
                    isLoading = true
                    statusMessage = null
                    scope.launch {
                        authRepository.verifyPasswordRecoveryCode(email, code)
                            .onSuccess { response ->
                                response.error?.displayMessage?.takeIf { it.isNotBlank() }?.let {
                                    statusMessage = AuthStatusMessage(it)
                                } ?: run {
                                    val accessToken = response.accessToken
                                    if (accessToken.isNullOrBlank()) {
                                        statusMessage = AuthStatusMessage("验证码已通过，但服务未返回重置凭证，请重新发送验证码。")
                                    } else {
                                        verifiedAccessToken = accessToken
                                        resetStep = 3
                                        statusMessage = AuthStatusMessage("验证成功，请设置新密码。", isSuccess = true)
                                    }
                                }
                            }
                            .onFailure { error ->
                                statusMessage = AuthStatusMessage(error.message ?: "验证码校验失败，请稍后再试")
                            }
                        isLoading = false
                    }
                }

                else -> {
                    validateSignUpInput(email, password, confirmPassword)?.let {
                        statusMessage = AuthStatusMessage(it)
                        return@AuthDialogScaffold
                    }
                    val accessToken = verifiedAccessToken
                    if (accessToken.isNullOrBlank()) {
                        statusMessage = AuthStatusMessage("验证已过期，请重新获取验证码。")
                        verifiedAccessToken = null
                        resetStep = 1
                        code = ""
                        return@AuthDialogScaffold
                    }
                    isLoading = true
                    statusMessage = null
                    scope.launch {
                        authRepository.updatePassword(accessToken, password)
                            .onSuccess {
                                statusMessage = AuthStatusMessage("密码已更新，请使用新密码登录。", isSuccess = true)
                            }
                            .onFailure { error ->
                                statusMessage = AuthStatusMessage(error.message ?: "重置密码失败，请稍后再试")
                            }
                        isLoading = false
                    }
                }
            }
        }
    ) {
        AuthEmailField(
            value = email,
            onValueChange = {
                email = it
                verifiedAccessToken = null
                resetStep = 1
                code = ""
                statusMessage = null
            }
        )
        if (resetStep >= 2) {
            OutlinedTextField(
                value = code.trim(),
                onValueChange = {
                    code = it.filter(Char::isDigit).take(8)
                    verifiedAccessToken = null
                    if (resetStep > 2) resetStep = 2
                    statusMessage = null
                },
                label = { Text("8 位验证码") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (resetStep >= 3) {
            AuthPasswordField(
                label = "新密码",
                value = password,
                isVisible = passwordVisible,
                onVisibilityChange = { passwordVisible = !passwordVisible },
                onValueChange = {
                    password = it
                    statusMessage = null
                }
            )
            AuthPasswordField(
                label = "确认新密码",
                value = confirmPassword,
                isVisible = confirmPasswordVisible,
                onVisibilityChange = { confirmPasswordVisible = !confirmPasswordVisible },
                onValueChange = {
                    confirmPassword = it
                    statusMessage = null
                }
            )
        }
    }
}

private data class AuthStatusMessage(
    val text: String,
    val isSuccess: Boolean = false
)

private fun validateRecoveryEmail(email: String): String? =
    validateLoginInput(email, "placeholder")

private fun validateRecoveryCode(code: String): String? =
    when {
        code.trim().length != 8 -> "请输入 8 位验证码"
        code.trim().any { !it.isDigit() } -> "验证码只能包含数字"
        else -> null
    }

@Composable
private fun AuthDialogScaffold(
    title: String,
    subtitle: String,
    primaryLabel: String,
    loadingLabel: String,
    isLoading: Boolean,
    statusMessage: AuthStatusMessage?,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        confirmButton = {},
        dismissButton = {},
        shape = RoundedCornerShape(32.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 44.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (title.isNotBlank()) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isLoading,
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "关闭")
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    content()
                }
                if (statusMessage != null) {
                    AuthMessageBanner(statusMessage)
                }
                Button(
                    onClick = onSubmit,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (isLoading) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Text(loadingLabel)
                        }
                    } else {
                        Text(primaryLabel, fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("暂不处理")
                }
            }
        }
    )
}

@Composable
private fun AuthDialogHeader(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    isLoading: Boolean
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.10f),
                            Color.Transparent
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 44.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                ) {
                    Text(
                        text = "DayTrace",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDismiss,
                enabled = !isLoading,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(Icons.Outlined.Close, contentDescription = "关闭")
            }
        }
    }
}

@Composable
private fun AuthEmailField(
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("邮箱") },
        singleLine = true,
        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun AuthNicknameField(
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("\u6635\u79f0") },
        placeholder = { Text("\u4e0d\u586b\u5219\u9ed8\u8ba4\u4f7f\u7528\u90ae\u7bb1") },
        singleLine = true,
        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun AuthPasswordField(
    label: String,
    value: String,
    isVisible: Boolean,
    onVisibilityChange: () -> Unit,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = onVisibilityChange) {
                Icon(
                    imageVector = if (isVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (isVisible) "隐藏密码" else "显示密码"
                )
            }
        },
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun AuthMessageBanner(message: AuthStatusMessage) {
    val containerColor = if (message.isSuccess) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
    }
    val contentColor = if (message.isSuccess) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.error
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (message.isSuccess) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor
            )
        }
    }
}
