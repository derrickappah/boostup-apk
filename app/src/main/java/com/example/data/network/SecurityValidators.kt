package com.example.data.network

import android.net.Uri
import com.example.data.model.MassOrderParsedLine
import com.example.data.model.SmmService
import java.util.Locale

object SecurityValidators {

    private val URL_EXTRACT_REGEX = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)

    /**
     * Validates API base URLs. Enforces HTTPS for all public domains; allows HTTP only for
     * explicit local developer hosts (localhost, 127.0.0.1, 10.0.2.2).
     */
    fun validateServerBaseUrl(raw: String): String? {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isEmpty()) return null
        val normalized = if (!trimmed.startsWith("http://", ignoreCase = true) &&
            !trimmed.startsWith("https://", ignoreCase = true)
        ) {
            "https://$trimmed"
        } else {
            trimmed
        }
        val uri = runCatching { Uri.parse(normalized) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return null
        val host = uri.host?.lowercase(Locale.ROOT) ?: return null
        if (host.isBlank()) return null

        val isLocalDevHost = host == "localhost" || host == "127.0.0.1" || host == "10.0.2.2"
        if (scheme == "https") return normalized
        if (scheme == "http" && isLocalDevHost) return normalized
        return null
    }

    /**
     * Strictly validates external payment checkout URLs returned by the backend.
     * Blocks javascript:, file:, data:, intent:, and non-HTTPS URLs.
     */
    fun validateCheckoutUrl(raw: String?): String? {
        val trimmed = raw?.trim() ?: return null
        if (trimmed.isEmpty()) return null
        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return null
        val host = uri.host?.lowercase(Locale.ROOT) ?: return null
        if (scheme != "https" || host.isBlank()) return null
        return trimmed
    }

    /**
     * Mirrors BoostUp GH's backend order URL cleaning logic:
     * - Detects TikTok's corrupted https://(null)/ bug
     * - Extracts clean http(s):// link from pasted share text
     */
    fun sanitizeOrderLink(raw: String): Pair<String?, String?> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null to "Enter a valid link or username."
        if (trimmed.contains("(null)", ignoreCase = true)) {
            return null to "Corrupted TikTok link detected (https://(null)/...). Reopen TikTok and copy the link again."
        }
        val match = URL_EXTRACT_REGEX.find(trimmed)
        if (match != null) {
            val extracted = match.value.trimEnd('.', ',', ';', ')', ']')
            val uri = runCatching { Uri.parse(extracted) }.getOrNull()
            val scheme = uri?.scheme?.lowercase(Locale.ROOT)
            if (scheme == "https" || scheme == "http") {
                return extracted to null
            }
        }
        // Allow @username or plain handle/domain if no http scheme, normalized safely
        if (!trimmed.contains(" ") && !trimmed.contains(":")) {
            return trimmed to null
        }
        return null to "Please paste a valid https:// social link."
    }

    /**
     * Normalizes Ghana phone numbers to 10-digit local format (0XXXXXXXXX) matching
     * BoostUp GH's /api/auth/login-phone contract.
     */
    fun normalizeGhanaPhone(raw: String): String {
        var digits = raw.filter { it.isDigit() }
        if (digits.length == 12 && digits.startsWith("233")) {
            digits = "0" + digits.substring(3)
        } else if (digits.length == 9) {
            digits = "0$digits"
        }
        return digits
    }

    fun formatGhs(amount: Double): String {
        return String.format(Locale.US, "GH₵ %.2f", amount)
    }

    fun formatRate(service: SmmService): String {
        val unitLabel = if (service.effectiveRateUnit == 1000) "1K" else "${service.effectiveRateUnit}"
        return String.format(Locale.US, "GH₵ %.2f / %s", service.rate, unitLabel)
    }

    /**
     * Parses multi-line Mass Order input in `service_id | link | quantity` format.
     */
    fun parseMassOrders(
        input: String,
        services: List<SmmService>
    ): List<MassOrderParsedLine> {
        if (input.isBlank()) return emptyList()
        return input.lines().mapIndexedNotNull { idx, rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) return@mapIndexedNotNull null
            val lineNum = idx + 1
            val parts = trimmed.split("|").map { it.trim() }
            if (parts.size < 3) {
                return@mapIndexedNotNull MassOrderParsedLine(
                    lineNumber = lineNum,
                    raw = trimmed,
                    serviceIdQuery = parts.getOrElse(0) { "" },
                    matchedService = null,
                    link = parts.getOrElse(1) { "" },
                    quantity = 0,
                    estimatedCost = 0.0,
                    error = "Use format: service_id | link | quantity"
                )
            }
            val serviceKey = parts[0]
            val rawLink = parts[1]
            val qty = parts[2].replace(",", "").toIntOrNull()

            val matched = services.firstOrNull { svc ->
                svc.id.equals(serviceKey, ignoreCase = true) ||
                    svc.apiServiceId.equals(serviceKey, ignoreCase = true) ||
                    svc.id.startsWith(serviceKey, ignoreCase = true)
            }
            val (cleanLink, linkError) = sanitizeOrderLink(rawLink)

            val error = when {
                matched == null -> "Service '$serviceKey' not found in active catalog"
                linkError != null -> linkError
                qty == null || qty <= 0 -> "Invalid quantity '${parts[2]}'"
                qty < matched.minQuantity -> "Minimum quantity is ${matched.minQuantity}"
                qty > matched.maxQuantity -> "Maximum quantity is ${matched.maxQuantity}"
                else -> null
            }

            MassOrderParsedLine(
                lineNumber = lineNum,
                raw = trimmed,
                serviceIdQuery = serviceKey,
                matchedService = matched,
                link = cleanLink ?: rawLink,
                quantity = qty ?: 0,
                estimatedCost = if (matched != null && qty != null && qty > 0) matched.calculateCost(qty) else 0.0,
                error = error
            )
        }
    }
}
