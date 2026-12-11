package com.example.vedmedenkopddquiz.ui.catalog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.vedmedenkopddquiz.R
import com.example.vedmedenkopddquiz.databinding.ItemSignBinding
import com.example.vedmedenkopddquiz.model.Sign
import com.example.vedmedenkopddquiz.util.Drawables

class SignAdapter(private val onClick: (String) -> Unit) :
    RecyclerView.Adapter<SignAdapter.Holder>() {

    private var items: List<Sign> = emptyList()

    fun submit(newItems: List<Sign>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemSignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    inner class Holder(private val binding: ItemSignBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(sign: Sign) {
            val context = binding.root.context
            binding.tvName.text = sign.name
            binding.tvMeta.text = context.getString(
                R.string.catalog_meta,
                sign.number,
                sign.category.label,
            )
            binding.tvDescription.text = sign.description
            binding.ivSign.setImageResource(Drawables.byName(context, sign.drawableName))
            binding.root.setOnClickListener { onClick(sign.code) }
        }
    }
}
