package com.ziademad.in_time.ui.creating_and_updating

import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityCreatingOrUpdatingTaskBinding
import com.ziademad.in_time.network.tasks.Tag
import com.ziademad.in_time.network.tasks.Task
import com.ziademad.in_time.ui.utils.date_time_picker.InTimeDatePickerDialog
import com.ziademad.in_time.ui.utils.image_picker.ImagePicker
import com.ziademad.in_time.ui.utils.priority.PriorityColors
import com.ziademad.in_time.ui.utils.priority.PrioritySpinner
import com.ziademad.in_time.ui.utils.tag_manager.TagColorManager
import com.ziademad.in_time.ui.utils.task_step.StepsManager
import com.ziademad.in_time.viewmodels.TaskViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class CreatingOrUpdatingTaskPage : AppCompatActivity() {
    private lateinit var binding: ActivityCreatingOrUpdatingTaskBinding
    private val viewModel by lazy { TaskViewModel(applicationContext) }

    // Screen Mode
    private enum class ScreenMode { CREATE, UPDATE }

    private var screenMode = ScreenMode.CREATE
    private var currentTask: Task? = null

    // Image
    private lateinit var imagePicker: ImagePicker
    private var taskCoverFile: File? = null

    // Date
    private val datePicker by lazy { InTimeDatePickerDialog(this) }
    private val displayFormat by lazy { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    private val inputFormat by lazy {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }
    private var startDate: Date? = null
    private var endDate: Date? = null

    // Priority
    private var selectedPriority = 0

    // Tags
    private val tagColorManager = TagColorManager()

    // Steps
    private lateinit var stepsManager: StepsManager

    // --------------------------------------------------
    // Lifecycle
    // --------------------------------------------------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCreatingOrUpdatingTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBar()
        initializeScreen()
        setupListeners()
        observeResults()
    }

    private fun initializeScreen() {

        currentTask = if (intent.getStringExtra("Status") == "Update") {
            IntentCompat.getParcelableExtra(intent, "task", Task::class.java)
        } else {
            null
        }

        screenMode = if (currentTask != null) {
            ScreenMode.UPDATE
        } else {
            ScreenMode.CREATE
        }

        setupToolbar(currentTask?.name ?: getString(R.string.create_task))

        setupImagePicker()
        setupPriority()
        setupSteps()

        currentTask?.let(::populateTask)

        binding.createButton.text = getString(
            if (screenMode == ScreenMode.UPDATE) {
                R.string.update
            } else {
                R.string.create
            }
        )
    }

    // --------------------------------------------------
    // Setup
    // --------------------------------------------------

    @Suppress("DEPRECATION")
    private fun setupStatusBar() {
        window.statusBarColor = getColor(R.color.color_create_background)
    }

    private fun setupToolbar(title: String) {
        binding.toolbar.root.background =
            ContextCompat.getDrawable(this, R.color.color_create_background)
        binding.toolbar.toolbarTitle.text = title
        binding.toolbar.back.setOnClickListener { finish() }
    }

    private fun setupListeners() {

        setupCoverListeners()
        setupDateListeners()
        setupStepsListener()

        binding.createButton.setOnClickListener {
            submitTask()
        }
    }

    // --------------------------------------------------
    // Image
    // --------------------------------------------------

    private fun setupImagePicker() {
        binding.coverContainer.cover.setImageResource(R.drawable.asset_task_cover)
        imagePicker = ImagePicker(this) { selectedImage ->
            taskCoverFile = selectedImage.file
            binding.coverContainer.cover.setImageBitmap(selectedImage.bitmap)
            binding.coverContainer.coverButtonsLayout.isVisible = false
        }
    }

    private fun setupCoverListeners() {

        binding.coverContainer.cover.setOnClickListener {
            binding.coverContainer.coverButtonsLayout.isVisible = true
        }

        binding.coverContainer.uploadCoverButton.setOnClickListener {
            imagePicker.showImagePickerDialog()
        }

        binding.coverContainer.deleteCoverButton.setOnClickListener {
            imagePicker.deleteSelectedImage()
            taskCoverFile = null
            binding.coverContainer.cover.setImageResource(R.drawable.asset_task_cover)
        }

        binding.coverContainer.closeButtonsLayout.setOnClickListener {
            binding.coverContainer.coverButtonsLayout.isVisible = false
        }
    }

    // --------------------------------------------------
    // Priority
    // --------------------------------------------------

    private fun setupPriority() {
        val prioritySpinner = PrioritySpinner(this, binding.prioritySelector.root) { priority ->
            selectedPriority = priority
            updatePriorityColor(priority)
        }
        binding.prioritySelector.root.setOnClickListener {
            prioritySpinner.show()
        }
    }

    private fun updatePriorityColor(priority: Int) {
        val color = PriorityColors(this).colors.getOrNull(priority) ?: return
        binding.prioritySelector.priority.backgroundTintList = ColorStateList.valueOf(color)
    }

    // --------------------------------------------------
    // Dates
    // --------------------------------------------------

    private fun setupDateListeners() {

        binding.startDateButton.setOnClickListener {
            datePicker.show(initialDate = startDate, minDate = Date()) { selected ->
                startDate = selected

                binding.startDateButton.text = displayFormat.format(selected)

                if (endDate?.before(selected) == true) {
                    endDate = null
                    binding.endDateButton.text = getString(R.string.end_date)
                }
            }
        }

        binding.endDateButton.setOnClickListener {

            val start = startDate ?: run {
                showMessage("Please select a start date first")
                return@setOnClickListener
            }

            datePicker.show(initialDate = endDate ?: start, minDate = start) { selected ->
                endDate = selected
                binding.endDateButton.text = displayFormat.format(selected)
            }
        }
    }

    // --------------------------------------------------
    // Steps
    // --------------------------------------------------

    private fun setupSteps() {
        stepsManager = StepsManager(this, binding.stepsLayout)
    }

    private fun setupStepsListener() {
        binding.addStepButton.setOnClickListener {
            stepsManager.addStep()
        }
    }

    // --------------------------------------------------
    // Populate Update Data
    // --------------------------------------------------

    private fun populateTask(task: Task) {

        binding.taskName.setText(task.name)
        binding.taskDescription.setText(task.disc)

        binding.taskTag.setText(task.tag?.name.orEmpty())

        // Cover
        task.image
            ?.takeIf { it.isNotEmpty() }
            ?.let { image ->

                Glide.with(this)
                    .load("https://intime-9hga.onrender.com/api/v1/images/$image")
                    .placeholder(R.drawable.ic_loading)
                    .error(R.drawable.asset_task_cover)
                    .into(binding.coverContainer.cover)
            }

        // Dates
        startDate = parseDate(task.startAt)
        endDate = parseDate(task.endAt)

        startDate?.let { binding.startDateButton.text = displayFormat.format(it) }

        endDate?.let { binding.endDateButton.text = displayFormat.format(it) }

        // Priority
        selectedPriority = task.priority
        updatePriorityColor(selectedPriority)

        // Steps
        task.steps.forEach { step ->
            stepsManager.setCurrentStep(step)
        }
    }

    private fun parseDate(value: String?): Date? {
        if (value.isNullOrBlank()) return null

        return try {
            inputFormat.parse(value)
        } catch (_: Exception) {
            null
        }
    }

    // --------------------------------------------------
    // Submit
    // --------------------------------------------------

    private fun submitTask() {

        clearErrors()

        val taskName = binding.taskName.text.toString().trim()

        if (!validateInput(taskName)) return

        val start = startDate ?: return
        val end = endDate ?: return

        val taskTag = binding.taskTag.text.toString().trim()

        val taskDescription = binding.taskDescription.text.toString().trim()

        val steps = stepsManager.getStepsList()

        setLoading(true)

        viewModel.fetchTags { result ->

            result.onSuccess { allTags ->
                val tagColor = tagColorManager.getTagColor(tagName = taskTag, allTags = allTags)
                sendTask(
                    taskName = taskName,
                    description = taskDescription,
                    startDate = start,
                    endDate = end,
                    steps = steps,
                    tag = Tag(taskTag, tagColor.color)
                )
            }

            result.onFailure { error ->
                setLoading(false)
                showMessage(error.message ?: "Failed Connect, Try Again")
            }
        }
    }

    private fun sendTask(
        taskName: String,
        description: String,
        startDate: Date,
        endDate: Date,
        steps: List<String>,
        tag: Tag
    ) {

        val startAt = datePicker.convertToISO8601(startDate)
        val endAt = datePicker.convertToISO8601(endDate)

        when (screenMode) {

            ScreenMode.CREATE -> {

                viewModel.createTask(
                    taskName,
                    description,
                    selectedPriority.toString(),
                    startAt,
                    endAt,
                    taskCoverFile,
                    steps,
                    tag
                )
            }

            ScreenMode.UPDATE -> {

                val taskId = currentTask?.id ?: run {
                    setLoading(false)
                    showMessage("Task ID is missing")
                    return
                }

                val taskName =
                    if (binding.taskName.text.toString() == taskName) null else binding.taskName.text.toString()
                viewModel.updateTask(
                    taskId,
                    taskName,
                    description,
                    selectedPriority.toString(),
                    startAt,
                    endAt,
                    taskCoverFile,
                    steps,
                    tag
                )
            }
        }
    }

    // --------------------------------------------------
    // Validation
    // --------------------------------------------------

    private fun validateInput(taskName: String): Boolean {

        if (taskName.isBlank()) {
            binding.taskName.error = "Empty Field"
            return false
        }

        if (startDate == null) {
            showMessage("You didn't select start date")
            return false
        }

        if (endDate == null) {
            showMessage("You didn't select end date")
            return false
        }

        if (endDate!!.before(startDate)) {
            showMessage("End date must be after start date")
            return false
        }

        return true
    }

    private fun clearErrors() {
        binding.taskName.error = null
    }

    // --------------------------------------------------
    // Results
    // --------------------------------------------------

    private fun observeResults() {

        viewModel.createTaskMessage.observe(this) { message ->
            if (screenMode != ScreenMode.CREATE) return@observe
            handleResult(message, "Task Created Successfully")
        }

        viewModel.updateTaskMessage.observe(this) { message ->
            if (screenMode != ScreenMode.UPDATE) return@observe
            handleResult(message, "Task Updated Successfully")
        }
    }

    private fun handleResult(message: String, successMessage: String) {

        setLoading(false)

        if (message == "true") {
            showMessage(successMessage)
            finish()
        } else {
            showMessage(message)
        }
    }

    // --------------------------------------------------
    // Loading
    // --------------------------------------------------

    private fun setLoading(isLoading: Boolean) {
        binding.createButton.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        binding.createButton.text = if (isLoading) {
            ""
        } else {
            getString(
                if (screenMode == ScreenMode.UPDATE) {
                    R.string.update
                } else {
                    R.string.create
                }
            )
        }
    }

    // --------------------------------------------------
    // Helpers
    // --------------------------------------------------

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}