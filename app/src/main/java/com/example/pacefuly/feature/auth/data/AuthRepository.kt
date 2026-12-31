package com.example.pacefuly.feature.auth.data

sealed interface AuthOutcome {
    data class Success(val displayName: String) : AuthOutcome
    data class Failure(val message: String) : AuthOutcome
}

/**
 * Auth lokal MVP. Antarmukanya sengaja sederhana (register/login/reset) supaya
 * gampang ditukar ke Firebase Auth atau backend nanti.
 */
class AuthRepository {

    fun register(displayName: String, email: String, password: String): AuthOutcome {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.isEmpty()) return AuthOutcome.Failure("Nama panggilan belum diisi.")
        if (!cleanEmail.contains("@")) return AuthOutcome.Failure("Email belum valid.")
        if (password.length < 8) return AuthOutcome.Failure("Password minimal 8 karakter.")
        if (AuthStore.find(cleanEmail) != null) {
            return AuthOutcome.Failure(
                "Email ini sudah terdaftar di perangkat ini. Coba masuk, ya.",
            )
        }

        val salt = PasswordHasher.newSalt()
        AuthStore.save(
            LocalAccount(
                email = cleanEmail,
                displayName = cleanName,
                salt = salt,
                passwordHash = PasswordHasher.hash(password, salt),
            ),
        )
        return AuthOutcome.Success(cleanName)
    }

    fun login(email: String, password: String): AuthOutcome {
        val account = AuthStore.find(email)
            ?: return AuthOutcome.Failure(LOGIN_FAILED)
        if (!PasswordHasher.verify(password, account.salt, account.passwordHash)) {
            return AuthOutcome.Failure(LOGIN_FAILED)
        }
        return AuthOutcome.Success(account.displayName)
    }

    fun resetPassword(email: String, newPassword: String): AuthOutcome {
        val account = AuthStore.find(email)
            ?: return AuthOutcome.Failure(
                "Akun dengan email itu belum terdaftar di perangkat ini.",
            )
        if (newPassword.length < 8) {
            return AuthOutcome.Failure("Password baru minimal 8 karakter.")
        }

        val salt = PasswordHasher.newSalt()
        AuthStore.save(
            account.copy(salt = salt, passwordHash = PasswordHasher.hash(newPassword, salt)),
        )
        return AuthOutcome.Success(account.displayName)
    }

    private companion object {
        const val LOGIN_FAILED = "Email atau password belum cocok. Coba lagi, ya."
    }
}
