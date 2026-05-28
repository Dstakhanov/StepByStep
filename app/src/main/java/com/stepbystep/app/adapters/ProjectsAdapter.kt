package com.stepbystep.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.stepbystep.app.databinding.ItemProjectBinding
import com.stepbystep.app.model.Project

class ProjectsAdapter(
    private val onClick: (Project) -> Unit
) : RecyclerView.Adapter<ProjectsAdapter.VH>() {

    private val items = mutableListOf<Project>()

    fun submit(newItems: List<Project>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun itemAt(position: Int): Project? = items.getOrNull(position)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemProjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount() = items.size

    inner class VH(private val b: ItemProjectBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(p: Project) {
            b.txtName.text = p.name
            val target = if (p.targetCount <= 0) 0 else p.targetCount
            val current = p.progress.coerceAtLeast(0)
            b.txtProgress.text = "${current}/${target}"
            b.progressBar.max = if (target == 0) 1 else target
            b.progressBar.progress = current.coerceAtMost(b.progressBar.max)
            b.root.setOnClickListener { onClick(p) }
        }
    }
}
