package com.stepbystep.app

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.stepbystep.app.adapters.ProjectsAdapter
import com.stepbystep.app.databinding.ActivityMainBinding
import com.stepbystep.app.db.Repository

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ProjectsAdapter
    private lateinit var repo: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        repo = Repository(this)

        adapter = ProjectsAdapter(
            onClick = { project ->
                val i = Intent(this, ProjectEditActivity::class.java)
                i.putExtra(ProjectEditActivity.EXTRA_PROJECT_ID, project.id)
                startActivity(i)
            }
        )

        binding.recyclerProjects.layoutManager = LinearLayoutManager(this)
        binding.recyclerProjects.adapter = adapter

        attachSwipeToDelete()

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, ProjectEditActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        reload()
    }

    private fun reload() {
        val projects = repo.getProjects()
        adapter.submit(projects)
        binding.emptyView.visibility = if (projects.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_tasks) {
            startActivity(Intent(this, TasksListActivity::class.java))
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun attachSwipeToDelete() {
        val bg = ColorDrawable(Color.parseColor("#E53935"))
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            override fun onMove(
                rv: RecyclerView,
                vh: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val position = vh.bindingAdapterPosition
                val project = adapter.itemAt(position) ?: return
                repo.deleteProject(project.id)
                reload()
                Snackbar.make(binding.root, getString(R.string.project_deleted, project.name), Snackbar.LENGTH_SHORT).show()
            }

            override fun onChildDraw(
                c: Canvas,
                rv: RecyclerView,
                vh: RecyclerView.ViewHolder,
                dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean
            ) {
                val itemView = vh.itemView
                bg.setBounds(itemView.left, itemView.top, itemView.left + dX.toInt(), itemView.bottom)
                bg.draw(c)
                super.onChildDraw(c, rv, vh, dX, dY, actionState, isCurrentlyActive)
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.recyclerProjects)
    }
}
