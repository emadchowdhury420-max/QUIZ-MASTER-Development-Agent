package com.example

import com.example.core.config.AppConstants
import com.example.domain.model.QuizCatalogSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizMasterCoreTest {

    @Test
    fun `BDT formatting renders integer and fractional Taka cleanly`() {
        assertEquals("৳100", AppConstants.formatBdt(10_000L))
        assertEquals("৳1,000", AppConstants.formatBdt(100_000L))
        assertEquals("৳5", AppConstants.formatBdt(500L))
        assertEquals("৳125.50", AppConstants.formatBdt(12_550L))
        assertEquals("৳0", AppConstants.formatBdt(-50L))
    }

    @Test
    fun `Bangladesh and E164 mobile validation works accurately`() {
        assertEquals("+8801712345678", AppConstants.normalizeBangladeshOrE164Mobile("01712-345 678"))
        assertTrue(AppConstants.isValidMobileE164("+8801712345678"))
        assertTrue(AppConstants.isValidBangladeshPaymentNumber("01812345678"))
        assertTrue(AppConstants.isValidBangladeshPaymentNumber("+8801912345678"))
        assertFalse(AppConstants.isValidBangladeshPaymentNumber("01212345678"))
    }

    @Test
    fun `Seed catalog contains exact Phase 3 modes, 20 categories, 21 personalities, and valid 4-option bank`() {
        val modes = QuizCatalogSeed.defaultModes()
        assertEquals(5, modes.size)
        assertEquals(listOf(5, 10, 20, 30, 40), modes.map { it.questionCount })
        assertTrue(modes.none { it.revealAnswersDuringQuiz })

        val categories = QuizCatalogSeed.defaultCategories
        assertEquals(20, categories.size)

        val personalities = QuizCatalogSeed.defaultPersonalities
        assertEquals(21, personalities.size)
        assertTrue(personalities.all { it.verifiedContext.length >= 10 && it.sourceReference.isNotBlank() })

        val bank = QuizCatalogSeed.defaultQuestionBank()
        assertTrue(bank.size >= 45)
        assertTrue(bank.all { it.question.optionsBn.size == 4 && it.answerKey.correctOptionIndex in 0..3 })
        assertTrue(bank.all { it.question.status == "published" && it.question.sourceReference.isNotBlank() })
    }
}
