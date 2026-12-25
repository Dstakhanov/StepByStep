package com.stepbystep.app

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.stepbystep.app.adapters.TasksAdapter
import com.stepbystep.app.databinding.ActivityTasksListBinding
import com.stepbystep.app.db.Repository

class TasksListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTasksListBinding
    private lateinit var adapter: TasksAdapter
    private lateinit var repo: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTasksListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.tasks_title)

        repo = Repository(this)

        adapter = TasksAdapter(onClick = { task ->
            val i = Intent(this, TaskEditActivity::class.java)
            i.putExtra(TaskEditActivity.EXTRA_TASK_ID, task.id)
            startActivity(i)
        })

        binding.recyclerTasks.layoutManager = LinearLayoutManager(this)
        binding.recyclerTasks.adapter = adapter

        attachSwipeToDelete()

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, TaskEditActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        reload()
    }

    private fun reload() {
        val tasks = repo.getTasks()
        adapter.submit(tasks)
        binding.emptyView.visibility = if (tasks.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun attachSwipeToDelete() {
        val bg = ColorDrawable(Color.parseColor("#E53935"))
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val pos = vh.bindingAdapterPosition
                val task = adapter.itemAt(pos) ?: return
                repo.deleteTask(task.id)
                reload()
                Snackbar.make(binding.root, getString(R.string.task_deleted, task.name), Snackbar.LENGTH_SHORT).show()
            }

            override fun onChildDraw(
                c: Canvas, rv: RecyclerView, vh: RecyclerView.ViewHolder,
                dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean
            ) {
                val itemView = vh.itemView
                bg.setBounds(itemView.left, itemView.top, itemView.left + dX.toInt(), itemView.bottom)
                bg.draw(c)
                super.onChildDraw(c, rv, vh, dX, dY, actionState, isCurrentlyActive)
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.recyclerTasks)
    }
}
