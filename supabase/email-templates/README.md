# Supabase 邮件模板

DayTrace 移动端的“忘记密码”功能使用 Supabase recovery OTP 流程：

1. App 请求 Supabase 发送密码重置邮件。
2. 用户在邮箱里看到 8 位验证码。
3. 用户回到 App 输入验证码并设置新密码。

因此，Supabase 的 Reset Password 邮件模板必须使用 `{{ .Token }}`，不要使用默认的 `{{ .ConfirmationURL }}` 链接。

## 配置位置

进入 Supabase Dashboard：

Authentication -> Emails -> Reset Password

把 `recovery-otp.html` 的内容复制到 Message body，然后保存。

## 为什么现在收到的是链接

Supabase 默认 Reset Password 模板使用的是 `{{ .ConfirmationURL }}`，所以邮箱里会出现 “Reset Password” 链接。DayTrace 当前移动端流程需要用户输入 `{{ .Token }}` 生成的 8 位验证码。

如果以后改回网页重置密码流程，再把模板换回链接，并配置 Auth URL Configuration 里的 Site URL 和 Redirect URLs。
