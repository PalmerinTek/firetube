package com.palmerintech.firetube.extractor

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.schabi.newpipe.extractor.exceptions.ContentNotAvailableException
import org.schabi.newpipe.extractor.exceptions.PrivateContentException
import java.io.IOException

class RetryingUnavailableTest {

    private var calls = 0

    /** Runs a block that throws [failures] in turn, then returns "ok". */
    private fun run(vararg failures: Exception): String = runBlocking {
        retryingUnavailable(delayMs = 0) {
            failures.getOrNull(calls++)?.let { throw it }
            "ok"
        }
    }

    @Test
    fun secondTryIsUsedAfterAPlainUnavailable() {
        assertEquals("ok", run(ContentNotAvailableException("gone")))
        assertEquals(2, calls)
    }

    @Test
    fun aSecondUnavailableIsThrown() {
        val again = ContentNotAvailableException("still gone")
        val thrown = assertThrows(ContentNotAvailableException::class.java) {
            run(ContentNotAvailableException("gone"), again)
        }
        assertEquals("still gone", thrown.message)
        assertEquals(2, calls)
    }

    @Test
    fun specificReasonsAreNotRetried() {
        assertThrows(PrivateContentException::class.java) { run(PrivateContentException("private")) }
        assertEquals(1, calls)
    }

    @Test
    fun otherErrorsAreNotRetried() {
        assertThrows(IOException::class.java) { run(IOException("offline")) }
        assertEquals(1, calls)
    }
}
