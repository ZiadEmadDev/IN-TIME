package com.ziademad.in_time.ui.profile

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.ziademad.in_time.R
import com.ziademad.in_time.data.local.session.SessionManager
import com.ziademad.in_time.databinding.ActivityProfileBinding
import com.ziademad.in_time.ui.signing.SigningPage
import com.ziademad.in_time.viewmodels.ProfileViewModel

class ProfilePage : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private val viewModel by lazy { ProfileViewModel(this) }
    private val sessionManager by lazy { SessionManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupObservable()
        setupDeleteAccountButton()
    }

    private fun setupToolbar() {
        binding.toolbar.toolbarTitle.text = getString(R.string.my_profile)
        binding.toolbar.back.setOnClickListener { finish() }
    }

    private fun setProfileAvatar(avatar: String) {
        Glide.with(this)
            .load("https://intime-9hga.onrender.com/api/v1/images/${avatar}")
            .placeholder(R.drawable.ic_profile_default)
            .error(R.drawable.ic_profile_default)
            .into(binding.profileAvatar)
    }

    private fun setupObservable() {
        viewModel.profile.observe(this) { profile ->
            setProfileAvatar(profile.avatar)
            binding.profileName.text = profile.name
            binding.profileTitle.text = profile.title
            binding.profileAbout.text = profile.about
            binding.profileAchievements.level.text = profile.level
            binding.profileAchievements.rank.text = profile.rank
            binding.profileAchievements.totalPoints.text = profile.totalPoints
        }
    }

    private fun setupDeleteAccountButton() {
        binding.deleteAccountButton.setOnClickListener {
            showDeleteAccountDialog()
        }
    }

    private fun showDeleteAccountDialog() {

        val dialogView =
            LayoutInflater.from(this).inflate(R.layout.layout_delete_account_dialog, null)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(R.color.transparent)

        setupDeleteAccountDialogButtons(view = dialogView, dialog = dialog)
    }

    private fun setupDeleteAccountDialogButtons(view: View, dialog: AlertDialog) {

        val deleteAccountButton = dialog.findViewById<Button>(R.id.deleteAccountButton)
        val cancelButton = dialog.findViewById<Button>(R.id.cancelButton)

        deleteAccountButton.setOnClickListener {
            deleteAccount(view, dialog)
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun deleteAccount(view: View, dialog: AlertDialog) {

        setLoading(view, true)

        viewModel.deleteAccount()

        viewModel.deleteAccountMessage.observe(this) { message ->

            setLoading(view, false)
            dialog.dismiss()

            if (message == "true") {
//                sessionManager.clearTokens()
                val intent = Intent(this, SigningPage::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
            } else {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setLoading(view: View, isLoading: Boolean) {

        val deleteAccountButton = view.findViewById<Button>(R.id.deleteAccountButton)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        deleteAccountButton.isEnabled = !isLoading
        progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        deleteAccountButton.text = when {
            isLoading -> ""
            else -> getString(R.string.delete)
        }
    }
}