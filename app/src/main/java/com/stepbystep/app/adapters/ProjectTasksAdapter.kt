package com.stepbystep.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.stepbystep.app.R
import com.stepbystep.app.databinding.ItemProjectTaskBinding
import com.stepbystep.app.model.ProjectTask
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProjectTasksAdapter(
    private val onDelete: (ProjectTask) -> Unit
) : RecyclerView.Adapter<ProjectTasksAdapter.VH>() {

    private val items = mutableListOf<ProjectTask>()
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    fun submit(newItems: List<ProjectTask>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemProjectTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount() = items.size

    inner class VH(private val b: ItemProjectTaskBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(pt: ProjectTask) {
            if (pt.effect >= 0) {
                b.imgEffect.setImageResource(R.drawable.ic_plus)
                b.imgEffect.contentDescription = "+"
            } else {
                b.imgEffect.setImageResource(R.drawable.ic_minus)
                b.imgEffect.contentDescription = "-"
            }
            b.txtName.text = pt.taskName
            b.txtDate.text = dateFormat.format(Date(pt.addedAt))
            b.btnDelete.setOnClickListener { onDelete(pt) }
        }
    }
}
