package ai.instatax.mobile.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object InstaTaxApi {
    private const val BASE_URL = "https://instatax-api.onrender.com/api"

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                coerceInputValues = true
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 45_000
            connectTimeoutMillis = 20_000
            socketTimeoutMillis = 45_000
        }
    }

    suspend fun checkHealth(): Result<HealthResponse> = runCatching {
        client.get("$BASE_URL/health").body<HealthResponse>()
    }

    suspend fun getServices(): Result<List<ServiceItem>> = runCatching {
        val resp = client.get("$BASE_URL/services").body<ServicesResponse>()
        resp.services
    }

    suspend fun getServiceBySlug(slug: String): Result<ServiceItem> = runCatching {
        val resp = client.get("$BASE_URL/services/${slug.trim()}").body<SingleServiceResponse>()
        resp.service ?: throw IllegalStateException(resp.error ?: "Service details unavailable")
    }

    suspend fun submitQuote(req: QuoteSubmitRequest): Result<QuoteResult> = runCatching {
        val resp = client.post("$BASE_URL/quotes") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body<QuoteSubmitResponse>()
        resp.quote ?: throw IllegalStateException(resp.error ?: "Unable to submit quote")
    }

    suspend fun getApplications(): Result<List<ApplicationItem>> = runCatching {
        val resp = client.get("$BASE_URL/applications").body<ApplicationsListResponse>()
        if (resp.error != null) throw IllegalStateException(resp.error)
        resp.applications
    }

    suspend fun trackApplication(referenceId: String): Result<ApplicationItem> = runCatching {
        val cleanRef = referenceId.trim().uppercase()
        val resp = client.get("$BASE_URL/applications/track/$cleanRef").body<TrackResponse>()
        resp.application ?: throw IllegalStateException(resp.error ?: "Application not found")
    }

    suspend fun createApplication(req: CreateApplicationRequest): Result<ApplicationItem> = runCatching {
        val resp = client.post("$BASE_URL/applications") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body<TrackResponse>()
        resp.application ?: throw IllegalStateException(resp.error ?: "Unable to initialize application")
    }

    suspend fun uploadApplicationDocument(
        referenceId: String,
        docId: String,
        fileName: String,
    ): Result<ApplicationItem> = runCatching {
        val cleanRef = referenceId.trim().uppercase()
        val resp = client.patch("$BASE_URL/applications/$cleanRef/documents/$docId") {
            contentType(ContentType.Application.Json)
            setBody(DocumentUploadRequest(fileName = fileName))
        }.body<TrackResponse>()
        resp.application ?: throw IllegalStateException(resp.error ?: "Unable to upload document")
    }

    suspend fun login(email: String, password: String): Result<AuthResponse> = runCatching {
        val resp = client.post("$BASE_URL/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(email.trim(), password))
        }.body<AuthResponse>()
        if (resp.token.isBlank() || resp.user == null) {
            throw IllegalStateException(resp.error ?: "Invalid email or password")
        }
        resp
    }

    suspend fun register(name: String, email: String, phone: String, password: String): Result<AuthResponse> = runCatching {
        val resp = client.post("$BASE_URL/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(RegisterRequest(name.trim(), email.trim(), phone.trim(), password))
        }.body<AuthResponse>()
        if (resp.token.isBlank() || resp.user == null) {
            throw IllegalStateException(resp.error ?: "Registration failed")
        }
        resp
    }

    suspend fun getMe(token: String): Result<UserProfile> = runCatching {
        val resp = client.get("$BASE_URL/auth/me") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body<AuthResponse>()
        resp.user ?: throw IllegalStateException(resp.error ?: "Session expired")
    }

    suspend fun sendOtp(phone: String, countryCode: String = "+91"): Result<OtpSendResponse> = runCatching {
        val resp = client.post("$BASE_URL/auth/send-otp") {
            contentType(ContentType.Application.Json)
            setBody(OtpSendRequest(phone.trim(), countryCode))
        }.body<OtpSendResponse>()
        if (!resp.sent) throw IllegalStateException(resp.error ?: "Unable to send OTP")
        resp
    }

    suspend fun verifyOtp(phone: String, otp: String): Result<OtpVerifyResponse> = runCatching {
        val resp = client.post("$BASE_URL/auth/verify-otp") {
            contentType(ContentType.Application.Json)
            setBody(OtpVerifyRequest(phone.trim(), otp.trim()))
        }.body<OtpVerifyResponse>()
        if (!resp.exists && !resp.requiresProfile) {
            throw IllegalStateException(resp.error ?: "Invalid OTP")
        }
        resp
    }

    suspend fun verifyFirebasePhone(idToken: String): Result<OtpVerifyResponse> = runCatching {
        val resp = client.post("$BASE_URL/auth/firebase-phone") {
            contentType(ContentType.Application.Json)
            setBody(FirebasePhoneAuthRequest(idToken))
        }.body<OtpVerifyResponse>()
        if (!resp.exists && !resp.requiresProfile) {
            throw IllegalStateException(resp.error ?: "Firebase phone verification failed")
        }
        resp
    }

    suspend fun completeOtpProfile(req: OtpOnboardingRequest): Result<AuthResponse> = runCatching {
        val resp = client.post("$BASE_URL/auth/complete-otp-profile") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body<AuthResponse>()
        if (resp.token.isBlank() || resp.user == null) {
            throw IllegalStateException(resp.error ?: "Profile setup failed")
        }
        resp
    }

    suspend fun updateProfile(token: String, req: ProfileUpdateRequest): Result<AuthResponse> = runCatching {
        val resp = client.patch("$BASE_URL/auth/profile") {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body<AuthResponse>()
        if (resp.user == null) throw IllegalStateException(resp.error ?: "Update failed")
        resp
    }

    suspend fun getPurchases(token: String): Result<PurchasesResponse> = runCatching {
        val resp = client.get("$BASE_URL/auth/purchases") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body<PurchasesResponse>()
        if (resp.error != null) throw IllegalStateException(resp.error)
        resp
    }
}
