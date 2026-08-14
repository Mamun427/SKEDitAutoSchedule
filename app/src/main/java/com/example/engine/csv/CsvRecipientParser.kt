package com.example.engine.csv

import com.example.data.model.RecipientEntity

data class CsvParseResult(
    val validRecipients: List<RecipientEntity>,
    val duplicateCount: Int,
    val invalidRowsCount: Int,
    val totalRowsParsed: Int,
    val errors: List<String>
)

object CsvRecipientParser {

    fun parseCsv(csvText: String, defaultCategory: String = "Imported"): CsvParseResult {
        val lines = csvText.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) {
            return CsvParseResult(emptyList(), 0, 0, 0, listOf("CSV is empty"))
        }

        val validList = mutableListOf<RecipientEntity>()
        val seenPhones = mutableSetOf<String>()
        var duplicates = 0
        var invalid = 0
        val errors = mutableListOf<String>()

        // Check if first row is header
        val firstLine = lines.first().lowercase()
        val hasHeader = firstLine.contains("name") || firstLine.contains("phone") || firstLine.contains("email")
        val dataRows = if (hasHeader) lines.drop(1) else lines

        for ((index, row) in dataRows.withIndex()) {
            val tokens = parseCsvLine(row)
            if (tokens.isEmpty()) {
                invalid++
                continue
            }

            val name = tokens.getOrNull(0)?.trim() ?: ""
            val phone = tokens.getOrNull(1)?.trim() ?: ""
            val email = tokens.getOrNull(2)?.trim() ?: ""
            val category = tokens.getOrNull(3)?.trim()?.ifBlank { defaultCategory } ?: defaultCategory

            if (name.isBlank() && phone.isBlank()) {
                invalid++
                errors.add("Row ${index + 1}: Name and phone cannot both be blank")
                continue
            }

            val cleanPhone = phone.replace("[^0-9+]".toRegex(), "")
            if (cleanPhone.isNotBlank() && seenPhones.contains(cleanPhone)) {
                duplicates++
                continue
            }

            if (cleanPhone.isNotBlank()) {
                seenPhones.add(cleanPhone)
            }

            validList.add(
                RecipientEntity(
                    name = name.ifBlank { "Contact ${validList.size + 1}" },
                    phoneNumber = phone,
                    email = email,
                    listCategory = category
                )
            )
        }

        return CsvParseResult(
            validRecipients = validList,
            duplicateCount = duplicates,
            invalidRowsCount = invalid,
            totalRowsParsed = dataRows.size,
            errors = errors
        )
    }

    private fun parseCsvLine(line: String): List<String> {
        val tokens = mutableListOf<String>()
        val sb = java.lang.StringBuilder()
        var inQuotes = false

        for (ch in line) {
            when {
                ch == '\"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    tokens.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(ch)
            }
        }
        tokens.add(sb.toString())
        return tokens
    }
}
