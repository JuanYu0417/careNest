package com.example.carenest.data.remote

import com.example.carenest.domain.model.BloodTestField

/** LOINC code used to look up each blood test in MedlinePlus Connect. */
val BloodTestField.loincCode: String
    get() = when (this) {
        BloodTestField.TOTAL_CHOLESTEROL -> "2093-3"
        BloodTestField.LDL_CHOLESTEROL -> "2089-1"
        BloodTestField.HDL_CHOLESTEROL -> "2085-9"
        BloodTestField.TRIGLYCERIDES -> "2571-8"
        BloodTestField.FASTING_GLUCOSE -> "1558-6"
        BloodTestField.POST_MEAL_GLUCOSE -> "1521-4"
        BloodTestField.HBA1C -> "4548-4"
    }
