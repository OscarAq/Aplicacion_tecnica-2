package com.example.aplicacion_tecnica.data.remote

import com.example.aplicacion_tecnica.data.model.Localidad
import com.example.aplicacion_tecnica.data.model.TablaEsquema
import com.example.aplicacion_tecnica.data.model.Usuario
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

/** Adapta los contratos HTTP de la prueba a los modelos de la aplicación. */
class ApiService {

    companion object {
        private const val BASE = "https://apitesting.interrapidisimo.co"
        const val URL_VERSION =
            "$BASE/apicontrollerpruebas/api/ParametrosFramework/ConsultarParametrosFramework/VPStoreAppControl"
        const val URL_LOGIN =
            "$BASE/FtEntregaElectronica/MultiCanales/ApiSeguridadPruebas/api/Seguridad/AuthenticaUsuarioApp"
        const val URL_ESQUEMA =
            "$BASE/apicontrollerpruebas/api/SincronizadorDatos/ObtenerEsquema/true"
        const val URL_LOCALIDADES =
            "$BASE/apicontrollerpruebas/api/ParametrosFramework/ObtenerLocalidadesRecogidas"
    }

    private val headersSeguridad = mapOf(
        "Usuario" to "[REDACTED]",
        "Identificacion" to "[REDACTED]",
        "Accept" to "text/json",
        "IdUsuario" to "[REDACTED]",
        "IdCentroServicio" to "1295",
        "NombreCentroServicio" to "PTO/BOGOTA/CUND/COL/OF PRINCIPAL - CRA 30 # 7-45",
        "IdAplicativoOrigen" to "9",
        "Content-Type" to "application/json"
    )

    fun consultarVersionRemota(): Int {
        val respuesta = ClienteHttp.get(URL_VERSION)
        exigirExito(respuesta, "consultar la versión")
        return parsearVersion(respuesta.cuerpo)
    }

    fun autenticar(): Usuario {
        // Credenciales de prueba y formato del body definidos por el contrato de la API.
        val body = """{"Mac":"","NomAplicacion":"Controller APP","Password":"[REDACTED]\n","Path":"","Usuario":"[REDACTED]\n"}"""
        val respuesta = ClienteHttp.post(URL_LOGIN, headersSeguridad, body)
        exigirExito(respuesta, "autenticar al usuario")
        val json = JSONObject(respuesta.cuerpo)
        val usuario = json.optString("Usuario").sinNulos()
        val identificacion = json.optString("Identificacion").sinNulos()
        val nombre = json.optString("Nombre").sinNulos()
        if (usuario.isBlank() || identificacion.isBlank() || nombre.isBlank()) {
            throw IllegalStateException("La respuesta de autenticación no contiene los datos requeridos del usuario")
        }
        return Usuario(usuario, identificacion, nombre)
    }

    fun obtenerEsquema(): List<TablaEsquema> {
        val respuesta = ClienteHttp.get(URL_ESQUEMA, headersSeguridad)
        exigirExito(respuesta, "obtener el esquema")
        val arreglo = JSONArray(respuesta.cuerpo)
        return List(arreglo.length()) { index ->
            val obj = arreglo.getJSONObject(index)
            TablaEsquema(
                nombreTabla = obj.optString("NombreTabla").sinNulos(),
                pk = obj.optString("Pk").sinNulos(),
                numeroCampos = obj.optInt("NumeroCampos", 0),
                queryCreacion = obj.optString("QueryCreacion").sinNulos()
            )
        }
    }

    fun obtenerLocalidades(): List<Localidad> {
        val respuesta = ClienteHttp.get(URL_LOCALIDADES, headersSeguridad)
        exigirExito(respuesta, "obtener localidades")
        return parsearLocalidadesXml(respuesta.cuerpo)
    }

    private fun parsearLocalidadesXml(xml: String): List<Localidad> {
        val lista = mutableListOf<Localidad>()
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(StringReader(xml))
        var abreviacion = ""
        var nombreCompleto = ""
        var etiquetaActual = ""
        var evento = parser.eventType
        while (evento != XmlPullParser.END_DOCUMENT) {
            when (evento) {
                XmlPullParser.START_TAG -> etiquetaActual = parser.name.substringAfter(':')
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> {
                    val texto = parser.text?.trim().orEmpty()
                    if (texto.isNotEmpty()) {
                        when (etiquetaActual) {
                            "AbreviacionCiudad" -> abreviacion += texto
                            "NombreCompleto" -> nombreCompleto += texto
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.substringAfter(':') == "PALocalidadDC" &&
                        (abreviacion.isNotBlank() || nombreCompleto.isNotBlank())
                    ) {
                        lista += Localidad(abreviacion.trim(), nombreCompleto.trim())
                        abreviacion = ""
                        nombreCompleto = ""
                    }
                    etiquetaActual = ""
                }
            }
            evento = parser.next()
        }
        return lista
    }

    private fun exigirExito(respuesta: ClienteHttp.RespuestaHttp, operacion: String) {
        if (respuesta.codigo !in 200..299) {
            val detalle = respuesta.cuerpo.trim().take(240)
            throw IllegalStateException(
                buildString {
                    append("No se pudo ").append(operacion).append(" (HTTP ").append(respuesta.codigo).append(')')
                    if (detalle.isNotBlank()) append(": ").append(detalle)
                }
            )
        }
    }

    private fun String.sinNulos(): String = if (equals("null", ignoreCase = true)) "" else this
}

internal fun parsearVersion(cuerpo: String): Int {
    var contenido = cuerpo.trim().removePrefix("\uFEFF").trim()
    if (contenido.length >= 2 && contenido.startsWith('"') && contenido.endsWith('"')) {
        contenido = contenido.substring(1, contenido.lastIndex)
    }
    contenido.toIntOrNull()?.takeIf { it > 0 }?.let { return it }

    val parser = XmlPullParserFactory.newInstance().newPullParser()
    parser.setInput(StringReader(contenido))
    var version: Int? = null
    var evento = parser.eventType
    while (evento != XmlPullParser.END_DOCUMENT) {
        if (evento == XmlPullParser.TEXT) {
            parser.text.trim().toIntOrNull()?.takeIf { it > 0 }?.let { version = it }
        }
        evento = parser.next()
    }
    return version ?: throw IllegalStateException("La respuesta de versión no contiene un número válido")
}
