package com.nongnghiepviet.tranviet.data.repository

import androidx.room.withTransaction
import com.nongnghiepviet.tranviet.data.local.database.AppDatabase
import com.nongnghiepviet.tranviet.data.local.entity.BreedingBatchEntity
import com.nongnghiepviet.tranviet.data.local.entity.BreedingLogEntity
import com.nongnghiepviet.tranviet.data.local.entity.CareScheduleEntity
import com.nongnghiepviet.tranviet.data.local.entity.EnclosureEntity
import com.nongnghiepviet.tranviet.data.local.entity.EnclosureLogEntity
import com.nongnghiepviet.tranviet.data.local.entity.FinanceTransactionEntity
import com.nongnghiepviet.tranviet.data.local.entity.PythonEntity
import com.nongnghiepviet.tranviet.data.local.entity.PythonLogEntity
import com.nongnghiepviet.tranviet.data.local.entity.SupplyEntity
import com.nongnghiepviet.tranviet.data.local.entity.SupplyTransactionEntity
import com.nongnghiepviet.tranviet.domain.repository.BackupRepository
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

class BackupRepositoryImpl @Inject constructor(
    private val db: AppDatabase
) : BackupRepository {

    override suspend fun exportToJson(): Result<String> = runCatching {
        val root = JSONObject().apply {
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
        }
        val data = JSONObject()

        data.put("enclosures", JSONArray().apply {
            db.enclosureDao().getAllSnapshot().forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id); put("code", e.code); put("name", e.name)
                    put("sizeDescription", e.sizeDescription)
                    put("temperatureC", e.temperatureC); put("humidityPercent", e.humidityPercent)
                    put("lockType", e.lockType); put("safetyVerified", e.safetyVerified)
                    put("status", e.status); put("notes", e.notes)
                    put("isArchived", e.isArchived); put("createdAt", e.createdAt); put("updatedAt", e.updatedAt)
                })
            }
        })

        data.put("enclosure_logs", JSONArray().apply {
            db.enclosureLogDao().getAllSnapshot().forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id); put("enclosureId", l.enclosureId); put("actionType", l.actionType)
                    put("eventDate", l.eventDate)
                    l.temperatureC?.let { put("temperatureC", it) }
                    l.humidityPercent?.let { put("humidityPercent", it) }
                    put("notes", l.notes); put("isArchived", l.isArchived)
                    put("createdAt", l.createdAt); put("updatedAt", l.updatedAt)
                })
            }
        })

        data.put("pythons", JSONArray().apply {
            db.pythonDao().getAllSnapshot().forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id); put("code", p.code); put("name", p.name)
                    put("genus", p.genus); put("species", p.species); put("gender", p.gender)
                    put("birthDate", p.birthDate); put("initialWeightKg", p.initialWeightKg)
                    put("currentWeightKg", p.currentWeightKg); put("lengthMeters", p.lengthMeters)
                    p.enclosureId?.let { put("enclosureId", it) }
                    put("status", p.status)
                    p.lastFedAt?.let { put("lastFedAt", it) }
                    p.lastShedAt?.let { put("lastShedAt", it) }
                    put("notes", p.notes); put("isArchived", p.isArchived)
                    put("createdAt", p.createdAt); put("updatedAt", p.updatedAt)
                })
            }
        })

        data.put("python_logs", JSONArray().apply {
            db.pythonLogDao().getAllSnapshot().forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id); put("pythonId", l.pythonId); put("logType", l.logType)
                    put("eventDate", l.eventDate)
                    l.weightKg?.let { put("weightKg", it) }
                    l.lengthMeters?.let { put("lengthMeters", it) }
                    put("preyDescription", l.preyDescription)
                    put("notes", l.notes); put("isArchived", l.isArchived)
                    put("createdAt", l.createdAt); put("updatedAt", l.updatedAt)
                })
            }
        })

        data.put("breeding_batches", JSONArray().apply {
            db.breedingBatchDao().getAllSnapshot().forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id); put("batchCode", b.batchCode)
                    put("malePythonName", b.malePythonName); put("femalePythonName", b.femalePythonName)
                    put("genus", b.genus); put("matingDate", b.matingDate)
                    b.layDate?.let { put("layDate", it) }
                    b.expectedHatchDate?.let { put("expectedHatchDate", it) }
                    put("totalEggs", b.totalEggs); put("fertileEggs", b.fertileEggs)
                    put("hatchedCount", b.hatchedCount); put("incubationTempC", b.incubationTempC)
                    put("status", b.status); put("notes", b.notes)
                    put("isArchived", b.isArchived); put("createdAt", b.createdAt); put("updatedAt", b.updatedAt)
                })
            }
        })

        data.put("breeding_logs", JSONArray().apply {
            db.breedingLogDao().getAllSnapshot().forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id); put("batchId", l.batchId); put("eventType", l.eventType)
                    put("eventDate", l.eventDate)
                    l.temperatureC?.let { put("temperatureC", it) }
                    l.humidityPercent?.let { put("humidityPercent", it) }
                    put("notes", l.notes); put("isArchived", l.isArchived)
                    put("createdAt", l.createdAt); put("updatedAt", l.updatedAt)
                })
            }
        })

        data.put("supplies", JSONArray().apply {
            db.supplyDao().getAllSnapshot().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("name", s.name); put("category", s.category)
                    put("unit", s.unit); put("quantity", s.quantity)
                    put("minThreshold", s.minThreshold); put("unitPrice", s.unitPrice)
                    put("notes", s.notes); put("isArchived", s.isArchived)
                    put("createdAt", s.createdAt); put("updatedAt", s.updatedAt)
                })
            }
        })

        data.put("supply_transactions", JSONArray().apply {
            db.supplyTransactionDao().getAllSnapshot().forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id); put("supplyId", t.supplyId); put("type", t.type)
                    put("quantity", t.quantity); put("totalCost", t.totalCost)
                    put("transactionDate", t.transactionDate)
                    put("notes", t.notes); put("isArchived", t.isArchived)
                    put("createdAt", t.createdAt); put("updatedAt", t.updatedAt)
                })
            }
        })

        data.put("finance_transactions", JSONArray().apply {
            db.financeTransactionDao().getAllSnapshot().forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id); put("type", f.type); put("amount", f.amount)
                    put("category", f.category); put("title", f.title)
                    put("transactionDate", f.transactionDate)
                    put("notes", f.notes); put("isArchived", f.isArchived)
                    put("createdAt", f.createdAt); put("updatedAt", f.updatedAt)
                })
            }
        })

        data.put("care_schedules", JSONArray().apply {
            db.careScheduleDao().getAllSnapshot().forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id); put("title", c.title); put("taskType", c.taskType)
                    put("targetName", c.targetName)
                    c.targetPythonId?.let { put("targetPythonId", it) }
                    put("scheduledDate", c.scheduledDate); put("isCompleted", c.isCompleted)
                    put("notes", c.notes); put("isArchived", c.isArchived)
                    put("createdAt", c.createdAt); put("updatedAt", c.updatedAt)
                })
            }
        })

        root.put("data", data)
        root.toString(2)
    }

    override suspend fun importFromJson(jsonText: String): Result<Unit> = runCatching {
        val root = JSONObject(jsonText)
        val version = root.optInt("version", 0)
        require(version == 1) { "Định dạng file sao lưu không được hỗ trợ (version=$version)" }
        val data = root.getJSONObject("data")

        db.withTransaction {
            clearTablesInternal()

            data.optJSONArray("enclosures")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.enclosureDao().insert(
                        EnclosureEntity(
                            id = o.getLong("id"),
                            code = o.getString("code"),
                            name = o.getString("name"),
                            sizeDescription = o.optString("sizeDescription"),
                            temperatureC = o.getDouble("temperatureC"),
                            humidityPercent = o.getDouble("humidityPercent"),
                            lockType = o.optString("lockType"),
                            safetyVerified = o.optBoolean("safetyVerified"),
                            status = o.getString("status"),
                            notes = o.optString("notes"),
                            isArchived = o.optBoolean("isArchived"),
                            createdAt = o.optLong("createdAt"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }

            data.optJSONArray("enclosure_logs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.enclosureLogDao().insert(
                        EnclosureLogEntity(
                            id = o.getLong("id"),
                            enclosureId = o.getLong("enclosureId"),
                            actionType = o.getString("actionType"),
                            eventDate = o.getLong("eventDate"),
                            temperatureC = if (o.has("temperatureC")) o.getDouble("temperatureC") else null,
                            humidityPercent = if (o.has("humidityPercent")) o.getDouble("humidityPercent") else null,
                            notes = o.optString("notes"),
                            isArchived = o.optBoolean("isArchived"),
                            createdAt = o.optLong("createdAt"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }

            data.optJSONArray("pythons")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.pythonDao().insert(
                        PythonEntity(
                            id = o.getLong("id"),
                            code = o.getString("code"),
                            name = o.getString("name"),
                            genus = o.getString("genus"),
                            species = o.getString("species"),
                            gender = o.getString("gender"),
                            birthDate = o.getLong("birthDate"),
                            initialWeightKg = o.getDouble("initialWeightKg"),
                            currentWeightKg = o.getDouble("currentWeightKg"),
                            lengthMeters = o.getDouble("lengthMeters"),
                            enclosureId = if (o.has("enclosureId")) o.getLong("enclosureId") else null,
                            status = o.getString("status"),
                            lastFedAt = if (o.has("lastFedAt")) o.getLong("lastFedAt") else null,
                            lastShedAt = if (o.has("lastShedAt")) o.getLong("lastShedAt") else null,
                            notes = o.optString("notes"),
                            isArchived = o.optBoolean("isArchived"),
                            createdAt = o.optLong("createdAt"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }

            data.optJSONArray("python_logs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.pythonLogDao().insert(
                        PythonLogEntity(
                            id = o.getLong("id"),
                            pythonId = o.getLong("pythonId"),
                            logType = o.getString("logType"),
                            eventDate = o.getLong("eventDate"),
                            weightKg = if (o.has("weightKg")) o.getDouble("weightKg") else null,
                            lengthMeters = if (o.has("lengthMeters")) o.getDouble("lengthMeters") else null,
                            preyDescription = o.optString("preyDescription"),
                            notes = o.optString("notes"),
                            isArchived = o.optBoolean("isArchived"),
                            createdAt = o.optLong("createdAt"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }

            data.optJSONArray("breeding_batches")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.breedingBatchDao().insert(
                        BreedingBatchEntity(
                            id = o.getLong("id"),
                            batchCode = o.getString("batchCode"),
                            malePythonName = o.getString("malePythonName"),
                            femalePythonName = o.getString("femalePythonName"),
                            genus = o.getString("genus"),
                            matingDate = o.getLong("matingDate"),
                            layDate = if (o.has("layDate")) o.getLong("layDate") else null,
                            expectedHatchDate = if (o.has("expectedHatchDate")) o.getLong("expectedHatchDate") else null,
                            totalEggs = o.optInt("totalEggs"),
                            fertileEggs = o.optInt("fertileEggs"),
                            hatchedCount = o.optInt("hatchedCount"),
                            incubationTempC = o.optDouble("incubationTempC", 31.5),
                            status = o.getString("status"),
                            notes = o.optString("notes"),
                            isArchived = o.optBoolean("isArchived"),
                            createdAt = o.optLong("createdAt"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }

            data.optJSONArray("breeding_logs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.breedingLogDao().insert(
                        BreedingLogEntity(
                            id = o.getLong("id"),
                            batchId = o.getLong("batchId"),
                            eventType = o.getString("eventType"),
                            eventDate = o.getLong("eventDate"),
                            temperatureC = if (o.has("temperatureC")) o.getDouble("temperatureC") else null,
                            humidityPercent = if (o.has("humidityPercent")) o.getDouble("humidityPercent") else null,
                            notes = o.optString("notes"),
                            isArchived = o.optBoolean("isArchived"),
                            createdAt = o.optLong("createdAt"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }

            data.optJSONArray("supplies")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.supplyDao().insert(
                        SupplyEntity(
                            id = o.getLong("id"),
                            name = o.getString("name"),
                            category = o.getString("category"),
                            unit = o.getString("unit"),
                            quantity = o.getDouble("quantity"),
                            minThreshold = o.getDouble("minThreshold"),
                            unitPrice = o.optLong("unitPrice"),
                            notes = o.optString("notes"),
                            isArchived = o.optBoolean("isArchived"),
                            createdAt = o.optLong("createdAt"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }

            data.optJSONArray("supply_transactions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.supplyTransactionDao().insert(
                        SupplyTransactionEntity(
                            id = o.getLong("id"),
                            supplyId = o.getLong("supplyId"),
                            type = o.getString("type"),
                            quantity = o.getDouble("quantity"),
                            totalCost = o.optLong("totalCost"),
                            transactionDate = o.getLong("transactionDate"),
                            notes = o.optString("notes"),
                            isArchived = o.optBoolean("isArchived"),
                            createdAt = o.optLong("createdAt"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }

            data.optJSONArray("finance_transactions")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.financeTransactionDao().insert(
                        FinanceTransactionEntity(
                            id = o.getLong("id"),
                            type = o.getString("type"),
                            amount = o.getLong("amount"),
                            category = o.getString("category"),
                            title = o.getString("title"),
                            transactionDate = o.getLong("transactionDate"),
                            notes = o.optString("notes"),
                            isArchived = o.optBoolean("isArchived"),
                            createdAt = o.optLong("createdAt"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }

            data.optJSONArray("care_schedules")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.careScheduleDao().insert(
                        CareScheduleEntity(
                            id = o.getLong("id"),
                            title = o.getString("title"),
                            taskType = o.getString("taskType"),
                            targetName = o.optString("targetName"),
                            targetPythonId = if (o.has("targetPythonId")) o.getLong("targetPythonId") else null,
                            scheduledDate = o.getLong("scheduledDate"),
                            isCompleted = o.optBoolean("isCompleted"),
                            notes = o.optString("notes"),
                            isArchived = o.optBoolean("isArchived"),
                            createdAt = o.optLong("createdAt"),
                            updatedAt = o.optLong("updatedAt")
                        )
                    )
                }
            }
        }
    }

    override suspend fun clearAllData(): Result<Unit> = runCatching {
        db.withTransaction {
            clearTablesInternal()
        }
    }

    private suspend fun clearTablesInternal() {
        db.pythonLogDao().deleteAll()
        db.pythonDao().deleteAll()
        db.enclosureLogDao().deleteAll()
        db.enclosureDao().deleteAll()
        db.breedingLogDao().deleteAll()
        db.breedingBatchDao().deleteAll()
        db.supplyTransactionDao().deleteAll()
        db.supplyDao().deleteAll()
        db.financeTransactionDao().deleteAll()
        db.careScheduleDao().deleteAll()
    }
}

