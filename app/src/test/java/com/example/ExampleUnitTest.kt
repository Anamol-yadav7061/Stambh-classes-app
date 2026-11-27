package com.example

import com.example.data.InputValidator
import com.example.data.StambhRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `indian phone validation normalizes valid formats and rejects invalid`() {
        assertEquals("9210211249", InputValidator.normalizeIndianPhone("+91 92102 11249"))
        assertEquals("8809458111", InputValidator.normalizeIndianPhone("08809458111"))
        assertEquals("9693768226", InputValidator.normalizeIndianPhone("9693768226"))

        assertNull(InputValidator.normalizeIndianPhone("12345"))
        assertNull(InputValidator.normalizeIndianPhone("1234567890"))
        assertNull(InputValidator.normalizeIndianPhone("921021124900"))
    }

    @Test
    fun `dob dd_MM validation handles optional empty and invalid calendar dates`() {
        assertTrue(InputValidator.isValidOptionalDob(""))
        assertTrue(InputValidator.isValidOptionalDob("15/08"))
        assertTrue(InputValidator.isValidOptionalDob("29/02"))

        assertFalse(InputValidator.isValidOptionalDob("31/02"))
        assertFalse(InputValidator.isValidOptionalDob("31/04"))
        assertFalse(InputValidator.isValidOptionalDob("15/13"))
        assertFalse(InputValidator.isValidOptionalDob("15-08"))
    }

    @Test
    fun `quiz csv parser handles pipe, quoted commas, BOM, and Hindi UTF8`() {
        val raw = "\uFEFFquestionHi|questionEn|optA|optB|optC|optD|correctIdx|exp\n" +
            "बिहार की राजधानी क्या है?|What is capital of Bihar?|पटना|गया|गोह|औरंगाबाद|0|पटना राजधानी है\n" +
            "\"2, 4, 6 का औसत?\",\"Average of 2, 4, 6?\",3,4,5,6,1,\"(2+4+6)/3 = 4\""

        val parsed = StambhRepository.parseQuizQuestionsCsv(raw)
        assertEquals(2, parsed.size)
        assertEquals("बिहार की राजधानी क्या है?", parsed[0].questionHi)
        assertEquals(listOf("पटना", "गया", "गोह", "औरंगाबाद"), parsed[0].optionsHi)
        assertEquals(0L, parsed[0].correctIndex)

        assertEquals("2, 4, 6 का औसत?", parsed[1].questionHi)
        assertEquals(listOf("3", "4", "5", "6"), parsed[1].optionsHi)
        assertEquals(1L, parsed[1].correctIndex)
        assertEquals("(2+4+6)/3 = 4", parsed[1].explanationHi)
    }
}
