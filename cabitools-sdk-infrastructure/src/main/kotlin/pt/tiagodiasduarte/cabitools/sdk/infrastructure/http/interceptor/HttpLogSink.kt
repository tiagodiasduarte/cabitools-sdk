package pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.interceptor

import pt.tiagodiasduarte.cabitools.sdk.infrastructure.http.local.HttpLogEntity

/** Receives finished calls from the interceptor. Must not block or throw. */
internal fun interface HttpLogSink {
    fun save(log: HttpLogEntity, requestBody: String?, responseBody: String?)
}
