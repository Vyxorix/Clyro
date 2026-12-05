package com.vyxorix.clyro.domain.model

/**
 * Built-in v1 content types supported by CLYRO.
 * Video is intentionally excluded from v1 scope.
 */
enum class ContentType {
    TEXT,
    NOTE,
    CODE_SNIPPET,
    MARKDOWN,
    CLIPBOARD,
    URL,
    IMAGE,
    DOCUMENT,
    FILE,
    TEMPLATE,
    WORKFLOW
}
