package com.example.core.config

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object AppConstants {
    const val BRAND_NAME = "QUIZ MASTER"
    const val BRAND_TAGLINE = "LEARN • PLAY • WIN"
    const val SUPER_ADMIN_EMAIL = "emadchowdhury420@gmail.com"
    const val START_IO_APP_ID = "211152589"
    const val TERMS_VERSION = "v1.0-2026"
    const val MIN_AGE_YEARS = 18

    const val CURRENCY_CODE = "BDT"
    const val DEFAULT_MIN_WITHDRAWAL_PAISA = 10_000L // ৳100
    const val DEFAULT_MAX_DAILY_WITHDRAWAL_PAISA = 500_000L // ৳5,000
    const val DEFAULT_REFERRAL_COMMISSION_PAISA = 500L // ৳5
    const val REFERRAL_MIN_VALID_QUIZZES = 5
    const val REFERRAL_VALIDATION_DAYS = 7

    val DEFAULT_DAILY_PRIZE_TIERS_PAISA = listOf(10_000L, 5_000L, 3_000L, 2_000L, 1_000L)
    val DEFAULT_WEEKLY_PRIZE_TIERS_PAISA = listOf(100_000L, 50_000L, 30_000L)

    const val DEFAULT_AD_CONFIG_DOC_ID = "default"
    const val GLOBAL_SETTINGS_DOC_ID = "global"

    fun formatBdt(paisa: Long): String {
        val safePaisa = paisa.coerceAtLeast(0L)
        val taka = safePaisa / 100L
        val rem = safePaisa % 100L
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return if (rem == 0L) {
            "৳${formatter.format(taka)}"
        } else {
            "৳${formatter.format(taka)}.${rem.toString().padStart(2, '0')}"
        }
    }

    fun normalizeBangladeshOrE164Mobile(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[\\s\\-()]"), "")
        return when {
            cleaned.startsWith("+") -> cleaned
            cleaned.startsWith("880") && cleaned.length == 13 -> "+$cleaned"
            cleaned.startsWith("01") && cleaned.length == 11 -> "+88$cleaned"
            cleaned.startsWith("1") && cleaned.length == 10 -> "+880$cleaned"
            else -> cleaned
        }
    }

    fun isValidMobileE164(mobile: String): Boolean {
        return Regex("^\\+?[0-9]{7,19}$").matches(mobile)
    }

    fun isValidBangladeshPaymentNumber(number: String): Boolean {
        val cleaned = number.trim().replace(Regex("[\\s\\-]"), "")
        return Regex("^(\\+?880|0)?1[3-9][0-9]{8}$").matches(cleaned)
    }

    fun maskMobileNumber(mobile: String): String {
        val cleaned = mobile.trim()
        if (cleaned.length <= 5) return cleaned
        val prefix = cleaned.take(cleaned.length.coerceAtMost(6))
        val suffix = cleaned.takeLast(3)
        return "$prefix••••$suffix"
    }

    fun generateReferralCode(uid: String): String {
        val clean = uid.uppercase(Locale.US).replace(Regex("[^A-Z0-9]"), "")
        val suffix = clean.take(6).padEnd(6, 'X')
        return "QM$suffix"
    }

    fun currentDailyPeriodKey(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("Asia/Dhaka")
        return "daily_${sdf.format(Date(nowMs))}"
    }

    fun currentCompetitionDate(nowMs: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("Asia/Dhaka")
        return sdf.format(Date(nowMs))
    }

    fun currentWeeklyPeriodKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"), Locale.US)
        cal.timeInMillis = nowMs
        cal.minimalDaysInFirstWeek = 4
        cal.firstDayOfWeek = Calendar.SATURDAY
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR).toString().padStart(2, '0')
        return "weekly_${year}_W$week"
    }

    fun currentWeekShortKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka"), Locale.US)
        cal.timeInMillis = nowMs
        cal.minimalDaysInFirstWeek = 4
        cal.firstDayOfWeek = Calendar.SATURDAY
        val year = cal.get(Calendar.YEAR)
        val week = cal.get(Calendar.WEEK_OF_YEAR).toString().padStart(2, '0')
        return "$year-W$week"
    }

    fun isValidDocumentId(id: String): Boolean {
        return id.isNotBlank() && id.length <= 128 && Regex("^[a-zA-Z0-9_\\-]+$").matches(id)
    }
}
