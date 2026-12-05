package com.vyxorix.clyro.data.local

import com.vyxorix.clyro.core.database.entity.CollectionEntity
import com.vyxorix.clyro.core.database.entity.ContentItemEntity
import com.vyxorix.clyro.core.database.entity.TagEntity
import com.vyxorix.clyro.core.database.entity.TemplateEntity
import com.vyxorix.clyro.core.database.entity.WorkflowEntity
import com.vyxorix.clyro.core.database.model.ContentItemWithDetails
import com.vyxorix.clyro.domain.model.ClipboardEntry
import com.vyxorix.clyro.domain.model.ContentItem
import com.vyxorix.clyro.domain.model.Tag
import com.vyxorix.clyro.domain.model.WorkspaceCollection
import com.vyxorix.clyro.domain.model.WorkspaceEntry
import com.vyxorix.clyro.domain.model.WorkspaceTemplate
import com.vyxorix.clyro.domain.model.WorkspaceWorkflow
import com.vyxorix.clyro.domain.workflows.WorkflowEngine

fun ContentItemEntity.toDomain(): ContentItem = ContentItem(
    id = id,
    title = title,
    contentType = contentType,
    textContent = textContent,
    source = source,
    collectionId = collectionId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    lastAccessedAt = lastAccessedAt,
    pinned = pinned,
    favorite = favorite,
    archived = archived,
    expiresAt = expiresAt,
    deletedAt = deletedAt,
    protectionScope = protectionScope,
    contentFormat = contentFormat,
    languageLabel = languageLabel
)

fun CollectionEntity.toDomain(): WorkspaceCollection = WorkspaceCollection(
    id = id,
    name = name,
    description = description,
    parentId = parentId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    sortOrder = sortOrder,
    colorHex = colorHex,
    iconName = iconName,
    pinned = pinned,
    favorite = favorite
)

fun TagEntity.toDomain(): Tag = Tag(
    id = id,
    name = name,
    colorHex = colorHex,
    createdAt = createdAt
)

fun ContentItemWithDetails.toClipboardEntry(): ClipboardEntry = ClipboardEntry(
    item = item.toDomain(),
    collection = collection?.toDomain(),
    tags = tags.map { it.toDomain() }.sortedBy { it.name.lowercase() }
)

fun ContentItemWithDetails.toWorkspaceEntry(): WorkspaceEntry = WorkspaceEntry(
    item = item.toDomain(),
    collection = collection?.toDomain(),
    tags = tags.map { it.toDomain() }.sortedBy { it.name.lowercase() }
)

fun TemplateEntity.toDomain(): WorkspaceTemplate = WorkspaceTemplate(
    id = id,
    name = name,
    content = content,
    category = category,
    createdAt = createdAt,
    updatedAt = updatedAt,
    pinned = pinned,
    favorite = favorite
)

fun WorkflowEntity.toDomain(): WorkspaceWorkflow = WorkspaceWorkflow(
    id = id,
    name = name,
    description = description,
    steps = WorkflowEngine.decodeSteps(serializedSteps),
    createdAt = createdAt,
    updatedAt = updatedAt,
    pinned = pinned
)
