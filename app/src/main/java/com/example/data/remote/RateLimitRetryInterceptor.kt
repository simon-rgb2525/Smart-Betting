package com.example.data.remote

import com.example.domain.model.ProviderAvailability
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class RateLimitRetryInterceptor(
    private val providerId: String,
    private val healthRegistry: ProviderHealthRegistry,
    private val maxRetries: Int = 2
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var attempt = 0
        var delayMs = 600L

        while (true) {
            val response: Response = try {
                chain.proceed(request)
            } catch (ioe: IOException) {
                if (attempt >= maxRetries) {
                    healthRegistry.updateProvider(
                        providerId = providerId,
                        availability = ProviderAvailability.ERROR,
                        statusNote = "Network error: ${ioe.localizedMessage ?: "Connection failed"}"
                    )
                    throw ioe
                }
                Thread.sleep(delayMs)
                attempt++
                delayMs *= 2
                continue
            }

            val remainingHeader = response.header("x-requests-remaining")
                ?: response.header("X-Requests-Available-Minute")
                ?: response.header("x-ratelimit-requests-remaining")
            val remainingQuota = remainingHeader?.toIntOrNull()

            if (response.isSuccessful) {
                healthRegistry.updateProvider(
                    providerId = providerId,
                    availability = ProviderAvailability.READY,
                    remainingQuota = remainingQuota,
                    lastSyncedEpochMs = System.currentTimeMillis(),
                    statusNote = if (remainingQuota != null) {
                        "Connected • $remainingQuota requests remaining"
                    } else {
                        "Connected • Synced successfully"
                    }
                )
                return response
            }

            if (response.code == 429) {
                healthRegistry.updateProvider(
                    providerId = providerId,
                    availability = ProviderAvailability.RATE_LIMITED,
                    remainingQuota = 0,
                    statusNote = "Rate limit exceeded (HTTP 429). Serving cached data."
                )
                if (attempt >= maxRetries) return response
                response.close()
                Thread.sleep(delayMs * 2)
                attempt++
                delayMs *= 2
                continue
            }

            if (response.code in listOf(502, 503, 504) && attempt < maxRetries) {
                response.close()
                Thread.sleep(delayMs)
                attempt++
                delayMs *= 2
                continue
            }

            healthRegistry.updateProvider(
                providerId = providerId,
                availability = ProviderAvailability.ERROR,
                remainingQuota = remainingQuota,
                statusNote = "Provider returned HTTP ${response.code}"
            )
            return response
        }
    }
}
