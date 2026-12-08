package com.learnian.auth.domain.model

/**
 * The backend rejected the verification code (wrong, expired, or already used).
 *
 * Kept in the domain so the presentation layer can show an actionable message
 * without knowing anything about HTTP status codes.
 */
class InvalidOtpException : Exception("The verification code is invalid or expired")
