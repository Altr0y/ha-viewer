package si.um.feri.ha_viewer

import org.json.JSONArray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class HaEntity(
    val entityId: String,
    val name: String,
    val state: String,
    val unit: String,
    val deviceClass: String,
    val lastChanged: String
)

class HaException(message: String) : Exception(message)

object HaClient {

    fun fetchStates(baseUrl: String, token: String): List<HaEntity> {
        val url = URL(baseUrl.trim().trimEnd('/') + "/api/states")
        val conn = url.openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 10000
            conn.setRequestProperty("Authorization", "Bearer ${token.trim()}")
            conn.setRequestProperty("Content-Type", "application/json")

            val code = conn.responseCode
            if (code == 401) throw HaException("Neveljaven žeton (401)")
            if (code != 200) throw HaException("Napaka strežnika: $code")

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val array = JSONArray(body)
            return List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                val entityId = obj.getString("entity_id")
                val attrs = obj.optJSONObject("attributes")
                HaEntity(
                    entityId = entityId,
                    name = attrs?.optString("friendly_name", entityId) ?: entityId,
                    state = obj.optString("state", ""),
                    unit = attrs?.optString("unit_of_measurement", "") ?: "",
                    deviceClass = attrs?.optString("device_class", "") ?: "",
                    lastChanged = obj.optString("last_changed", "")
                )
            }
        } catch (e: IOException) {
            throw HaException("Strežnik ni dosegljiv: ${e.message}")
        } finally {
            conn.disconnect()
        }
    }
}