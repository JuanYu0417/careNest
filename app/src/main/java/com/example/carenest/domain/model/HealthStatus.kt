package com.example.carenest.domain.model

/**
 * Result of comparing a measurement against its reference range.
 * Declaration order is severity order (used to pick a record's overall status).
 */
enum class HealthStatus {
    NORMAL,
    BORDERLINE,
    LOW,
    HIGH,
}
