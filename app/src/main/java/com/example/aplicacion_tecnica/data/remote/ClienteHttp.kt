package com.example.aplicacion_tecnica.data.remote

import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Cliente HTTP mínimo construido sobre [HttpURLConnection].
 *
 * Se usa HttpURLConnection (y no una librería como Retrofit) a propósito,
 * para que en la sustentación se vea de forma explícita cómo se consume
 * una API Rest: apertura de conexión, envío de headers/body, lectura del
 * código de respuesta y lectura del cuerpo.
 *
 * Responsabilidad única (principio S de SOLID): solo hace peticiones HTTP
 * y devuelve la respuesta en crudo. No sabe nada de JSON, XML ni del negocio.
 */
object ClienteHttp {

    /**
     * Representa la respuesta cruda de una petición HTTP.
     *
     * @property codigo Código de estado HTTP (ej. 200, 401, 500).
     * @property cuerpo Cuerpo de la respuesta como texto (JSON o XML).
     */
    data class RespuestaHttp(val codigo: Int, val cuerpo: String)

    /** Tiempo máximo de espera (en milisegundos) para conectar y leer. */
    private const val TIMEOUT_MS = 20000

    /**
     * Realiza una petición GET.
     *
     * @param urlStr  URL del servicio.
     * @param headers Headers a enviar (opcional).
     * @return Respuesta HTTP con código y cuerpo.
     * @throws Exception si falla la conexión (la captura el repositorio con try/catch).
     */
    fun get(urlStr: String, headers: Map<String, String> = emptyMap()): RespuestaHttp {
        return ejecutar(urlStr, "GET", headers, null)
    }

    /**
     * Realiza una petición POST con cuerpo.
     *
     * @param urlStr  URL del servicio.
     * @param headers Headers a enviar.
     * @param body    Cuerpo de la petición (JSON).
     * @return Respuesta HTTP con código y cuerpo.
     */
    fun post(urlStr: String, headers: Map<String, String>, body: String): RespuestaHttp {
        return ejecutar(urlStr, "POST", headers, body)
    }

    /**
     * Lógica común de ejecución de una petición HTTP.
     *
     * Abre la conexión, escribe headers y body, y lee la respuesta.
     * Si el código es de error (>= 400) lee el "errorStream" en lugar
     * del "inputStream" para poder mostrar el detalle del problema.
     */
    private fun ejecutar(
        urlStr: String,
        metodo: String,
        headers: Map<String, String>,
        body: String?
    ): RespuestaHttp {
        var conexion: HttpURLConnection? = null
        try {
            val url = URL(urlStr)
            conexion = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = metodo
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                // Agregamos todos los headers recibidos.
                headers.forEach { (clave, valor) -> setRequestProperty(clave, valor) }
            }

            // Si hay body, lo escribimos en la salida de la conexión.
            if (body != null) {
                conexion.doOutput = true
                conexion.outputStream.use { salida ->
                    salida.write(body.toByteArray(Charsets.UTF_8))
                }
            }

            val codigo = conexion.responseCode

            // Según el código elegimos el stream correcto para leer.
            val stream = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
            val cuerpo = stream?.let { leerTexto(it) } ?: ""

            return RespuestaHttp(codigo, cuerpo)
        } finally {
            // Siempre cerramos la conexión para liberar recursos.
            conexion?.disconnect()
        }
    }

    /** Lee un stream de entrada y lo convierte a texto. */
    private fun leerTexto(stream: java.io.InputStream): String {
        BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { lector ->
            return lector.readText()
        }
    }
}
