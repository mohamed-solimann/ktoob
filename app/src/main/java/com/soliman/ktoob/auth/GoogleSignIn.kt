package com.soliman.ktoob.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/**
 * Google sign-in through Credential Manager. Returns the Google ID token; the
 * dashboard worker checks it and hands back the account and the saved progress.
 *
 * The client id lives in BuildConfig so switching to the Play-signed fingerprint
 * later is a Google Cloud console change, not a change to this flow.
 */
object GoogleSignIn {

    val configured: Boolean
        get() = com.soliman.ktoob.BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()

    suspend fun idToken(context: Context): String {
        if (!configured) throw IllegalStateException("sign_in_not_configured")
        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setAutoSelectEnabled(false)
            .setServerClientId(com.soliman.ktoob.BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val response = CredentialManager.create(context).getCredential(context, request)
        val credential = response.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return GoogleIdTokenCredential.createFrom(credential.data).idToken
        }
        throw IllegalStateException("no_google_account")
    }
}
