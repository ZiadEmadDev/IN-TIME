package com.ziademad.in_time.ui.home

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityHomePageBinding
import com.ziademad.in_time.network.auth.SessionManager
import com.ziademad.in_time.ui.auth.ChangePasswordPage
import com.ziademad.in_time.ui.auth.SigningPage
import com.ziademad.in_time.ui.bindAvatar
import com.ziademad.in_time.ui.creating_and_updating.CreatingOrUpdatingProjectPage
import com.ziademad.in_time.ui.creating_and_updating.CreatingOrUpdatingTaskPage
import com.ziademad.in_time.ui.notification.NotificationActivity
import com.ziademad.in_time.ui.profile.ProfilePage
import com.ziademad.in_time.ui.profile.SettingsPage
import com.ziademad.in_time.viewmodels.HomeViewModel

class HomePage : AppCompatActivity() {
    private lateinit var binding: ActivityHomePageBinding
    private val homeModel by lazy { HomeViewModel(this) }
    private val sessionManger by lazy { SessionManager(this) }

//    private var pendingProjectId: String? = null
//    private var pendingOtp: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHomePageBinding.inflate(layoutInflater)
        setContentView(binding.root)

//        handleIncomingIntent(intent)

        setupToolbar()
        setupDrawer()
        setupBottomNavigation()
        setupAddButton()

        observeProfile()
//        observeJoinProject()
    }

    // ----------------------------------------------------
    // Toolbar
    // ----------------------------------------------------

    private fun setupToolbar() = with(binding.toolbar) {

        profileAvatar.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        notificationButton.setOnClickListener {
            navigateToActivity(NotificationActivity::class.java)
        }
    }

    // ----------------------------------------------------
    // Profile
    // ----------------------------------------------------

    private fun observeProfile() {
        homeModel.profile.observe(this) { profile ->

            bindAvatar(binding.toolbar.profileAvatar, profile.avatar)

            bindAvatar(binding.navigationView.profileAvatar, profile.avatar)
            binding.navigationView.profileName.text = profile.name
            binding.navigationView.profileEmail.text = profile.email
        }
    }

    // ----------------------------------------------------
    // Bottom Navigation
    // ----------------------------------------------------

    private fun setupBottomNavigation() {

        navigateTo(fragment = HomeFragment(), title = R.string.home)

        binding.bottomNavBar.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.homeFragment -> {
                    navigateTo(fragment = HomeFragment(), title = R.string.home)
                    true
                }

                R.id.tasksFragment -> {
                    navigateTo(fragment = TasksFragment(), title = R.string.tasks)
                    true
                }

                R.id.projectsFragment -> {
                    navigateTo(fragment = ProjectsFragment(), title = R.string.projects)
                    true
                }

                R.id.calenderFragment -> {
                    navigateTo(fragment = CalenderFragment(), title = R.string.calender)
                    true
                }

                else -> false
            }
        }
    }

    private fun navigateTo(fragment: Fragment, title: Int) {
        binding.toolbar.toolbarTitle.text = getString(title)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainerView, fragment)
            .commit()
    }

    // ----------------------------------------------------
    // Create Task / Project
    // ----------------------------------------------------

    private fun setupAddButton() {
        binding.addButton.setOnClickListener {
            showCreateOptions()
        }
    }

    @SuppressLint("InflateParams")
    private fun showCreateOptions() {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.layout_add_bottom_sheet, null)
        dialog.setContentView(view)
        setupCreateOptionsButtons(view = view, dialog = dialog)
        dialog.show()
    }

    private fun setupCreateOptionsButtons(view: View, dialog: BottomSheetDialog) {

        val createTaskButton = view.findViewById<View>(R.id.createTaskButton)
        val createProjectButton = view.findViewById<View>(R.id.createProjectButton)

        createTaskButton.setOnClickListener {
            dialog.dismiss()
            navigateToActivity(CreatingOrUpdatingTaskPage::class.java)
        }

        createProjectButton.setOnClickListener {
            dialog.dismiss()
            navigateToActivity(CreatingOrUpdatingProjectPage::class.java)
        }
    }

    private fun navigateToActivity(activity: Class<*>) {
        startActivity(Intent(this, activity))
    }

    // ----------------------------------------------------
    // Navigation Drawer
    // ----------------------------------------------------

    private fun setupDrawer() = with(binding.navigationView) {

        profile.setOnClickListener {
            navigateFromDrawer(ProfilePage::class.java)
        }

        settings.setOnClickListener {
            navigateFromDrawer(SettingsPage::class.java)
        }

        changePassword.setOnClickListener {
            navigateFromDrawer(ChangePasswordPage::class.java)
        }

        joinProject.setOnClickListener {
            closeDrawer()
            showJoinProjectDialog()
        }

        logOut.setOnClickListener {
            showLogOutDialog()
        }
    }

    private fun navigateFromDrawer(activity: Class<*>) {
        closeDrawer()
        navigateToActivity(activity)
    }

    private fun closeDrawer() {
        binding.drawerLayout.closeDrawer(GravityCompat.START)
    }

    // ----------------------------------------------------
    // Join Project
    // ----------------------------------------------------

    @SuppressLint("InflateParams")
    private fun showJoinProjectDialog() {

        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.layout_join_project, null)
        dialog.setContentView(view)

        val linkLayout = view.findViewById<TextInputLayout>(R.id.linkTextInputLayout)
        val linkInput = view.findViewById<TextInputEditText>(R.id.linkEditText)
        val joinButton = view.findViewById<View>(R.id.joinProjectButton)

        joinButton.setOnClickListener {

            val fullLink = linkInput.text?.toString()?.trim().orEmpty()

            linkInput.clearFocus()

            if (!validateProjectLink(fullLink, linkLayout)) {
                return@setOnClickListener
            }

            val projectId = fullLink.substring(66, 90)
            val otp = fullLink.substring(91, 95)

            joinProject(projectId = projectId, otp = otp, dialog = dialog)
        }

        dialog.show()
    }

    private fun joinProject(projectId: String, otp: String, dialog: BottomSheetDialog) {
        homeModel.joinProject(projectId, otp)

        homeModel.joinProjectMessage.observe(this) { message ->

            if (message == "true") {
                dialog.dismiss()
                Toast.makeText(this, "Join Project Success", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validateProjectLink(link: String, layout: TextInputLayout): Boolean {

        if (link.isBlank()) {
            layout.error = getString(R.string.empty_field)
            return false
        }

        // The current link format requires at least 95 characters.
        if (link.length < 95) {
            layout.error = "Invalid project link"
            return false
        }

        layout.error = null
        return true
    }

    // ----------------------------------------------------
    // Log Out
    // ----------------------------------------------------

    private fun showLogOutDialog() {

        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_log_out, null)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(R.color.transparent)

        setupLogOutDialogButtons(view = dialogView, dialog = dialog)
    }

    private fun setupLogOutDialogButtons(view: View, dialog: AlertDialog) {

        val logOutButton = view.findViewById<Button>(R.id.logOutButton)
        val cancelButton = view.findViewById<Button>(R.id.cancelButton)

        logOutButton.setOnClickListener {
            logOut(view, dialog)
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun logOut(view: View, dialog: AlertDialog) {

        setLoading(view, true)

        homeModel.logOut()

        homeModel.logOutMessage.observe(this) { message ->

            setLoading(view, false)
            closeDrawer()
            dialog.dismiss()

            if (message == "true") {
                finishSession()
            } else {
                showMessage(message)
            }
        }
    }

    private fun finishSession() {
        sessionManger.logout()
        val intent = Intent(this, SigningPage::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
    }

    private fun setLoading(view: View, isLoading: Boolean) {

        val logOutButton = view.findViewById<Button>(R.id.logOutButton)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        logOutButton.isEnabled = !isLoading
        progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        logOutButton.text = when {
            isLoading -> ""
            else -> getString(R.string.log_out)
        }
    }

    // ----------------------------------------------------
    // Show Messages
    // ----------------------------------------------------

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}


//override fun onNewIntent(intent: Intent) {
//    super.onNewIntent(intent)
//
//    setIntent(intent)
//
//    handleIncomingIntent(intent)
//}
//
//private fun handleIncomingIntent(intent: Intent?) {
//
//    if (intent?.action != Intent.ACTION_VIEW) {
//        return
//    }
//
//    val uri: Uri = intent.data ?: return
//
//    if (uri.host != "intime-9hga.onrender.com") {
//        return
//    }
//
//    if (uri.path != "/joinProject") {
//        return
//    }
//
//    val projectId = uri.getQueryParameter("projectId")
//    val otp = uri.getQueryParameter("otp")
//
//    if (projectId.isNullOrBlank() || otp.isNullOrBlank()) {
//        Toast.makeText(this, "Invalid project link", Toast.LENGTH_SHORT).show()
//
//        return
//    }
//
//    pendingProjectId = projectId
//    pendingOtp = otp
//
//    processPendingJoin()
//}
//
//private fun processPendingJoin() {
//
//    val projectId = pendingProjectId ?: return
//    val otp = pendingOtp ?: return
//
//    if (sessionManger.isSessionEmpty()) {
//        startActivity(Intent(this, SignPage::class.java))
//        processPendingJoin()
//        return
//    }
//
//    pendingProjectId = null
//    pendingOtp = null
//
//    joinProjectAutomatically(projectId = projectId, otp = otp)
//}
//
//private fun joinProjectAutomatically(projectId: String, otp: String) {
//
//    homeModel.joinProject(projectId, otp)
//
//    homeModel.joinProjectMessage.observe(this) { message ->
//
//        if (message == "true") {
//            Toast.makeText(this, "Join Project Success", Toast.LENGTH_SHORT).show()
//            navigateTo(fragment = ProjectsFragment(), title = R.string.projects)
//
//        } else {
//            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
//        }
//    }
//}
//
//private fun observeJoinProject() {
//    homeModel.joinProjectMessage.observe(this) { message ->
//
//        when (message) {
//
//            "true" -> {
//                Toast.makeText(this, "Join Project Success", Toast.LENGTH_SHORT).show()
//            }
//
//            else -> {
//                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//}