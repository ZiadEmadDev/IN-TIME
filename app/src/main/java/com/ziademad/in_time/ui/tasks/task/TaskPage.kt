package com.ziademad.in_time.ui.tasks.task

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListPopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityTaskPageBinding
import com.ziademad.in_time.network.tasks.Step
import com.ziademad.in_time.network.tasks.Task
import com.ziademad.in_time.ui.creating_and_updating.CreatingOrUpdatingTaskPage
import com.ziademad.in_time.ui.tasks.task.step.StepsAdapter
import com.ziademad.in_time.ui.utils.UiState
import com.ziademad.in_time.ui.utils.priority.PriorityColors
import com.ziademad.in_time.viewmodels.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class TaskPage : AppCompatActivity() {

    companion object {
        private const val EXTRA_TASK = "task"
        private const val IMAGE_BASE_URL = "https://intime-9hga.onrender.com/api/v1/images/"
    }

    private lateinit var binding: ActivityTaskPageBinding
    private val viewModel by lazy { TaskViewModel(this) }

    private lateinit var stepsAdapter: StepsAdapter

    private val stepsList = mutableListOf<Step>()

    private var currentTask: Task? = null
    private var taskId: String = ""

    // Prevent handling old LiveData values after an action.
    private var isDeletingTask = false
    private var isCompletingTask = false
    private var isUpdatingSteps = false

    // Refresh only when returning from UpdateTask.
    private var shouldRefreshOnResume = false

    private var deleteDialog: AlertDialog? = null
    private var deleteButton: android.widget.Button? = null
    private var deleteProgressBar: android.widget.ProgressBar? = null

    private var savedStepStates = emptyList<Boolean>()

    // --------------------------------------------------
    // Lifecycle
    // --------------------------------------------------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTaskPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val task = IntentCompat.getParcelableExtra(intent, EXTRA_TASK, Task::class.java)

        if (task == null) {
            showMessage("Unable to load The Task")
            finish()
            return
        }

        currentTask = task
        taskId = task.id

        initializeScreen()
        setupObservers()
        setupStepsRecyclerView()
        setupClickListeners()

        loadTask()
    }

    override fun onResume() {
        super.onResume()

        if (shouldRefreshOnResume) {
            shouldRefreshOnResume = false
            loadTask()
        }
    }

    // --------------------------------------------------
    // Initialization
    // --------------------------------------------------

    private fun initializeScreen() {
        setupStatusBar()
        setupToolbar()
        setupMainUiState(UiState.LOADING)
    }

    @Suppress("DEPRECATION")
    private fun setupStatusBar() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.color_create_background)
    }

    private fun setupToolbar() = binding.toolbar.apply {
        root.setBackgroundColor(
            ContextCompat.getColor(
                this@TaskPage,
                R.color.color_create_background
            )
        )

        back.setOnClickListener {
            finish()
        }

        toolbarTitle.text = currentTask?.name

        menu.apply {
            isVisible = true

            setOnClickListener { view ->
                currentTask?.let { showPopupMenu(view, it) }
            }
        }
    }

    private fun setupClickListeners() {
        binding.completeTaskButton.setOnClickListener { completeTask() }
        binding.updateStepsButton.setOnClickListener { updateSteps() }
    }

    // --------------------------------------------------
    // Observers
    // --------------------------------------------------

    private fun setupObservers() {

        // Task loading result
        viewModel.getTaskMessage.observe(this) { message ->
            if (message != "true" && message.isNotBlank()) {
                setupMainUiState(UiState.ERROR)
            }
        }

        // Task data
        viewModel.getTask.observe(this) { task ->
            currentTask = task
            showTask(task)
        }

        // Delete result
        viewModel.deleteTaskMessage.observe(this) { message ->
            if (!isDeletingTask) return@observe

            isDeletingTask = false
            setDeleteLoading(false)

            if (message == "true") {
                showMessage("Task Deleted Successfully")
                finish()
            } else {
                showMessage(message)
            }
        }

        // Complete task result
        viewModel.completeTaskMessage.observe(this) { message ->
            if (!isCompletingTask) return@observe

            isCompletingTask = false
            setCompleteLoading(false)

            if (message == "true") {
                showMessage("Task Completed Successfully")
                finish()
            } else {
                showMessage(message)
            }
        }

        // Update steps result
        viewModel.completeStepsMessage.observe(this) { message ->

            if (!isUpdatingSteps) return@observe

            isUpdatingSteps = false
            setUpdateStepsLoading(false)

            if (message == "true") {

                // Update the saved state after server success
                savedStepStates = stepsList.map {
                    it.completed
                }
                updateStepsButtonState()
                showMessage("Steps Completed Successfully")
            } else {
                showMessage(message)
            }
        }
    }

    // --------------------------------------------------
    // Task
    // --------------------------------------------------

    private fun loadTask() {
        setupMainUiState(UiState.LOADING)
        viewModel.getTask(taskId)
    }

    private fun showTask(task: Task) {

        setupToolbar()

        // Cover image
        Glide.with(this)
            .load("$IMAGE_BASE_URL${task.image}")
            .placeholder(R.drawable.ic_loading)
            .error(R.drawable.asset_task_cover)
            .into(binding.coverContainer.cover)

        // Description
        binding.taskDescription.text = task.disc

        // Duration
        binding.taskDuration.text = buildString {
            append(getString(R.string.from_date, formatDate(task.startAt)))
            append("\n")
            append(getString(R.string.to_date, formatDate(task.endAt)))
        }

        // Priority
        val priorityColor = PriorityColors(this).colors.getOrNull(task.priority)
            ?: ContextCompat.getColor(this, R.color.color_primary)

        binding.prioritySelector.priority.backgroundTintList = ColorStateList.valueOf(priorityColor)

        // Steps
        showSteps(task.steps)

        // Buttons
        setupTaskButtons(task)

        setupMainUiState(UiState.SUCCESS)
    }

    private fun formatDate(date: String): String {
        return runCatching {
            val inputFormat =
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }

            val outputFormat = SimpleDateFormat("HH:mm dd MMM yyyy", Locale.getDefault())

            val parsedDate = inputFormat.parse(date) ?: return@runCatching date

            outputFormat.format(parsedDate)
        }.getOrDefault(date)
    }

    private fun setupTaskButtons(task: Task) {
        val hasIncompleteSteps = task.steps.any { !it.completed }
        binding.completeTaskButton.isVisible = !task.completed
        binding.updateStepsButton.isVisible = !task.completed && hasIncompleteSteps
    }

    // --------------------------------------------------
    // Popup Menu
    // --------------------------------------------------

    private enum class TaskMenuAction { UPDATE, DELETE }

    private data class CustomMenuItem(
        val text: String,
        val iconRes: Int,
        val action: TaskMenuAction
    )

    private fun showPopupMenu(anchor: View, task: Task) {

        val menuItems = buildList {
            if (!task.completed) {
                add(
                    CustomMenuItem(
                        getString(R.string.update),
                        R.drawable.ic_update,
                        TaskMenuAction.UPDATE
                    )
                )
            }

            add(
                CustomMenuItem(
                    getString(R.string.delete),
                    R.drawable.ic_delete,
                    TaskMenuAction.DELETE
                )
            )
        }

        val popup = ListPopupWindow(this).apply {
            anchorView = anchor
            width = (200 * resources.displayMetrics.density).toInt()

            setBackgroundDrawable(
                ContextCompat.getDrawable(
                    this@TaskPage,
                    R.drawable.background_modern_popup
                )
            )

            setAdapter(createMenuAdapter(menuItems))

            setOnItemClickListener { _, _, position, _ ->
                dismiss()

                when (menuItems[position].action) {
                    TaskMenuAction.UPDATE -> editTask()
                    TaskMenuAction.DELETE -> showDeleteTaskDialog()
                }
            }
        }

        popup.show()
    }

    private fun createMenuAdapter(items: List<CustomMenuItem>): ArrayAdapter<CustomMenuItem> {

        return object : ArrayAdapter<CustomMenuItem>(this, R.layout.item_modern_menu, items) {

            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {

                val itemView =
                    convertView ?: layoutInflater.inflate(R.layout.item_modern_menu, parent, false)

                val item = getItem(position) ?: return itemView

                itemView.findViewById<ImageView>(R.id.menuIcon).setImageResource(item.iconRes)

                itemView.findViewById<TextView>(R.id.menuText).text = item.text

                return itemView
            }
        }
    }

    // --------------------------------------------------
    // Steps
    // --------------------------------------------------

    private fun setupStepsRecyclerView() {

        stepsAdapter = StepsAdapter(stepsList) { position, step ->
            step.completed = !step.completed
            stepsAdapter.notifyItemChanged(position)
            binding.updateStepsButton.isVisible = true
            updateStepsButtonState()
        }

        binding.stepsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@TaskPage)
            adapter = stepsAdapter
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun showSteps(steps: List<Step>) {

        val newSteps = steps.map {
            Step(it.stepDisc, it.completed, it.id)
        }

        stepsList.clear()
        stepsList.addAll(newSteps)

        // Save the original server state
        savedStepStates = stepsList.map { it.completed }

        stepsAdapter.notifyDataSetChanged()

        setupStepsUiState(
            if (stepsList.isEmpty()) UiState.EMPTY
            else UiState.SUCCESS
        )

        updateStepsButtonState()
    }

    // --------------------------------------------------
    // Delete Task
    // --------------------------------------------------

    private fun showDeleteTaskDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_delete_task_or_project, null)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        deleteDialog = dialog

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(R.color.transparent)

        deleteButton = dialog.findViewById(R.id.deleteButton)
        deleteProgressBar = dialog.findViewById(R.id.progressBar)

        dialog.findViewById<android.widget.Button>(R.id.cancelButton)?.setOnClickListener {
            if (!isDeletingTask) {
                dialog.dismiss()
            }
        }

        deleteButton?.setOnClickListener {
            if (isDeletingTask) return@setOnClickListener

            isDeletingTask = true
            setDeleteLoading(true)

            viewModel.deleteTask(taskId)
        }
    }

    private fun setDeleteLoading(isLoading: Boolean) {
        deleteButton?.apply {
            isEnabled = !isLoading
            text = if (isLoading) "" else getString(R.string.delete)
        }

        deleteProgressBar?.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
    }

    // --------------------------------------------------
    // Complete Task
    // --------------------------------------------------

    private fun completeTask() {
        if (isCompletingTask) return

        isCompletingTask = true
        setCompleteLoading(true)

        viewModel.completeTask(taskId)
    }

    private fun setCompleteLoading(isLoading: Boolean) {

        binding.completeTaskButton.apply {
            isEnabled = !isLoading
            text = if (isLoading) {
                ""
            } else {
                getString(R.string.complete)
            }
        }

        binding.completeProgressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
    }

    // --------------------------------------------------
    // Update Steps
    // --------------------------------------------------

    private fun updateSteps() {
        if (isUpdatingSteps) return

        val stepsName = stepsList.map { it.stepDisc }

        val stepsCompleted = stepsList.map { it.completed }

        isUpdatingSteps = true
        setUpdateStepsLoading(true)

        viewModel.completeStep(taskId, stepsName, stepsCompleted)
    }

    private fun setUpdateStepsLoading(isLoading: Boolean) {

        binding.updateStepsButton.apply {
            isEnabled = !isLoading
            text = if (isLoading) {
                ""
            } else {
                getString(R.string.update_steps)
            }
        }

        binding.updateStepsProgressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
    }

    // --------------------------------------------------
    // Navigation
    // --------------------------------------------------

    private fun editTask() {
        val task = currentTask ?: return
        shouldRefreshOnResume = true

        startActivity(
            Intent(this, CreatingOrUpdatingTaskPage::class.java).apply {
                putExtra("Status", "Update")
                putExtra(EXTRA_TASK, task)
            }
        )
    }

    // --------------------------------------------------
    // UI States
    // --------------------------------------------------

    private fun setupMainUiState(state: UiState) {
        binding.taskLoadingLayout.root.isVisible = state == UiState.LOADING
        binding.error404Layout.root.isVisible = state == UiState.ERROR
        binding.taskPageLayout.isVisible = state == UiState.SUCCESS
        if (state != UiState.LOADING) {
            stopShimmer()
        }
    }

    private fun setupStepsUiState(state: UiState) {
        binding.emptyStepsLayout.root.isVisible = state == UiState.EMPTY
        binding.stepsRecyclerView.isVisible = state == UiState.SUCCESS
    }

    private fun stopShimmer() {
        binding.taskLoadingLayout.pageShimmer.stopShimmer()
    }

    // --------------------------------------------------
    // Helpers
    // --------------------------------------------------

    private fun updateStepsButtonState() {

        val task = currentTask ?: return

        val hasIncompleteSteps = stepsList.any { !it.completed }

        val hasUnsavedChanges = stepsList.map { it.completed } != savedStepStates

        binding.updateTaskButtonContainer.isVisible =
            !task.completed && (hasIncompleteSteps || hasUnsavedChanges)

        binding.completeTaskButton.isVisible = !task.completed
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}