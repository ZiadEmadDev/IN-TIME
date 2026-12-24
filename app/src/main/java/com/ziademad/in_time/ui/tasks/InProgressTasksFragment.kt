package com.ziademad.in_time.ui.tasks

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.ziademad.in_time.databinding.FragmentTaskInProgressBinding
import com.ziademad.in_time.network.tasks.Task
import com.ziademad.in_time.ui.creating_and_updating.CreatingOrUpdatingTaskPage
import com.ziademad.in_time.ui.tasks.task.TasksAdapter
import com.ziademad.in_time.ui.utils.UiState
import com.ziademad.in_time.ui.utils.recycler_view_controller.RecyclerViewLayout
import com.ziademad.in_time.ui.utils.recycler_view_controller.RecyclerViewLayoutController
import com.ziademad.in_time.ui.utils.recycler_view_controller.TasksSpacingDecoration
import com.ziademad.in_time.viewmodels.TaskViewModel

class InProgressTasksFragment : Fragment() {
    private var _binding: FragmentTaskInProgressBinding? = null
    private val binding get() = _binding!!
    private val viewModel by lazy { TaskViewModel(requireContext()) }

    //    RecyclerView Controller
    private lateinit var layoutController: RecyclerViewLayoutController

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskInProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupNewTask()

        setupTasks()
    }

    private fun setupNewTask() {
        binding.manageTasksListLayout.newTaskButton.setOnClickListener {
            val intent = Intent(requireContext(), CreatingOrUpdatingTaskPage::class.java)
            startActivity(intent)
        }
    }

    private fun setupTasks() {
        viewModel.getTasks()
        viewModel.getTasksMessage.observe(viewLifecycleOwner) { message ->
            if (message == "true") {
                viewModel.getTasks.observe(viewLifecycleOwner) { tasks ->

                    val inProgressTasks = tasks.filter { !it.completed }
                    stopShimmer()
                    if (inProgressTasks.isEmpty()) {
                        setupUiState(UiState.EMPTY)
                    } else {
                        setupTasksRecyclerView(inProgressTasks as ArrayList)
                        setupUiState(UiState.SUCCESS)
                    }
                }
            } else {
                setupUiState(UiState.ERROR)
            }
        }
    }

    private fun setupTasksRecyclerView(tasks: ArrayList<Task>) {

        val tasksAdapter = TasksAdapter(requireContext(), "In Progress", tasks)

        layoutController = RecyclerViewLayoutController(
            recyclerView = binding.recyclerView,
            toggleButton = binding.manageTasksListLayout.linearGridLayoutButton,
            adapter = tasksAdapter,
            gridSpanCount = 2,
            initialLayout = RecyclerViewLayout.LINEAR
        )

        val spacing = (16 * resources.displayMetrics.density).toInt()
        binding.recyclerView.addItemDecoration(TasksSpacingDecoration(spacing))
    }

    private fun setupUiState(state: UiState) {
        binding.tasksLoadingLayout.root.isVisible = (state == UiState.LOADING)
        binding.error404Layout.root.isVisible = (state == UiState.ERROR)
        binding.emptyTasksLayout.root.isVisible = (state == UiState.EMPTY)
        binding.recyclerViewLayout.isVisible = (state == UiState.SUCCESS)
    }

    private fun stopShimmer() {
        binding.tasksLoadingLayout.tasksShimmer.stopShimmer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}