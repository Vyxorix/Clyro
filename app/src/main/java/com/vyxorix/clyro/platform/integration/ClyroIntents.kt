package com.vyxorix.clyro.platform.integration

import android.content.Context
import android.content.Intent
import com.vyxorix.clyro.MainActivity
import com.vyxorix.clyro.domain.model.ClyroQuickAction

/**
 * Shared intent action constants and helpers for CLYRO shortcuts, widgets, and item deep links.
 */
object ClyroIntents {
    const val ACTION_QUICK_CAPTURE = "com.vyxorix.clyro.action.QUICK_CAPTURE"
    const val ACTION_NEW_NOTE = "com.vyxorix.clyro.action.NEW_NOTE"
    const val ACTION_OPEN_SEARCH = "com.vyxorix.clyro.action.OPEN_SEARCH"
    const val ACTION_OPEN_TOOLS = "com.vyxorix.clyro.action.OPEN_TOOLS"
    const val ACTION_OPEN_BACKUP = "com.vyxorix.clyro.action.OPEN_BACKUP"
    const val ACTION_OPEN_ITEM = "com.vyxorix.clyro.action.OPEN_ITEM"

    const val EXTRA_ITEM_ID = "extra_item_id"
    const val EXTRA_CONTENT_TYPE = "extra_content_type"
    const val EXTRA_COLLECTION_ID = "extra_collection_id"

    fun quickActionIntent(context: Context, action: ClyroQuickAction): Intent {
        val intentAction = when (action) {
            ClyroQuickAction.QUICK_CAPTURE -> ACTION_QUICK_CAPTURE
            ClyroQuickAction.NEW_NOTE -> ACTION_NEW_NOTE
            ClyroQuickAction.OPEN_SEARCH -> ACTION_OPEN_SEARCH
            ClyroQuickAction.OPEN_TOOLS -> ACTION_OPEN_TOOLS
            ClyroQuickAction.OPEN_BACKUP -> ACTION_OPEN_BACKUP
        }
        return Intent(context, MainActivity::class.java).apply {
            this.action = intentAction
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
    }

    fun openItemIntent(
        context: Context,
        itemId: String,
        contentTypeName: String,
        collectionId: String?
    ): Intent = Intent(context, MainActivity::class.java).apply {
        action = ACTION_OPEN_ITEM
        putExtra(EXTRA_ITEM_ID, itemId)
        putExtra(EXTRA_CONTENT_TYPE, contentTypeName)
        if (collectionId != null) {
            putExtra(EXTRA_COLLECTION_ID, collectionId)
        }
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
}
