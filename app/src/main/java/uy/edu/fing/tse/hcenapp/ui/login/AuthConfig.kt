package uy.edu.fing.tse.hcenapp.ui.login

object AuthConfig {
    // TODO: Replace with your actual IdP details
    const val CLIENT_ID = "890192"
    const val CLIENT_SECRET = "457d52f181bf11804a3365b49ae4d29a2e03bbabe74997a2f510b179"
//    const val REDIRECT_URI = "hcenapp://callback"
//    const val REDIRECT_URI = "https://openidconnect.net/callback"
    const val REDIRECT_URI = "http://localhost"
    const val AUTH_ENDPOINT = "https://auth-testing.iduruguay.gub.uy/oidc/v1/authorize"
    const val TOKEN_ENDPOINT = "https://auth-testing.iduruguay.gub.uy/oidc/v1/token"
    const val SCOPE = "openid profile email"
}
