package com.stepbystep.app

import android.app.AlertDialog
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.stepbystep.app.adapters.ProjectTasksAdapter
import com.stepbystep.app.databinding.ActivityProjectEditBinding
import com.stepbystep.app.db.Repository

class ProjectEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProjectEditBinding
    private lateinit var repo: Repository
    private var projectId: Long = -1L
    private lateinit var adapter: ProjectTasksAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProjectEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        repo = Repository(this)
        projectId = intent.getLongExtra(EXTRA_PROJECT_ID, -1L)

        adapter = ProjectTasksAdapter(
            onDelete = { pt ->
                repo.deleteProjectTask(pt.id)
                reloadTasks()
            }
        )
        binding.recyclerProjectTasks.layoutManager = LinearLayoutManager(this)
        binding.recyclerProjectTasks.adapter = adapter

        if (projectId > 0) {
            val p = repo.getProject(projectId)
            if (p == null) {
                finish()
                return
            }
            binding.editName.setText(p.name)
            binding.editDescription.setText(p.description)
            binding.editTarget.setText(p.targetCount.toString())
            binding.cardAddedTasks.visibility = android.view.View.VISIBLE
            reloadTasks()
        } else {
            binding.cardAddedTasks.visibility = android.view.View.GONE
        }

        binding.btnAddTask.setOnClickListener { showPickTaskDialog() }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_project_edit, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            R.id.action_save -> { save(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun save() {
        val name = binding.editName.text.toString().trim()
        if (name.isEmpty()) {
            binding.editName.error = getString(R.string.error_name_required)
            return
        }
        val description = binding.editDescription.text.toString().trim()
        val target = binding.editTarget.text.toString().toIntOrNull() ?: 0

        if (projectId > 0) {
            repo.updateProject(projectId, name, description, target)
        } else {
            projectId = repo.insertProject(name, description, target)
            binding.cardAddedTasks.visibility = android.view.View.VISIBLE
            reloadTasks()
        }
        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun reloadTasks() {
        if (projectId <= 0) return
        adapter.submit(repo.getProjectTasks(projectId))
    }

    private fun showPickTaskDialog() {
        if (projectId <= 0) {
            Toast.makeText(this, R.string.save_project_first, Toast.LENGTH_SHORT).show()
            return
        }
        val tasks = repo.getTasks()
        if (tasks.isEmpty()) {
            Toast.makeText(this, R.string.no_tasks_available, Toast.LENGTH_SHORT).show()
            return
        }
        val labels = tasks.map { t ->
            val sign = if (t.effect >= 0) "+" else "−"
            "$sign  ${t.name}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(R.string.pick_task)
            .setItems(labels) { _, which ->
                repo.addProjectTask(projectId, tasks[which].id)
                reloadTasks()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    companion object {
        const val EXTRA_PROJECT_ID = "project_id"
    }
}
