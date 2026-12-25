package com.stepbystep.app.db

import android.content.ContentValues
import android.content.Context
import com.stepbystep.app.model.Project
import com.stepbystep.app.model.ProjectTask
import com.stepbystep.app.model.Task

class Repository(context: Context) {

    private val dbHelper = DbHelper.get(context)

    // ---------- Projects ----------

    fun getProjects(): List<Project> {
        val db = dbHelper.readableDatabase
        val result = mutableListOf<Project>()
        val sql = """
            SELECT p.id, p.name, p.description, p.target_count,
                   COALESCE(SUM(pt.effect), 0) AS progress
            FROM projects p
            LEFT JOIN project_tasks pt ON pt.project_id = p.id
            GROUP BY p.id
            ORDER BY p.id DESC
        """.trimIndent()
        db.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                result.add(
                    Project(
                        id = c.getLong(0),
                        name = c.getString(1) ?: "",
                        description = c.getString(2) ?: "",
                        targetCount = c.getInt(3),
                        progress = c.getInt(4)
                    )
                )
            }
        }
        return result
    }

    fun getProject(id: Long): Project? {
        val db = dbHelper.readableDatabase
        val sql = """
            SELECT p.id, p.name, p.description, p.target_count,
                   COALESCE(SUM(pt.effect), 0) AS progress
            FROM projects p
            LEFT JOIN project_tasks pt ON pt.project_id = p.id
            WHERE p.id = ?
            GROUP BY p.id
        """.trimIndent()
        db.rawQuery(sql, arrayOf(id.toString())).use { c ->
            if (c.moveToNext()) {
                return Project(
                    id = c.getLong(0),
                    name = c.getString(1) ?: "",
                    description = c.getString(2) ?: "",
                    targetCount = c.getInt(3),
                    progress = c.getInt(4)
                )
            }
        }
        return null
    }

    fun insertProject(name: String, description: String, targetCount: Int): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("name", name)
            put("description", description)
            put("target_count", targetCount)
        }
        return db.insert("projects", null, cv)
    }

    fun updateProject(id: Long, name: String, description: String, targetCount: Int) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("name", name)
            put("description", description)
            put("target_count", targetCount)
        }
        db.update("projects", cv, "id = ?", arrayOf(id.toString()))
    }

    fun deleteProject(id: Long) {
        val db = dbHelper.writableDatabase
        db.delete("projects", "id = ?", arrayOf(id.toString()))
    }

    // ---------- Tasks ----------

    fun getTasks(): List<Task> {
        val db = dbHelper.readableDatabase
        val result = mutableListOf<Task>()
        db.rawQuery("SELECT id, name, effect FROM tasks ORDER BY id DESC", null).use { c ->
            while (c.moveToNext()) {
                result.add(Task(c.getLong(0), c.getString(1) ?: "", c.getInt(2)))
            }
        }
        return result
    }

    fun getTask(id: Long): Task? {
        val db = dbHelper.readableDatabase
        db.rawQuery("SELECT id, name, effect FROM tasks WHERE id = ?", arrayOf(id.toString())).use { c ->
            if (c.moveToNext()) {
                return Task(c.getLong(0), c.getString(1) ?: "", c.getInt(2))
            }
        }
        return null
    }

    fun insertTask(name: String, effect: Int): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("name", name)
            put("effect", if (effect >= 0) 1 else -1)
        }
        return db.insert("tasks", null, cv)
    }

    fun updateTask(id: Long, name: String, effect: Int) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("name", name)
            put("effect", if (effect >= 0) 1 else -1)
        }
        db.update("tasks", cv, "id = ?", arrayOf(id.toString()))
    }

    fun deleteTask(id: Long) {
        val db = dbHelper.writableDatabase
        db.delete("tasks", "id = ?", arrayOf(id.toString()))
    }

    // ---------- Project Tasks (added tasks inside project) ----------

    fun getProjectTasks(projectId: Long): List<ProjectTask> {
        val db = dbHelper.readableDatabase
        val result = mutableListOf<ProjectTask>()
        db.rawQuery(
            "SELECT id, project_id, task_id, task_name, effect, added_at FROM project_tasks WHERE project_id = ? ORDER BY added_at DESC",
            arrayOf(projectId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    ProjectTask(
                        id = c.getLong(0),
                        projectId = c.getLong(1),
                        taskId = c.getLong(2),
                        taskName = c.getString(3) ?: "",
                        effect = c.getInt(4),
                        addedAt = c.getLong(5)
                    )
                )
            }
        }
        return result
    }

    fun addProjectTask(projectId: Long, taskId: Long): Long {
        val task = getTask(taskId) ?: return -1
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("project_id", projectId)
            put("task_id", taskId)
            put("task_name", task.name)
            put("effect", task.effect)
            put("added_at", System.currentTimeMillis())
        }
        return db.insert("project_tasks", null, cv)
    }

    fun deleteProjectTask(id: Long) {
        val db = dbHelper.writableDatabase
        db.delete("project_tasks", "id = ?", arrayOf(id.toString()))
    }
}
