package com.example.aplicacion_tecnica

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun parsesVersionResponses() {
        assertEquals(100, com.example.aplicacion_tecnica.data.remote.parsearVersion("100"))
        assertEquals(100, com.example.aplicacion_tecnica.data.remote.parsearVersion("\"100\""))
        assertEquals(100, com.example.aplicacion_tecnica.data.remote.parsearVersion("\n 100 \n"))
    }

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }
}