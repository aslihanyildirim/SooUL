
package com.example.sooul.ui

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.recyclerview.widget.RecyclerView
import com.example.sooul.data.model.StoryModel
import com.example.sooul.databinding.DialogStoryViewBinding
import com.example.sooul.databinding.ItemStoryCircleBinding

class StoryAdapter(private var storyList: List<StoryModel>) :
    RecyclerView.Adapter<StoryAdapter.StoryViewHolder>() {

    inner class StoryViewHolder(val binding: ItemStoryCircleBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoryViewHolder {
        val binding = ItemStoryCircleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StoryViewHolder(binding)
    }

    override fun getItemCount(): Int = storyList.size
    fun updateData(newList: List<com.example.sooul.data.model.StoryModel>) {
        this.storyList = newList
        notifyDataSetChanged()
    }
    override fun onBindViewHolder(holder: StoryViewHolder, position: Int) {
        val story = storyList[position]
        holder.binding.txtStoryTitle.text = story.title

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context

            val dialog = Dialog(context)

            val dialogBinding = DialogStoryViewBinding.inflate(LayoutInflater.from(context))
            dialog.setContentView(dialogBinding.root)

            dialogBinding.root.setCardBackgroundColor(Color.parseColor(story.backgroundColor))
            dialogBinding.txtStoryMessage.text = story.message

            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

            dialogBinding.btnCloseStory.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }
    }
}