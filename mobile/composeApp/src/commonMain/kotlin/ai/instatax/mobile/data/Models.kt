package ai.instatax.mobile.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(
    val ok: Boolean = false,
    val service: String = "",
    val dbMode: String = ""
)

@Serializable
data class PackageFeature(
    val label: String = "",
    val included: Boolean = true
)

@Serializable
data class ServicePackage(
    val id: String = "",
    val tierLabel: String = "",
    val name: String = "",
    val fee: Double = 0.0,
    val feeDisplay: String = "",
    val disclaimer: String = "",
    val popular: Boolean = false,
    val features: List<PackageFeature> = emptyList()
)

@Serializable
data class ServiceBenefit(
    val title: String = "",
    val description: String = ""
)

@Serializable
data class ServiceEligibility(
    val title: String = "",
    val description: String = "",
    val icon: String = ""
)

@Serializable
data class ServiceDocItem(
    val id: String = "",
    val label: String = "",
    val required: Boolean = true
)

@Serializable
data class ServiceDocGroup(
    val groupTitle: String = "",
    val icon: String = "",
    val items: List<ServiceDocItem> = emptyList()
)

@Serializable
data class ServiceProcessStep(
    val stepLabel: String = "",
    val title: String = "",
    val description: String = ""
)

@Serializable
data class ServiceItem(
    val slug: String = "",
    val title: String = "",
    val shortTitle: String = "",
    val category: String = "",
    val badge: String = "",
    val shortDescription: String = "",
    val fullDescription: String = "",
    val startingFee: Double = 0.0,
    val startingFeeDisplay: String = "",
    val feeFootnote: String = "",
    val timelineDisplay: String = "",
    val timelineNote: String = "",
    val processType: String = "100% Online",
    val benefits: List<ServiceBenefit> = emptyList(),
    val eligibility: List<ServiceEligibility> = emptyList(),
    val documentGroups: List<ServiceDocGroup> = emptyList(),
    val processSteps: List<ServiceProcessStep> = emptyList(),
    val packages: List<ServicePackage> = emptyList()
)

@Serializable
data class ServicesResponse(
    val services: List<ServiceItem> = emptyList()
)

@Serializable
data class SingleServiceResponse(
    val service: ServiceItem? = null,
    val error: String? = null
)

@Serializable
data class QuoteSubmitRequest(
    val serviceSlug: String,
    val serviceTitle: String,
    val estimatedFeeDisplay: String,
    val fullName: String,
    val email: String = "",
    val phone: String,
    val cityState: String = "Bhubaneswar, Odisha",
    val preferredChannel: String = "whatsapp",
    val createTrackableApp: Boolean = true
)

@Serializable
data class QuoteResult(
    val referenceId: String = "",
    val serviceTitle: String = "",
    val status: String = "",
    val cityState: String = "",
    val estimatedFeeDisplay: String = "",
    val linkedApplicationRef: String = "",
    val createdAt: String = ""
)

@Serializable
data class QuoteSubmitResponse(
    val quote: QuoteResult? = null,
    val error: String? = null
)

@Serializable
data class MilestoneItem(
    val stage: Int = 0,
    val title: String = "",
    val description: String = "",
    val status: String = "pending"
)

@Serializable
data class DocumentItem(
    @SerialName("_id") val id: String = "",
    val docKey: String = "",
    val title: String = "",
    val fileName: String = "",
    val status: String = "pending_upload",
    val notes: String = ""
)

@Serializable
data class CoordinatorInfo(
    val name: String = "Advisor Desk",
    val role: String = "Compliance Specialist"
)

@Serializable
data class ApplicationItem(
    val referenceId: String = "",
    val serviceSlug: String = "",
    val serviceTitle: String = "",
    val companyProposedName: String = "",
    val packageName: String = "",
    val status: String = "",
    val applicantName: String = "",
    val state: String = "",
    val directorsCount: String = "",
    val estimatedFeeDisplay: String = "",
    val nextComplianceDue: String = "",
    val createdAt: String = "",
    val coordinator: CoordinatorInfo = CoordinatorInfo(),
    val milestones: List<MilestoneItem> = emptyList(),
    val documents: List<DocumentItem> = emptyList()
)

@Serializable
data class ApplicationsListResponse(
    val applications: List<ApplicationItem> = emptyList(),
    val error: String? = null
)

@Serializable
data class CreateApplicationRequest(
    val serviceSlug: String,
    val packageName: String = "Standard",
    val companyProposedName: String = "",
    val applicantName: String,
    val applicantEmail: String,
    val applicantPhone: String,
    val state: String = "Odisha",
    val directorsCount: String = "2 Directors"
)

@Serializable
data class DocumentUploadRequest(
    val fileName: String
)

@Serializable
data class TrackResponse(
    val application: ApplicationItem? = null,
    val error: String? = null
)

@Serializable
data class UserProfile(
    val name: String = "",
    val email: String = "",
    val clientId: String = "",
    val phone: String = "",
    val gender: String = "",
    val state: String = "",
    val avatarUrl: String = "",
    val phoneVerified: Boolean = false,
    val role: String = "client"
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val token: String = "",
    val user: UserProfile? = null,
    val error: String? = null
)

@Serializable
data class OtpSendRequest(
    val phone: String,
    val countryCode: String = "+91"
)

@Serializable
data class OtpSendResponse(
    val sent: Boolean = false,
    val phone: String = "",
    val displayPhone: String = "",
    val demoOtp: String = "",
    val error: String? = null
)

@Serializable
data class OtpVerifyRequest(
    val phone: String,
    val otp: String
)

@Serializable
data class FirebasePhoneAuthRequest(
    val idToken: String
)

@Serializable
data class OtpVerifyResponse(
    val exists: Boolean = false,
    val requiresProfile: Boolean = false,
    val phone: String = "",
    val onboardingToken: String = "",
    val token: String = "",
    val user: UserProfile? = null,
    val error: String? = null
)

@Serializable
data class OtpOnboardingRequest(
    val onboardingToken: String,
    val name: String,
    val email: String,
    val gender: String,
    val state: String,
    val avatarUrl: String = ""
)

@Serializable
data class ProfileUpdateRequest(
    val name: String,
    val email: String,
    val gender: String,
    val state: String,
    val avatarUrl: String? = null
)

@Serializable
data class PurchasesResponse(
    val user: UserProfile? = null,
    val applications: List<ApplicationItem> = emptyList(),
    val quotes: List<QuoteResult> = emptyList(),
    val error: String? = null
)
