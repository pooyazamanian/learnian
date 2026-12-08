package com.learnian.auth.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wire DTOs for the Lurnian auth endpoints.
 *
 * Field names are snake_case on the wire and mapped to the domain in the
 * repository, so the serialization shape stays local to this file.
 */
@Serializable
data class OtpSentDto(
    @SerialName("success") val success: Boolean = true,
    @SerialName("expires_in") val expiresIn: Int = 0,
    @SerialName("resend_after") val resendAfter: Int = 0,
    @SerialName("debug_code") val debugCode: String? = null,
)

@Serializable
data class OtpSendRequest(
    @SerialName("phone_number") val phoneNumber: String,
)

/**
 * The backend accepts either the challenge flow or the phone-number flow.
 * The client uses the phone-number flow, so no challenge id is threaded.
 */
@Serializable
data class OtpVerifyRequest(
    @SerialName("phone_number") val phoneNumber: String,
    val code: String,
)

@Serializable
data class PasswordVerifyRequest(
    @SerialName("phone_number") val phoneNumber: String,
    val password: String,
)

@Serializable
data class UserInfoDto(
    @SerialName("id") val id: String,
    @SerialName("phone") val phone: String? = null,
    @SerialName("phone_number") val phoneNumber: String? = null,
    @SerialName("is_verified") val isVerified: Boolean = false,
)

@Serializable
data class AuthResponseDto(
    @SerialName("user") val user: UserInfoDto,
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("expires_in") val expiresIn: Long = 0,
    @SerialName("is_new_user") val isNewUser: Boolean = false,
)

@Serializable
data class CurrentUserDto(
    @SerialName("id") val id: String,
    @SerialName("phone") val phone: String? = null,
    @SerialName("phone_number") val phoneNumber: String? = null,
    @SerialName("is_verified") val isVerified: Boolean = false,
)

/** Refreshing returns only the new token pair, without the user object. */
@Serializable
data class RefreshTokenRequest(
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class RefreshTokenDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("expires_in") val expiresIn: Long = 0,
)