package com.ziademad.in_time.ui.home

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.FragmentHomeBinding
import com.ziademad.in_time.network.profile.ProfileManager
import com.ziademad.in_time.network.tasks.Task
import com.ziademad.in_time.ui.leaderboard.LeaderBoardActivity
import com.ziademad.in_time.ui.tasks.task.TaskPage
import com.ziademad.in_time.ui.utils.UiState
import com.ziademad.in_time.viewmodels.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Locale

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel by lazy { HomeViewModel(requireContext()) }
    private val profileManager by lazy { ProfileManager(requireContext()) }

    //  Search
    private lateinit var adapter: SearchAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        runSearch()

        setupHomePage()
        goToRanks()
        getTasks()
        setupTaskObservers()
    }

    private fun setupHomePage() {
        viewModel.fetchProfile()
        viewModel.fetchProfileMessage.observe(viewLifecycleOwner) { message ->
            if (message == "true") {
                setupProfileCards()
                setupUiState(UiState.SUCCESS)
            } else {
                setupUiState(UiState.ERROR)
            }
        }
        stopShimmer()
    }

    private fun runSearch() {

        viewModel.getSearchTask.observe(viewLifecycleOwner) { results ->
            adapter.updateData(results)
        }

        binding.searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                viewModel.searchTask(query)
                if (query.isNotEmpty()) {
                    binding.searchRecyclerView.visibility = View.VISIBLE
                    binding.homePageLayout.visibility = View.GONE
                    binding.searchRecyclerView.adapter =
                        SearchAdapter(requireContext(), ArrayList())
                } else {
                    binding.searchRecyclerView.visibility = View.GONE
                    binding.homePageLayout.visibility = View.VISIBLE
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupProfileCards() {
        setupHomeCards()
        observeProfileData()
    }

    private fun setupHomeCards() {
        with(binding) {
            inProgressTasks.apply {
                cardImage.setImageResource(R.drawable.ic_in_progress)
                cardInfo.text = getString(R.string.in_progress)
                cardDetails.text = getString(R.string.task)
            }

            completedTasks.apply {
                cardImage.setImageResource(R.drawable.ic_completed)
                cardInfo.text = getString(R.string.completed)
                cardDetails.text = getString(R.string.task)
            }

            totalPoints.apply {
                cardImage.setImageResource(R.drawable.ic_points)
                cardInfo.text = getString(R.string.total_points)
                cardDetails.text = getString(R.string.points)
            }
        }
    }

    private fun observeProfileData() {
        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            profile?.let {
                binding.inProgressTasks.cardData.text = it.onGoingTasks
                binding.completedTasks.cardData.text = it.completedTasks
                binding.totalPoints.cardData.text = it.totalPoints
            }
        }
    }

    private fun goToRanks() {
        binding.rankCard.setOnClickListener {
            val intent = Intent(requireContext(), LeaderBoardActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupTaskObservers() {
        viewModel.getTasksMessage.observe(viewLifecycleOwner) { message ->
            if (message != "true") {
                setupHomeTasksUiState(UiState.ERROR)
            }
        }

        viewModel.getTasks.observe(viewLifecycleOwner) { tasks ->
            val myTasks = tasks.filter { !it.completed }
            handleTasksDisplay(myTasks)
        }
    }

    private fun getTasks() {
        viewModel.getTasks()
    }

    private fun handleTasksDisplay(myTasks: List<Task>) {

        if (myTasks.isNotEmpty()) {
            setupHomeTasksUiState(UiState.SUCCESS)

            binding.firstTask.root.visibility = View.VISIBLE
            bindTaskData(
                myTasks[0],
                binding.firstTask.root,
                binding.firstTask.taskName,
                binding.firstTask.taskDate,
                binding.firstTask.progressText,
                binding.firstTask.progressBar,
                binding.firstTask.priority,
                binding.firstTask.points
            )

            if (myTasks.size > 1) {
                binding.secondTask.root.visibility = View.VISIBLE
                bindTaskData(
                    myTasks[0],
                    binding.secondTask.root,
                    binding.secondTask.taskName,
                    binding.secondTask.taskDate,
                    binding.secondTask.progressText,
                    binding.secondTask.progressBar,
                    binding.secondTask.priority,
                    binding.secondTask.points
                )
            }
        } else {
            setupHomeTasksUiState(UiState.EMPTY)
        }
        stopHomeTasksShimmer()
    }

    private fun bindTaskData(
        task: Task,
        taskLayout: View,
        titleTv: TextView,
        dateTv: TextView,
        progressTv: TextView,
        progressBar: ProgressBar,
        priorityIv: ImageView,
        pointsTv: TextView
    ) {

        taskLayout.setOnClickListener {
            val intent = Intent(context, TaskPage::class.java).apply { putExtra("task", task) }
            startActivity(intent)
        }

        titleTv.text = task.name

        try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            val outputFormat = SimpleDateFormat("HH:mm dd /MM/ yy", Locale.getDefault())
            val endDate = inputFormat.parse(task.endAt)
            dateTv.text = endDate?.let { outputFormat.format(it) } ?: task.endAt
        } catch (e: Exception) {
            dateTv.text = task.endAt
        }

        val completedSteps = task.steps.count { it.completed }

        progressTv.text = getString(R.string.task_progress, completedSteps.toString())
        progressBar.progress = completedSteps

        val priorityResource = when (task.priority) {
            0 -> R.drawable.ic_flag_red
            1 -> R.drawable.ic_flag_orange
            2 -> R.drawable.ic_flag_yellow
            else -> R.drawable.ic_flag_grey
        }
        priorityIv.setImageResource(priorityResource)

        if (task.steps.isEmpty()) {
            pointsTv.visibility = View.GONE
        } else {
            pointsTv.visibility = View.VISIBLE
            pointsTv.text = getString(
                R.string.task_points,
                completedSteps.toString(),
                task.steps.size.toString()
            )
        }
    }

    private fun setupUiState(state: UiState) {
        binding.homeLoadingLayout.root.isVisible = (state == UiState.LOADING)
        binding.error404Layout.root.isVisible = (state == UiState.ERROR)
        binding.homePageLayout.isVisible = (state == UiState.SUCCESS)
    }

    private fun stopShimmer() {
        binding.homeLoadingLayout.tasksShimmer.stopShimmer()
    }

    private fun setupHomeTasksUiState(state: UiState) {
        binding.homeTasksLoadingLayout.root.isVisible = (state == UiState.LOADING)
        binding.error404Layout.root.isVisible = (state == UiState.ERROR)
        binding.emptyTasksLayout.root.isVisible = (state == UiState.EMPTY)
        binding.homeTasksLayout.isVisible = (state == UiState.SUCCESS)
    }

    private fun stopHomeTasksShimmer() {
        binding.homeTasksLoadingLayout.tasksShimmer.stopShimmer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}