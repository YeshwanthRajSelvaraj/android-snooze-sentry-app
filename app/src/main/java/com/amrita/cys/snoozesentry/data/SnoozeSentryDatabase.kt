package com.amrita.cys.snoozesentry.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class SnoozeSentryDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "snooze_sentry.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_SESSIONS = "sessions"
        const val TABLE_EVENTS = "intrusion_events"
        const val TABLE_APP_USAGE = "app_usage"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_SESSIONS (
                id INTEGER PRIMARY KEY,
                start_time INTEGER,
                end_time INTEGER,
                status TEXT,
                motion_events_count INTEGER,
                max_motion_g REAL,
                snooze_detected INTEGER,
                apps_opened_count INTEGER
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_EVENTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                session_id INTEGER,
                timestamp INTEGER,
                event_type TEXT,
                details TEXT,
                photo_path TEXT,
                severity TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_APP_USAGE (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                session_id INTEGER,
                package_name TEXT,
                app_name TEXT,
                last_time_used INTEGER,
                foreground_time_ms INTEGER,
                is_suspicious INTEGER,
                category TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_APP_USAGE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EVENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SESSIONS")
        onCreate(db)
    }

    fun insertSession(session: MonitoringSession) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", session.id)
            put("start_time", session.startTime)
            put("end_time", session.endTime)
            put("status", session.status.name)
            put("motion_events_count", session.motionEventsCount)
            put("max_motion_g", session.maxMotionG)
            put("snooze_detected", if (session.snoozeDetected) 1 else 0)
            put("apps_opened_count", session.appsOpenedCount)
        }
        db.insertWithOnConflict(TABLE_SESSIONS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun updateSession(session: MonitoringSession) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("end_time", session.endTime)
            put("status", session.status.name)
            put("motion_events_count", session.motionEventsCount)
            put("max_motion_g", session.maxMotionG)
            put("snooze_detected", if (session.snoozeDetected) 1 else 0)
            put("apps_opened_count", session.appsOpenedCount)
        }
        db.update(TABLE_SESSIONS, values, "id = ?", arrayOf(session.id.toString()))
    }

    fun insertEvent(event: IntrusionEvent) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("session_id", event.sessionId)
            put("timestamp", event.timestamp)
            put("event_type", event.eventType)
            put("details", event.details)
            put("photo_path", event.photoPath)
            put("severity", event.severity.name)
        }
        db.insert(TABLE_EVENTS, null, values)
    }

    fun insertAppUsage(sessionId: Long, app: AppUsageItem) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("session_id", sessionId)
            put("package_name", app.packageName)
            put("app_name", app.appName)
            put("last_time_used", app.lastTimeUsed)
            put("foreground_time_ms", app.foregroundTimeMs)
            put("is_suspicious", if (app.isSuspicious) 1 else 0)
            put("category", app.category)
        }
        db.insert(TABLE_APP_USAGE, null, values)
    }

    fun getEventsForSession(sessionId: Long): List<IntrusionEvent> {
        val list = mutableListOf<IntrusionEvent>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_EVENTS,
            null,
            "session_id = ?",
            arrayOf(sessionId.toString()),
            null,
            null,
            "timestamp ASC"
        )
        cursor.use {
            val idCol = it.getColumnIndexOrThrow("id")
            val sessCol = it.getColumnIndexOrThrow("session_id")
            val timeCol = it.getColumnIndexOrThrow("timestamp")
            val typeCol = it.getColumnIndexOrThrow("event_type")
            val detCol = it.getColumnIndexOrThrow("details")
            val photoCol = it.getColumnIndexOrThrow("photo_path")
            val sevCol = it.getColumnIndexOrThrow("severity")

            while (it.moveToNext()) {
                val sevStr = it.getString(sevCol)
                val sev = try { EventSeverity.valueOf(sevStr) } catch (_: Exception) { EventSeverity.INFO }
                list.add(
                    IntrusionEvent(
                        id = it.getLong(idCol),
                        sessionId = it.getLong(sessCol),
                        timestamp = it.getLong(timeCol),
                        eventType = it.getString(typeCol),
                        details = it.getString(detCol),
                        photoPath = it.getString(photoCol),
                        severity = sev
                    )
                )
            }
        }
        return list
    }

    fun getAppUsageForSession(sessionId: Long): List<AppUsageItem> {
        val list = mutableListOf<AppUsageItem>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_APP_USAGE,
            null,
            "session_id = ?",
            arrayOf(sessionId.toString()),
            null,
            null,
            "last_time_used DESC"
        )
        cursor.use {
            val pkgCol = it.getColumnIndexOrThrow("package_name")
            val nameCol = it.getColumnIndexOrThrow("app_name")
            val timeCol = it.getColumnIndexOrThrow("last_time_used")
            val fgCol = it.getColumnIndexOrThrow("foreground_time_ms")
            val suspCol = it.getColumnIndexOrThrow("is_suspicious")
            val catCol = it.getColumnIndexOrThrow("category")

            while (it.moveToNext()) {
                val timeUsed = it.getLong(timeCol)
                val fmt = java.text.SimpleDateFormat("hh:mm:ss a", java.util.Locale.US).format(java.util.Date(timeUsed))
                list.add(
                    AppUsageItem(
                        packageName = it.getString(pkgCol),
                        appName = it.getString(nameCol),
                        lastTimeUsed = timeUsed,
                        foregroundTimeMs = it.getLong(fgCol),
                        isSuspicious = it.getInt(suspCol) == 1,
                        category = it.getString(catCol),
                        formattedTime = fmt
                    )
                )
            }
        }
        return list
    }

    fun getAllSessions(): List<MonitoringSession> {
        val list = mutableListOf<MonitoringSession>()
        val db = readableDatabase
        val cursor = db.query(TABLE_SESSIONS, null, null, null, null, null, "start_time DESC")
        cursor.use {
            val idCol = it.getColumnIndexOrThrow("id")
            val startCol = it.getColumnIndexOrThrow("start_time")
            val endCol = it.getColumnIndexOrThrow("end_time")
            val statusCol = it.getColumnIndexOrThrow("status")
            val motionCol = it.getColumnIndexOrThrow("motion_events_count")
            val gCol = it.getColumnIndexOrThrow("max_motion_g")
            val snoozeCol = it.getColumnIndexOrThrow("snooze_detected")
            val appsCol = it.getColumnIndexOrThrow("apps_opened_count")

            while (it.moveToNext()) {
                val stStr = it.getString(statusCol)
                val st = try { SessionStatus.valueOf(stStr) } catch (_: Exception) { SessionStatus.IDLE }
                list.add(
                    MonitoringSession(
                        id = it.getLong(idCol),
                        startTime = it.getLong(startCol),
                        endTime = it.getLong(endCol),
                        status = st,
                        motionEventsCount = it.getInt(motionCol),
                        maxMotionG = it.getFloat(gCol),
                        snoozeDetected = it.getInt(snoozeCol) == 1,
                        appsOpenedCount = it.getInt(appsCol)
                    )
                )
            }
        }
        return list
    }
}
