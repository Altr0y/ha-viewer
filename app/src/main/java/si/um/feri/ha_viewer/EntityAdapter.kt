package si.um.feri.ha_viewer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import si.um.feri.ha_viewer.databinding.RowEntityBinding

class EntityAdapter : RecyclerView.Adapter<EntityAdapter.ViewHolder>() {

    private var items: List<HaEntity> = emptyList()

    class ViewHolder(val binding: RowEntityBinding) : RecyclerView.ViewHolder(binding.root)

    fun submit(newItems: List<HaEntity>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowEntityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val e = items[position]
        with(holder.binding) {
            tvName.text = e.name
            tvValue.text = if (e.unit.isEmpty()) e.state else "${e.state} ${e.unit}"
            val time = e.lastChanged.replace("T", " ").take(16)
            tvInfo.text = "${e.deviceClass} · $time"
        }
    }
}