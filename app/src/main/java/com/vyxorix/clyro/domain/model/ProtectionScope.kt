package com.vyxorix.clyro.domain.model

/**
 * Boundary classification separating ordinary workspace items from Private Vault records.
 */
enum class ProtectionScope {
    STANDARD,
    VAULT
}
