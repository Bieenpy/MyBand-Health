package com.mybandhealth.app

import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

object Util {
    fun hash(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString("") { "%02x".format(it) }

    fun fmtDate(ms: Long): String =
        SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID")).format(Date(ms))

    fun fmtDay(ms: Long): String =
        SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date(ms))

    fun next7Days(): List<String> = (0..6).map { LocalDate.now().plusDays(it.toLong()).toString() }

    val timeSlots = listOf("09:00", "10:00", "11:00", "13:00", "14:00", "15:00", "16:00")

    val goals = listOf("Menurunkan berat badan", "Menambah massa otot", "Meningkatkan stamina", "Menjaga kebugaran")
    val levels = listOf("Pemula", "Menengah", "Lanjutan")
    val dietPrefs = listOf("Tanpa pantangan", "Vegetarian", "Rendah karbo")
    val bodyTypes = listOf("Ectomorph", "Mesomorph", "Endomorph")

    /** Menyusun rekomendasi workout & diet (UC-3). Mengembalikan Pair(workout, diet). */
    fun generatePlan(goal: String, level: String, days: Int, pref: String): Pair<String, String> {
        val sets = when (level) {
            "Pemula" -> "2 set x 12 repetisi"
            "Menengah" -> "3 set x 10 repetisi"
            else -> "4 set x 8 repetisi"
        }
        val pool = when (goal) {
            "Menurunkan berat badan" -> listOf(
                "Jalan cepat/jogging 30 menit", "HIIT 20 menit", "Bersepeda 40 menit",
                "Sirkuit seluruh tubuh ($sets)", "Lompat tali 15 menit + core", "Renang 30 menit"
            )
            "Menambah massa otot" -> listOf(
                "Dada & triceps ($sets)", "Punggung & biceps ($sets)", "Kaki & glutes ($sets)",
                "Bahu & core ($sets)", "Full body compound ($sets)", "Kardio ringan 20 menit"
            )
            "Meningkatkan stamina" -> listOf(
                "Lari interval 25 menit", "Bersepeda 45 menit", "Renang 30 menit",
                "Jogging santai 40 menit", "Sirkuit kardio 30 menit", "Naik tangga/hiking 40 menit"
            )
            else -> listOf(
                "Jalan cepat 30 menit", "Yoga/stretching 25 menit", "Latihan beban ringan ($sets)",
                "Bersepeda santai 30 menit", "Core & mobilitas 20 menit", "Renang 20 menit"
            )
        }
        val dayNames = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
        val idx = when (days) {
            2 -> listOf(0, 3)
            3 -> listOf(0, 2, 4)
            4 -> listOf(0, 1, 3, 4)
            5 -> listOf(0, 1, 2, 3, 4)
            else -> listOf(0, 1, 2, 3, 4, 5)
        }
        val workout = idx.mapIndexed { k, i -> "${dayNames[i]}: ${pool[k % pool.size]}" }
            .joinToString("\n") +
            "\nHari lainnya istirahat aktif. Lakukan pemanasan 5-10 menit sebelum latihan."

        val focus = when (goal) {
            "Menurunkan berat badan" -> "Defisit kalori ringan, perbanyak sayur dan protein, kurangi gula dan gorengan."
            "Menambah massa otot" -> "Surplus kalori ringan, protein di setiap waktu makan, karbohidrat kompleks sebelum latihan."
            "Meningkatkan stamina" -> "Karbohidrat kompleks cukup, jaga hidrasi, tambahkan buah sebagai camilan."
            else -> "Pola makan seimbang: karbohidrat, protein, lemak sehat, serta sayur dan buah."
        }
        val protein = when (pref) {
            "Vegetarian" -> "tahu, tempe, kacang-kacangan, telur"
            "Rendah karbo" -> "ayam, ikan, telur, tahu (batasi nasi/roti putih, utamakan sayur)"
            else -> "ayam, ikan, telur, tempe"
        }
        val diet = "$focus\n" +
            "Sarapan: oatmeal/telur + buah\n" +
            "Makan siang: sumber protein ($protein) + sayur + karbohidrat kompleks\n" +
            "Camilan: buah, yogurt, atau kacang panggang\n" +
            "Makan malam: porsi lebih ringan, protein + sayur\n" +
            "Minum air putih minimal 2 liter per hari.\n" +
            "Catatan: rekomendasi umum, bukan pengganti saran dokter/ahli gizi."
        return workout to diet
    }
}
