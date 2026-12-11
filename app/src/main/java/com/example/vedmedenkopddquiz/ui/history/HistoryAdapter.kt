package com.example.vedmedenkopddquiz.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.vedmedenkopddquiz.databinding.ItemHistoryBinding
import com.example.vedmedenkopddquiz.model.QuizAttempt
import com.example.vedmedenkopddquiz.model.QuizMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(
    private val dateFormat: SimpleDateFormat,
    private val onClick: (Long) -> Unit,
) : RecyclerView.Adapter<HistoryAdapter.Holder>() {

    private var items: List<QuizAttempt> = emptyList()

    fun submit(newItems: List<QuizAttempt>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    inner class Holder(private val binding: ItemHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(attempt: QuizAttempt) {
            val context = binding.root.context
            binding.tvMode.text = context.getString(
                if (attempt.mode == QuizMode.EXAM) {
                    com.example.vedmedenkopddquiz.R.string.history_mode_exam
                } else {
                    com.example.vedmedenkopddquiz.R.string.history_mode_training
                },
            )
            binding.tvDate.text = dateFormat.format(Date(attempt.createdAt))
            binding.tvScore.text = context.getString(
                com.example.vedmedenkopddquiz.R.string.history_score,
                attempt.score,
                attempt.total,
            )
            binding.tvPercent.text = context.getString(
                com.example.vedmedenkopddquiz.R.string.history_percent,
                attempt.percent,
            )
            binding.root.setOnClickListener { onClick(attempt.id) }
        }
    }
}
