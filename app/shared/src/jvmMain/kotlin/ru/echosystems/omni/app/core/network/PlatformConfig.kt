package ru.echosystems.omni.app.core.network

actual fun defaultApiBaseUrl(): String {
    val port = System.getenv("OMNI_LOCAL_API_PORT") ?: return "https://omni.echosystems.ru"
    val localPort = port.toIntOrNull()
    require(localPort != null && localPort in 1..65535) { "Invalid OMNI_LOCAL_API_PORT" }
    return "http://127.0.0.1:$localPort"
}
