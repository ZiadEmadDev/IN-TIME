package com.ziademad.in_time.ui.leaderboard

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.ziademad.in_time.R
import com.ziademad.in_time.network.profile.rank.RankedUser
import com.ziademad.in_time.ui.bindAvatar
import de.hdodenhof.circleimageview.CircleImageView

class LeaderboardAdapter(
    private val context: Context,
    users: ArrayList<RankedUser>,
    private val profileId: String
) :
    RecyclerView.Adapter<LeaderboardAdapter.LeaderboardViewHolder>() {

    private val users = users.subList(3, users.size)

    class LeaderboardViewHolder(itemView: View) : ViewHolder(itemView) {
        val rankCard = itemView.findViewById<LinearLayout>(R.id.rankCard)!!
        val profileRank = itemView.findViewById<TextView>(R.id.profileRank)!!
        val profileImage = itemView.findViewById<CircleImageView>(R.id.profileImage)!!
        val profileName = itemView.findViewById<TextView>(R.id.profileName)!!
        val profileLevel = itemView.findViewById<TextView>(R.id.profileLevel)!!
        val profilePoints = itemView.findViewById<TextView>(R.id.profilePoints)!!
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeaderboardViewHolder {
        return LeaderboardViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.layout_user_ranks, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return users.size
    }

    override fun onBindViewHolder(holder: LeaderboardViewHolder, position: Int) {
        val user = users[position]
        if (user.id == profileId) {
            holder.rankCard.setBackgroundColor(context.getColor(R.color.color_card_outline))
        }
        holder.profileRank.text = context.getString(R.string.rank_k, (position + 4).toString())
        bindAvatar(holder.profileImage, user.avatar)
        holder.profileName.text = user.name
        holder.profileLevel.text = context.getString(
            R.string.level_k,
            ((user.points.totalPoints.div(100)?.inc()).toString())
        )
        holder.profilePoints.text = user.points.totalPoints.toString()
    }
}