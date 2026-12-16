package com.composemediafeed.feature.auth

import com.composemediafeed.core.model.Session

internal const val MIN_PASSWORD_LENGTH = 8

private val EmailPattern = Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}""")

internal fun isValidEmail(email: String): Boolean = EmailPattern.matches(email.trim())

internal fun isValidPassword(password: String): Boolean =
    password.length >= MIN_PASSWORD_LENGTH && password.any { it.isLetter() } && password.any { it.isDigit() }

/** Acepta el formato internacional, con espacios o guiones y un prefijo + opcional. */
internal fun isValidPhone(phone: String): Boolean {
    val compact = phone.filterNot { it == ' ' || it == '-' }
    val digits = compact.removePrefix("+")
    return digits.length in 9..15 && digits.all { it in '0'..'9' }
}

/** ana.lopez@correo.es → «Ana Lopez», @ana.lopez */
internal fun sessionFromEmail(email: String): Session {
    val user = email.trim().substringBefore('@').substringBefore('+').lowercase()
    val name = user.split('.', '_', '-').filter { it.isNotEmpty() }
        .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
    return Session(displayName = name.ifEmpty { user }, handle = "@$user")
}

internal fun sessionFromPhone(phone: String): Session {
    val suffix = phone.filter { it.isDigit() }.takeLast(4)
    return Session(displayName = "Usuario $suffix", handle = "@usuario$suffix")
}
