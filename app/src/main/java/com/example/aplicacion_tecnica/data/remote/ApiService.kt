package com.example.aplicacion_tecnica.data.remote

import com.example.aplicacion_tecnica.data.model.Localidad
import com.example.aplicacion_tecnica.data.model.TablaEsquema
import com.example.aplicacion_tecnica.data.model.Usuario
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

/**
 * Servicio que conoce los endpoints de la prueba técnica y sabe cómo
 * interpretar sus respuestas (unas en JSON y otras en XML).
 *
 * Usa [ClienteHttp] para la parte de red. Aquí vive el "contrato" con
 * cada API Rest: URL, headers y cómo transformar la respuesta en modelos.
 */
class ApiService {

    companion object {
        /** URL base del servidor de pruebas. */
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

    private val headersSeguridad: Map<String, String> = mapOf(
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
        if (respuesta.codigo != 200) {
            throw RuntimeException("La API de versión respondió con código ${respuesta.codigo}")
        }
        val numero = respuesta.cuerpo.filter { it.isDigit() }
        return numero.toIntOrNull() ?: throw RuntimeException("No se pudo leer la versión remota")
    }

    fun autenticar(): Usuario {
        val body = """{"Mac":"","NomAplicacion":"Controller APP","Password":"[REDACTED]\n","Path":"","Usuario":"[REDACTED]\n"}"""
        val respuesta = ClienteHttp.post(URL_LOGIN, headersSeguridad, body)
        if (respuesta.codigo != 200) {
            throw RuntimeException("Error de autenticación. Código HTTP: ${respuesta.codigo}")
        }
        val json = JSONObject(respuesta.cuerpo)
        return Usuario(
            usuario = json.optString("Usuario", "").ifBlank { "[REDACTED]" },
            identificacion = json.optString("Identificacion", "").sinNulos(),
            nombre = json.optString("Nombre", "").sinNulos()
        )
    }

    fun obtenerEsquema(): List<TablaEsquema> {
        val respuesta = ClienteHttp.get(URL_ESQUEMA, headersSeguridad)
        if (respuesta.codigo != 200) {
            throw RuntimeException("Error al obtener el esquema. Código HTTP: ${respuesta.codigo}")
        }
        val arreglo = JSONArray(respuesta.cuerpo)
        val tablas = mutableListOf<TablaEsquema>()
        for (i in 0 until arreglo.length()) {
            val obj = arreglo.getJSONObject(i)
            tablas.add(
                TablaEsquema(
                    nombreTabla = obj.optString("NombreTabla", ""),
                    pk = obj.optString("Pk", ""),
                    numeroCampos = obj.optInt("NumeroCampos", 0),
                    queryCreacion = obj.optString("QueryCreacion", "")
                )
            )
        }
        return tablas
    }

    fun obtenerLocalidades(): List<Localidad> {
        val respuesta = ClienteHttp.get(URL_LOCALIDADES, headersSeguridad)
        if (respuesta.codigo != 200) {
            throw RuntimeException("Error al obtener localidades. Código HTTP: ${respuesta.codigo}")
        }
        return parsearLocalidadesXml(respuesta.cuerpo)
    }

    private fun parsearLocalidadesXml(xml: String): List<Localidad> {
        val lista = mutableListOf<Localidad>()
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        var abreviacion = ""
        var nombreCompleto = ""
        var etiquetaActual = ""
        var evento = parser.eventType
        while (evento != XmlPullParser.END_DOCUMENT) {
            when (evento) {
                XmlPullParser.START_TAG -> etiquetaActual = parser.name
                XmlPullParser.TEXT -> {
                    val texto = parser.text?.trim() ?: ""
                    if (texto.isNotEmpty()) {
                        when (etiquetaActual) {
                            "AbreviacionCiudad" -> abreviacion = texto
                            "NombreCompleto" -> nombreCompleto = texto
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "PALocalidadDC") {
                        lista.add(Localidad(abreviacion, nombreCompleto))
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

    private fun String.sinNulos(): String = if (this.equals("null", ignoreCase = true)) "" else this
}
