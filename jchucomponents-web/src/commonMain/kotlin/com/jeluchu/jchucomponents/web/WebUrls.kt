package com.jeluchu.jchucomponents.web

/** Schemes the web view hands over to the system. Anything else a page asks for is ignored. */
private val externalSchemes = setOf("tel", "mailto", "sms", "geo", "market")

internal fun schemeOf(url: String): String = url.substringBefore(':', "").lowercase()

internal fun isWebUrl(url: String): Boolean = schemeOf(url) == "http" || schemeOf(url) == "https"

internal fun isExternalUrl(url: String): Boolean = schemeOf(url) in externalSchemes

/** Host of a web address without `www.`, or an empty string. */
internal fun hostOf(url: String): String =
    if (!isWebUrl(url)) {
        ""
    } else {
        url.substringAfter("://")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .substringAfterLast('@')
            .substringBefore(':')
            .removePrefix("www.")
    }
