package com.example.gandhasiri

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TreeAdapter(private var treeList: List<TreeEntity>) :
    RecyclerView.Adapter<TreeAdapter.TreeViewHolder>() {

    class TreeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvTreeIdDisplay)
        val tvGirth: TextView = view.findViewById(R.id.tvGirthDisplay)
        val tvLoc: TextView = view.findViewById(R.id.tvLocationDisplay)
        // Added for Maturity Calculator requirement
        val tvMaturity: TextView = view.findViewById(R.id.tvMaturityDisplay)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TreeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tree, parent, false)
        return TreeViewHolder(view)
    }

    override fun onBindViewHolder(holder: TreeViewHolder, position: Int) {
        val tree = treeList[position]

        // Displaying core tree details
        holder.tvId.text = "ID: ${tree.treeId}"
        holder.tvGirth.text = "Girth: ${tree.girth} cm | Age: ${tree.age} yrs"
        holder.tvLoc.text = "GPS: ${tree.latitude}, ${tree.longitude}"

        // Maturity Calculator Logic (Goal: Estimate readiness based on 20-year maturity)
        val maturityAge = 20.0
        val progress = (tree.age / maturityAge) * 100

        // Ensuring we don't show more than 100% maturity
        val finalProgress = if (progress > 100) 100 else progress.toInt()
        holder.tvMaturity.text = "Maturity: $finalProgress%"
    }

    override fun getItemCount() = treeList.size

    fun updateList(newList: List<TreeEntity>) {
        this.treeList = newList
        notifyDataSetChanged()
    }
}