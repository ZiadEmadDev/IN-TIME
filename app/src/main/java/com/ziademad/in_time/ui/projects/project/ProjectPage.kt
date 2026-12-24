package com.ziademad.in_time.ui.projects.project

import android.app.AlertDialog
import android.content.Intent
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
import com.bumptech.glide.Glide
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityProjectPageBinding
import com.ziademad.in_time.network.profile.ProfileManager
import com.ziademad.in_time.network.project.Project
import com.ziademad.in_time.network.project.project_members.MemberRecord
import com.ziademad.in_time.ui.creating_and_updating.CreatingOrUpdatingProjectPage
import com.ziademad.in_time.ui.projects.members.MembersAdapter
import com.ziademad.in_time.ui.utils.UiState
import com.ziademad.in_time.viewmodels.ProjectViewModel

class ProjectPage : AppCompatActivity() {

    companion object {
        private const val EXTRA_PROJECT = "project"
        private const val IMAGE_BASE_URL = "https://intime-9hga.onrender.com/api/v1/images/"
    }

    private lateinit var binding: ActivityProjectPageBinding
    private val viewModel by lazy { ProjectViewModel(this) }
    private val profileManager by lazy { ProfileManager(this) }

    private var currentProject: Project? = null
    private var projectId: String = ""

    private var membersList = ArrayList<MemberRecord>()

    private var admin = false
    private var adminId: String? = ""

    // Prevent handling old LiveData values after an action.
    private var isDeletingProject = false

    // Refresh only when returning from UpdateTask.
    private var shouldRefreshOnResume = false
    private var deleteDialog: AlertDialog? = null
    private var deleteButton: android.widget.Button? = null
    private var deleteProgressBar: android.widget.ProgressBar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProjectPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val project = IntentCompat.getParcelableExtra(intent, EXTRA_PROJECT, Project::class.java)

        if (project == null) {
            showMessage("Unable to load The Project")
            finish()
            return
        }

        currentProject = project
        projectId = project.id

        initializeScreen()
        setupObservers()
        loadProject()

//        setupProjectTasksButton()
//        setupChatButton()
    }

    override fun onResume() {
        super.onResume()

        if (shouldRefreshOnResume) {
            shouldRefreshOnResume = false
            loadProject()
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
                this@ProjectPage,
                R.color.color_create_background
            )
        )

        back.setOnClickListener {
            finish()
        }

        toolbarTitle.text = currentProject?.name

        menu.apply {
            setOnClickListener { view ->
                currentProject?.let { showPopupMenu(view) }
            }
        }
    }

    // --------------------------------------------------
    // Popup Menu
    // --------------------------------------------------

    private enum class ProjectMenuAction { UPDATE, DELETE, SHARE }

    private data class CustomMenuItem(
        val text: String,
        val iconRes: Int,
        val action: ProjectMenuAction
    )

    private fun showPopupMenu(anchor: View) {

        val menuItems = buildList {
            add(
                CustomMenuItem(
                    getString(R.string.share),
                    R.drawable.ic_share,
                    ProjectMenuAction.SHARE
                )
            )
            add(
                CustomMenuItem(
                    getString(R.string.update),
                    R.drawable.ic_update,
                    ProjectMenuAction.UPDATE
                )
            )
            add(
                CustomMenuItem(
                    getString(R.string.delete),
                    R.drawable.ic_delete,
                    ProjectMenuAction.DELETE
                )
            )
        }

        val popup = ListPopupWindow(this).apply {
            anchorView = anchor
            width = (200 * resources.displayMetrics.density).toInt()

            setBackgroundDrawable(
                ContextCompat.getDrawable(
                    this@ProjectPage,
                    R.drawable.background_modern_popup
                )
            )

            setAdapter(createMenuAdapter(menuItems))

            setOnItemClickListener { _, _, position, _ ->
                dismiss()

                when (menuItems[position].action) {
                    ProjectMenuAction.UPDATE -> editProject()
                    ProjectMenuAction.DELETE -> showDeleteProjectDialog()
                    ProjectMenuAction.SHARE -> shareProject()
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
    // Observers
    // --------------------------------------------------

    private fun setupObservers() {

        // Project loading result
        viewModel.getProjectMessage.observe(this) { message ->
            if (message != "true" && message.isNotBlank()) {
                setupMainUiState(UiState.ERROR)
            }
        }

        // Project data
        viewModel.getProject.observe(this) { project ->
            currentProject = project
            showProject(project)
            setupAdmin(project)
            setupMainUiState(UiState.SUCCESS)
        }

        // Delete Project
        viewModel.deleteProjectMessage.observe(this) { message ->
            if (!isDeletingProject) return@observe

            isDeletingProject = false
            setDeleteLoading(false)

            if (message == "true") {
                showMessage("Project Deleted Successfully")
                finish()
            } else {
                showMessage(message)
            }
        }

        //  Share Project
        viewModel.shareProjectMessage.observe(this) { message ->
            if (message != "true")
                showMessage(message)
        }

        viewModel.shareProjectLink.observe(this) { link ->
            shareProjectLink(link)
        }

        //  Show Members
        viewModel.getMembersMessage.observe(this) { message ->
            if (message != "true") {
                showMessage(message)
            }
        }

        viewModel.getMembers.observe(this) { members ->
            membersList = members as ArrayList<MemberRecord>
            setupMembersList(members)
        }
    }

    // --------------------------------------------------
    // Delete Task
    // --------------------------------------------------

    private fun showDeleteProjectDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_delete_task_or_project, null)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        deleteDialog = dialog

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(R.color.transparent)

        deleteButton = dialog.findViewById(R.id.deleteButton)
        deleteProgressBar = dialog.findViewById(R.id.progressBar)

        dialog.findViewById<TextView>(R.id.primaryMessage).text = getString(R.string.delete_project)

        dialog.findViewById<android.widget.Button>(R.id.cancelButton)?.setOnClickListener {
            if (!isDeletingProject) {
                dialog.dismiss()
            }
        }

        deleteButton?.setOnClickListener {
            if (isDeletingProject) return@setOnClickListener

            isDeletingProject = true
            setDeleteLoading(true)

            viewModel.deleteProject(projectId)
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
    // Navigation
    // --------------------------------------------------

    private fun editProject() {
        val project = currentProject ?: return
        shouldRefreshOnResume = true

        startActivity(
            Intent(this, CreatingOrUpdatingProjectPage::class.java).apply {
                putExtra("Status", "Update")
                putExtra(EXTRA_PROJECT, project)
            }
        )
    }

    // --------------------------------------------------
    // Share Project
    // --------------------------------------------------

    private fun shareProject() {
        viewModel.shareProject(projectId)
    }

    private fun shareProjectLink(link: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Join my project on InTime!\n\n$link")
        }
        val chooser = Intent.createChooser(shareIntent, "Share project")
        startActivity(chooser)
    }

    // --------------------------------------------------
    // Project
    // --------------------------------------------------

    private fun loadProject() {
        setupMainUiState(UiState.LOADING)
        viewModel.getProject(projectId)
        loadMembers(projectId)
    }

    private fun showProject(project: Project) {

        setupToolbar()

        // Cover image
        Glide.with(this)
            .load("${IMAGE_BASE_URL}${project.photo}")
            .placeholder(R.drawable.ic_loading)
            .error(R.drawable.asset_project_cover)
            .into(binding.coverContainer.cover)
    }

    // --------------------------------------------------
    // Members
    // --------------------------------------------------

    private fun loadMembers(id: String) {
        viewModel.getMembers(id)
    }

    private fun setupMembersList(members: List<MemberRecord>?) {
        binding.membersRecyclerView.adapter =
            MembersAdapter(this, members ?: emptyList(), projectId, admin, adminId)
    }

    private fun setupAdmin(project: Project) {
        val currentUserId = profileManager.getProfileId()
        val actualAdmin = project.members.firstOrNull { it.role == "admin" }

        adminId = actualAdmin?.memberId
        admin = (actualAdmin != null && actualAdmin.memberId == currentUserId)

        if (admin) {
            binding.toolbar.menu.isVisible = true
        }
    }

//    private fun setupProjectTasksButton() {
//        binding.viewTasksButton.setOnClickListener {
//            val project: Project = intent.getParcelableExtra("project")!!
//            val intent = Intent(this, MyProject::class.java)
//            intent.putExtra("projectId", project.id)
//            intent.putExtra("admin", admin)
//            intent.putExtra("adminId", adminId)
//            intent.putExtra("project", project)
//            intent.putExtra("membersNames", membersNames)
//            intent.putExtra("membersAvatars", membersAvatars)
//            intent.putExtra("membersIds", membersIds)
//            startActivity(intent)
//        }
//    }

//    private fun setupChatButton() {
//        binding.chatButton.setOnClickListener {
//            val project: Project = intent.getParcelableExtra("project")!!
//            val intent = Intent(this, ChatPage::class.java)
//            intent.putExtra("project", project)
//            intent.putExtra("membersNames", membersNames)
//            intent.putExtra("membersAvatars", membersAvatars)
//            intent.putExtra("membersIds", membersIds)
//            startActivity(intent)
//        }
//    }

    private fun setupMainUiState(state: UiState) {
        binding.projectLoadingLayout.root.isVisible = state == UiState.LOADING
        binding.error404Layout.root.isVisible = state == UiState.ERROR
        binding.projectPageLayout.isVisible = state == UiState.SUCCESS
        if (state != UiState.LOADING) {
            stopShimmer()
        }
    }

    private fun stopShimmer() {
        binding.projectLoadingLayout.pageShimmer.stopShimmer()
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}