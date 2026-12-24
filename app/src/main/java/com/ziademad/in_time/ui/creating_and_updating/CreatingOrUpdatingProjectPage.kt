package com.ziademad.in_time.ui.creating_and_updating

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityCreatingOrUpdatingProjectBinding
import com.ziademad.in_time.network.project.Project
import com.ziademad.in_time.ui.utils.image_picker.ImagePicker
import com.ziademad.in_time.viewmodels.ProjectViewModel
import java.io.File

class CreatingOrUpdatingProjectPage : AppCompatActivity() {
    private lateinit var binding: ActivityCreatingOrUpdatingProjectBinding
    private val viewModel by lazy { ProjectViewModel(applicationContext) }

    // Screen Mode
    private enum class ScreenMode { CREATE, UPDATE }

    private var screenMode = ScreenMode.CREATE
    private var currentProject: Project? = null

    // Image
    private lateinit var imagePicker: ImagePicker
    private var projectCoverFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreatingOrUpdatingProjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBar()
        initializeScreen()
        setupListeners()
        observeResults()
    }

    private fun initializeScreen() {

        currentProject = if (intent.getStringExtra("Status") == "Update") {
            IntentCompat.getParcelableExtra(intent, "project", Project::class.java)
        } else {
            null
        }

        screenMode = if (currentProject != null) {
            ScreenMode.UPDATE
        } else {
            ScreenMode.CREATE
        }

        setupToolbar(currentProject?.name ?: getString(R.string.create_project))

        setupImagePicker()

        currentProject?.let(::populateProject)

        binding.createButton.text = getString(
            if (screenMode == ScreenMode.UPDATE) {
                R.string.update
            } else {
                R.string.create
            }
        )
    }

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

        binding.createButton.setOnClickListener {
            submitProject()
        }
    }

    // --------------------------------------------------
    // Image
    // --------------------------------------------------

    private fun setupImagePicker() {
        binding.coverContainer.cover.setImageResource(R.drawable.asset_project_cover)
        imagePicker = ImagePicker(this) { selectedImage ->
            projectCoverFile = selectedImage.file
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
            projectCoverFile = null
            binding.coverContainer.cover.setImageResource(R.drawable.asset_project_cover)
        }

        binding.coverContainer.closeButtonsLayout.setOnClickListener {
            binding.coverContainer.coverButtonsLayout.isVisible = false
        }
    }

    // --------------------------------------------------
    // Populate Update Data
    // --------------------------------------------------

    private fun populateProject(project: Project) {

        binding.projectName.setText(project.name)

        // Cover
        project.photo
            ?.takeIf { it.isNotEmpty() }
            ?.let { image ->

                Glide.with(this)
                    .load("https://intime-9hga.onrender.com/api/v1/images/$image")
                    .placeholder(R.drawable.ic_loading)
                    .error(R.drawable.asset_task_cover)
                    .into(binding.coverContainer.cover)
            }
    }

    // --------------------------------------------------
    // Submit
    // --------------------------------------------------

    private fun submitProject() {

        clearErrors()

        val projectName = binding.projectName.text.toString().trim()

        if (!validateInput(projectName)) return

        setLoading(true)

        sendProject(projectName)
    }

    private fun sendProject(projectName: String) {

        when (screenMode) {

            ScreenMode.CREATE -> {

                viewModel.createProject(projectName, projectCoverFile)
            }

            ScreenMode.UPDATE -> {

                val projectId = currentProject?.id ?: run {
                    setLoading(false)
                    showMessage("Project ID is missing")
                    return
                }

                val projectName =
                    if (binding.projectName.text.toString() == projectName) null else binding.projectName.text.toString()
                viewModel.updateProject(projectId, projectName, projectCoverFile)
            }
        }
    }

    // --------------------------------------------------
    // Validation
    // --------------------------------------------------

    private fun validateInput(taskName: String): Boolean {

        if (taskName.isBlank()) {
            binding.projectName.error = "Empty Field"
            return false
        }

        return true
    }

    private fun clearErrors() {
        binding.projectName.error = null
    }

    // --------------------------------------------------
    // Results
    // --------------------------------------------------

    private fun observeResults() {

        viewModel.createProjectMessage.observe(this) { message ->
            if (screenMode != ScreenMode.CREATE) return@observe
            handleResult(message, "Task Created Successfully")
        }

        viewModel.updateProjectMessage.observe(this) { message ->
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