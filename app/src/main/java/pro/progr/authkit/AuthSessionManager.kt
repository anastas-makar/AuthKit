package pro.progr.authkit

import kotlinx.coroutines.CancellationException
import pro.progr.authapi.AuthInterface
import pro.progr.diagnostics.Diagnostics
import pro.progr.diagnostics.NoOpDiagnostics
import pro.progr.personalcrypto.PersonalCrypto

/** Provider independent handling of the local session and personal key. */
data class AuthSessionResult(
    val sessionId: String,
    val sessionSecret: String,
    val personalEncryptionKey: String,
    val personalEncryptionKeyVersion: Int,
    val name: String?
)

class AuthSessionManager @JvmOverloads constructor(
    private val auth: AuthInterface,
    private val personalCrypto: PersonalCrypto,
    private val diagnostics: Diagnostics = NoOpDiagnostics
) {
    fun save(result: AuthSessionResult) {
        try {
            personalCrypto.setKey(result.personalEncryptionKey, result.personalEncryptionKeyVersion)
            auth.setName(result.name)
            auth.setSession(result.sessionId, result.sessionSecret)
        } catch (e: Throwable) {
            clearLocal()
            throw e
        }
    }

    fun normalizeLocalAuthorizationState() {
        if ((auth.getSessionId() != null) != personalCrypto.hasKey()) {
            diagnostics.breadcrumb("auth: local_authorization_state_inconsistent")
            diagnostics.reportNonFatal(
                IllegalStateException("auth_local_authorization_state_inconsistent"),
                issueKey = "auth_local_state_inconsistent"
            )
            clearLocal()
        }
    }

    fun clearLocal() {
        auth.clearSession()
        personalCrypto.clearKey()
    }

    /** Local credentials are cleared even if the server cannot be reached. */
    suspend fun logout(api: SessionApi) {
        diagnostics.breadcrumb("auth: logout_started")
        try {
            if (auth.getSessionId() != null) {
                val response = api.logout()
                if (!response.isSuccessful) {
                    diagnostics.breadcrumb("auth: logout_http_error status=${response.code()}")
                    if (response.code() >= 500) diagnostics.reportNonFatal(
                        IllegalStateException("auth_logout_http_${response.code()}"),
                        issueKey = "auth_logout_server_error"
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: java.io.IOException) {
            diagnostics.breadcrumb("auth: logout_network_failure")
        } catch (e: Throwable) {
            diagnostics.reportNonFatal(e, issueKey = "auth_logout_unexpected")
        } finally {
            clearLocal()
            diagnostics.breadcrumb("auth: local_session_cleared")
        }
    }
}
