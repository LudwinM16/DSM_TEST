package com.example.eventoscomunitarios.utils

object Constants {
    // API
    const val BASE_URL = "http://10.0.2.2:3000/" // Para emulador
    // const val BASE_URL = "http://192.168.1.100:3000/" // Para dispositivo físico (usar tu IP)

    // Preferences
    const val PREFS_NAME = "EventosComunitariosPrefs"
    const val KEY_AUTH_TOKEN = "auth_token"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_NAME = "user_name"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_IS_LOGGED_IN = "is_logged_in"

    // Request Codes
    const val RC_SIGN_IN_GOOGLE = 9001
    const val RC_SIGN_IN_FACEBOOK = 64206

    // Event Status
    const val STATUS_UPCOMING = "upcoming"
    const val STATUS_ONGOING = "ongoing"
    const val STATUS_COMPLETED = "completed"
    const val STATUS_CANCELLED = "cancelled"

    // Event Categories
    val EVENT_CATEGORIES = listOf(
        "General",
        "Deportes",
        "Cultura",
        "Educación",
        "Social",
        "Tecnología",
        "Música",
        "Arte",
        "Salud",
        "Negocios"
    )

    // Pagination
    const val PAGE_SIZE = 20
    const val INITIAL_LOAD_SIZE = 40

    // Date Formats
    const val DATE_FORMAT_API = "yyyy-MM-dd"
    const val DATE_FORMAT_DISPLAY = "dd/MM/yyyy"
    const val TIME_FORMAT = "HH:mm"
    const val DATETIME_FORMAT = "dd/MM/yyyy HH:mm"

    // Validation
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_EVENT_TITLE_LENGTH = 100
    const val MAX_EVENT_DESCRIPTION_LENGTH = 500

    // Cache
    const val CACHE_DURATION_MINUTES = 5L

    // Error Messages
    const val ERROR_NETWORK = "Error de conexión. Verifica tu internet."
    const val ERROR_SERVER = "Error del servidor. Intenta más tarde."
    const val ERROR_UNAUTHORIZED = "No autorizado. Inicia sesión nuevamente."
    const val ERROR_NOT_FOUND = "No encontrado."
    const val ERROR_VALIDATION = "Por favor verifica los datos ingresados."
    const val ERROR_UNKNOWN = "Ocurrió un error inesperado."
}