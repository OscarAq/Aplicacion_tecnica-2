package com.example.aplicacion_tecnica.data.model

/**
 * Modelos de datos (POJOs) de la aplicación.
 *
 * Se agrupan en un solo archivo para que la prueba técnica sea fácil de leer.
 * Cada clase representa una entidad que viaja entre las capas
 * (remota -> repositorio -> local / presentación).
 */

/**
 * Datos del usuario autenticado que devuelve el login y que se guardan
 * en la base de datos local (Capa Seguridad, punto 1).
 *
 * @property usuario        Login del usuario.
 * @property identificacion Número de identificación del usuario.
 * @property nombre         Nombre del usuario.
 */
data class Usuario(
    val usuario: String,
    val identificacion: String,
    val nombre: String
)

/**
 * Representa una tabla del esquema que devuelve el servicio ObtenerEsquema
 * (Capa de Datos, punto 2). Guardamos la información principal de cada tabla.
 *
 * @property nombreTabla   Nombre de la tabla.
 * @property pk            Llave primaria (Primary Key) de la tabla.
 * @property numeroCampos  Cantidad de campos de la tabla.
 * @property queryCreacion Sentencia SQL de creación que devuelve la API.
 */
data class TablaEsquema(
    val nombreTabla: String,
    val pk: String,
    val numeroCampos: Int,
    val queryCreacion: String
)

/**
 * Representa una localidad devuelta por el servicio ObtenerLocalidadesRecogidas
 * (Capa de Presentación, pantalla Localidades).
 *
 * @property abreviacionCiudad Abreviación de la ciudad (ej. "MDE").
 * @property nombreCompleto    Nombre completo de la localidad.
 */
data class Localidad(
    val abreviacionCiudad: String,
    val nombreCompleto: String
)

/**
 * Resultado del chequeo de versión (Control de Versiones, punto 1).
 *
 * @property versionLocal    Versión instalada de la app.
 * @property versionRemota   Versión que reporta la API.
 * @property mensaje         Mensaje legible para mostrar al usuario.
 */
data class ResultadoVersion(
    val versionLocal: Int,
    val versionRemota: Int,
    val mensaje: String
)

/**
 * Envoltorio genérico para el resultado de una operación.
 *
 * Permite propagar de forma clara si una llamada fue exitosa o falló,
 * cumpliendo con el manejo de errores pedido por la prueba.
 * Se usa en lugar de lanzar excepciones hacia la UI.
 */
sealed class Resultado<out T> {
    /** Operación exitosa: contiene el dato obtenido. */
    data class Exito<out T>(val dato: T) : Resultado<T>()

    /** Operación fallida: contiene un mensaje de error legible. */
    data class Error(val mensaje: String) : Resultado<Nothing>()
}
