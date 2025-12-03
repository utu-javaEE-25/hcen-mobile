package uy.edu.fing.tse.hcenapp.core.net

data class NotificationPrefsDTO(
    val enabled: Boolean,
    val categories: List<String>,
    val quietStart: String?,
    val quietEnd: String?
)
