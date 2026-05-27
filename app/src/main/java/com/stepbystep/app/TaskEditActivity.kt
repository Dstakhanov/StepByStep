package com.stepbystep.app

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.stepbystep.app.databinding.ActivityTaskEditBinding
import com.stepbystep.app.db.Repository

class TaskEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskEditBinding
    private lateinit var repo: Repository
    private var taskId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        repo = Repository(this)
        taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)

        if (taskId > 0) {
            val t = repo.getTask(taskId)
            if (t == null) {
                finish()
                return
            }
            binding.editName.setText(t.name)
            if (t.effect >= 0) {
                binding.radioPlus.isChecked = true
            } else {
                binding.radioMinus.isChecked = true
            }
        } else {
            binding.radioPlus.isChecked = true
        }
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
        val effect = if (binding.radioMinus.isChecked) -1 else 1
        if (taskId > 0) {
            repo.updateTask(taskId, name, effect)
        } else {
            repo.insertTask(name, effect)
        }
        Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        const val EXTRA_TASK_ID = "task_id"
    }
}
