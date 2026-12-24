package com.ziademad.in_time.ui.leaderboard

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityLeaderBoardBinding
import com.ziademad.in_time.databinding.LayoutWinnersRanksBinding
import com.ziademad.in_time.network.profile.rank.RankedUser
import com.ziademad.in_time.ui.bindAvatar
import com.ziademad.in_time.viewmodels.ProfileViewModel

class LeaderBoardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLeaderBoardBinding

    private val viewModel by lazy {
        ProfileViewModel(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeaderBoardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = getColor(R.color.color_primary)

        appToolbar()

        setUsers()

        setupSwipeRefreshLayout()
    }

    private fun appToolbar() {
        binding.toolbar.toolbarTitle.text = getString(R.string.leaderboard)
        binding.toolbar.toolbarTitle.setTextColor(getColor(R.color.color_container))
        binding.toolbar.back.setImageResource(R.drawable.ic_back)
        binding.toolbar.back.setOnClickListener {
            finish()
        }
    }

    private fun setUsers() {
        startLoading()
        viewModel.fetchProfileRank()
        viewModel.fetchProfileRankMessage.observe(this) { message ->
            if (message == "true") {
                viewModel.usersRanks.observe(this) { users ->

                    setRankDetails(binding.rankOne, users[0], R.drawable.ic_rank_1)

                    if (users.size > 1) {
                        setRankDetails(binding.rankTwo, users[1], R.drawable.ic_rank_2)
                        binding.rankTwo.root.setPadding(0, dpToPx(50, this), 0, 0)
                    } else {
                        binding.rankTwo.root.visibility = View.GONE
                    }

                    if (users.size > 2) {
                        setRankDetails(binding.rankThree, users[2], R.drawable.ic_rank_3)
                        binding.rankThree.root.setPadding(0, dpToPx(50, this), 0, 0)
                    } else {
                        binding.rankThree.root.visibility = View.GONE
                    }

                    if (users.size > 3) {
                        viewModel.profile.observe(this) { profile ->
                            binding.recyclerView.adapter =
                                LeaderboardAdapter(this, users as ArrayList, profile.id)
                            binding.recyclerView.setHasFixedSize(true)
                        }
                    } else {
                        binding.noUsersLayout.visibility = View.VISIBLE
                    }
                    stopLoading()
                }
            } else {
                connectError(message)
            }
        }
    }

    private fun dpToPx(dp: Int, context: Context): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }

    private fun setRankDetails(
        rankView: LayoutWinnersRanksBinding,
        user: RankedUser,
        medalResId: Int
    ) {
        rankView.medal.setImageResource(medalResId)
        bindAvatar(rankView.profileImage, user.avatar)
        rankView.profileName.text = user.name
        rankView.profileLevel.text =
            getString(R.string.level_k, ((user.points.totalPoints.div(100).inc()).toString()))
        rankView.profilePoints.text = user.points.totalPoints.toString()
    }

    private fun setupSwipeRefreshLayout() {
        binding.swipeRefreshLayout.setColorSchemeResources(R.color.color_primary)
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.fetchProfileRank()
        }
    }

    private fun startLoading() {
        binding.blockingView.root.visibility = View.VISIBLE
        binding.blockingView.noConnection.visibility = View.GONE
        binding.blockingView.progressCircular.visibility = View.VISIBLE
    }

    private fun stopLoading() {
        binding.blockingView.root.visibility = View.GONE
        binding.swipeRefreshLayout.isRefreshing = false
    }

    private fun connectError(message: String) {
        binding.blockingView.root.visibility = View.VISIBLE
        binding.blockingView.progressCircular.visibility = View.GONE
        binding.blockingView.noConnection.visibility = View.VISIBLE
        binding.swipeRefreshLayout.isRefreshing = false
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }
}