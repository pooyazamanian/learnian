package com.learnian.auth.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Wire models of the SSO handshake; the client never talks to the provider itself. */
@Serializable
data class SsoAuthorizeRequest(
    @SerialName("provider") val provider: String,
    @SerialName("redirect_uri") val redirectUri: String,
)

@Serializable
data class SsoAuthorizeDto(
    @SerialName("authorize_url") val authorizeUrl: String,
    @SerialName("code_verifier") val codeVerifier: String,
    @SerialName("state") val state: String,
)

@Serializable
data class SsoCallbackRequest(
    @SerialName("provider") val provider: String,
    @SerialName("redirect_uri") val redirectUri: String,
    @SerialName("code") val code: String,
    @SerialName("code_verifier") val codeVerifier: String,
    @SerialName("state") val state: String,
)