package com.vyxorix.clyro.domain.model

/**
 * Supported note and snippet formatting modes in CLYRO v1.
 */
enum class NoteFormat(val label: String) {
    PLAIN("Plain text"),
    MARKDOWN("Markdown"),
    RICH_TEXT("Rich text"),
    CODE("Code snippet")
}
