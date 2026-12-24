package com.ziademad.in_time.ui.projects.project

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import com.ziademad.in_time.R
import com.ziademad.in_time.network.project.Project

class ProjectsAdapter(private val context: Context, private val projects: ArrayList<Project>) :
    RecyclerView.Adapter<ProjectsAdapter.ProjectsViewHolder>() {

    class ProjectsViewHolder(itemView: View) : ViewHolder(itemView) {
        val projectName: TextView = itemView.findViewById(R.id.projectName)
        val projectBanner: ImageView = itemView.findViewById(R.id.projectBanner)
        val deleteProjectButton: ImageView = itemView.findViewById(R.id.deleteProjectButton)
        val editProjectButton: ImageView = itemView.findViewById(R.id.editProjectButton)
        val addTaskButton: ImageView = itemView.findViewById(R.id.addTaskButton)
        val shareProjectButton: ImageView = itemView.findViewById(R.id.shareProjectButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectsViewHolder {
        return ProjectsViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.layout_linear_project_card, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return projects.size
    }

    override fun onBindViewHolder(holder: ProjectsViewHolder, position: Int) {
        val project = projects[position]

        holder.projectName.text = project.name

        Glide.with(context)
            .load("https://intime-9hga.onrender.com/api/v1/images/${project.photo}")
            .placeholder(R.drawable.ic_loading)
            .error(R.drawable.asset_project_cover)
            .into(holder.projectBanner)

        holder.projectBanner.setOnClickListener {
            val intent = Intent(context, ProjectPage::class.java)
            intent.putExtra("project", project)
            context.startActivity(intent)
        }
    }
}