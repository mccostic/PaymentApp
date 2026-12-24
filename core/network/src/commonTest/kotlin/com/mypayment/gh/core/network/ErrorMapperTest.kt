package com.mypayment.gh.core.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ErrorMapperTest {

    @Test
    fun `reads the backend message from an error body`() {
        val body = """{"ok":false,"message":"Phone must be in E.164 format, e.g. +31612345678","meta":[]}"""

        assertEquals("Phone must be in E.164 format, e.g. +31612345678", ErrorMapper.parseErrorMessage(body))
    }

    @Test
    fun `returns null when there is no usable message`() {
        listOf("", "<html>Bad gateway</html>", "[]", "{}", """{"message":null}""", """{"message":" "}""", """{"message":{}}""")
            .forEach { assertNull(ErrorMapper.parseErrorMessage(it), it) }
    }
}
