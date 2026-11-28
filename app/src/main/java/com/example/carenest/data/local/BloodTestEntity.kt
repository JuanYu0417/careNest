package com.example.carenest.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.carenest.domain.model.BloodTestRecord
import java.time.LocalDate

/**
 * Room table for blood test records. Kept separate from the domain model so the
 * database schema can evolve without affecting the UI.
 */
@Entity(
    tableName = "blood_test_records",
    indices = [Index("test_date")],
)
data class BloodTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Stored as days since 1970-01-01, which sorts correctly and needs no converter. */
    @ColumnInfo(name = "test_date") val testDateEpochDay: Long,
    @ColumnInfo(name = "total_cholesterol") val totalCholesterol: Double?,
    @ColumnInfo(name = "ldl_cholesterol") val ldlCholesterol: Double?,
    @ColumnInfo(name = "hdl_cholesterol") val hdlCholesterol: Double?,
    @ColumnInfo(name = "triglycerides") val triglycerides: Double?,
    @ColumnInfo(name = "fasting_glucose") val fastingGlucose: Double?,
    @ColumnInfo(name = "post_meal_glucose") val postMealGlucose: Double?,
    @ColumnInfo(name = "hba1c_percent") val hba1c: Double?,
)

fun BloodTestEntity.toDomain() = BloodTestRecord(
    id = id,
    testDate = LocalDate.ofEpochDay(testDateEpochDay),
    totalCholesterol = totalCholesterol,
    ldlCholesterol = ldlCholesterol,
    hdlCholesterol = hdlCholesterol,
    triglycerides = triglycerides,
    fastingGlucose = fastingGlucose,
    postMealGlucose = postMealGlucose,
    hba1c = hba1c,
)

fun BloodTestRecord.toEntity() = BloodTestEntity(
    id = id,
    testDateEpochDay = testDate.toEpochDay(),
    totalCholesterol = totalCholesterol,
    ldlCholesterol = ldlCholesterol,
    hdlCholesterol = hdlCholesterol,
    triglycerides = triglycerides,
    fastingGlucose = fastingGlucose,
    postMealGlucose = postMealGlucose,
    hba1c = hba1c,
)
