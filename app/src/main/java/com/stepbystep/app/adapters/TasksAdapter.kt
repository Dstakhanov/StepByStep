package com.stepbystep.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.stepbystep.app.R
import com.stepbystep.app.databinding.ItemTaskBinding
import com.stepbystep.app.model.Task

class TasksAdapter(
    private val onClick: (Task) -> Unit
) : RecyclerView.Adapter<TasksAdapter.VH>() {

    private val items = mutableListOf<Task>()

    fun submit(newItems: List<Task>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun itemAt(position: Int): Task? = items.getOrNull(position)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount() = items.size

    inner class VH(private val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(t: Task) {
            b.txtName.text = t.name
            if (t.effect >= 0) {
                b.imgEffect.setImageResource(R.drawable.ic_plus)
            } else {
                b.imgEffect.setImageResource(R.drawable.ic_minus)
            }
            b.root.setOnClickListener { onClick(t) }
        }
    }
}
