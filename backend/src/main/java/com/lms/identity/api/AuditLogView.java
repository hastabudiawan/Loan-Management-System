package com.lms.identity.api;

import java.time.Instant;
import java.util.UUID;

public record AuditLogView(
        UUID id,
        Instant occurredAt,
        String actor,
        String action,
        String entityType,
        String entityId,
        String correlationId,
        String details) {
}