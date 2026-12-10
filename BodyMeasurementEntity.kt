package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "body_measurements",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["clientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["clientId"])]
)
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val clientId: Long,
    val date: Long = System.currentTimeMillis(),
    val weight: Double? = null,          // 1. Peso (kg)
    val chest: Double? = null,           // 2. Pecho (cm)
    val arm1: Double? = null,            // 3. Brazo 1 (cm)
    val arm2: Double? = null,            // 4. Brazo 2 (cm)
    val abdomen: Double? = null,         // 5. Abdomen (cm)
    val glutes: Double? = null,          // 6. Glúteo (cm)
    val thigh1: Double? = null,          // 7. Muslo 1 (cm)
    val thigh2: Double? = null,          // 8. Muslo 2 (cm)
    val calf1: Double? = null,           // 9. Pantorrilla 1 (cm)
    val calf2: Double? = null,           // 10. Pantorrilla 2 (cm)
    val leg1: Double? = null,            // 11. Pierna 1 (cm)
    val leg2: Double? = null,            // 12. Pierna 2 (cm)
    val mondayPlan: String = "",         // Plan Lunes
    val tuesdayPlan: String = "",        // Plan Martes
    val wednesdayPlan: String = "",      // Plan Miércoles
    val thursdayPlan: String = "",       // Plan Jueves
    val fridayPlan: String = "",         // Plan Viernes
    val saturdayPlan: String = "",       // Plan Sábado
    val notes: String = "",
    val ownerUid: String = ""
)

