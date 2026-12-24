package com.ziademad.in_time.ui.projects.members

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.ListPopupWindow
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityMemberPageBinding
import com.ziademad.in_time.network.project.project_members.MemberRecord
import com.ziademad.in_time.ui.my_project.project_task.CreateTaskProject
import com.ziademad.in_time.ui.profile.bindInfo
import com.ziademad.in_time.viewmodels.ProjectViewModel

class MemberPage : AppCompatActivity() {
    private lateinit var binding: ActivityMemberPageBinding
    private val viewModel by lazy { ProjectViewModel(this) }

    private var projectId: String = ""
    private var adminId: String = ""
    private var isAdmin: Boolean = false
    private lateinit var member: MemberRecord

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMemberPageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        member = IntentCompat.getParcelableExtra(intent, "member", MemberRecord::class.java)!!

        isAdmin = intent.getBooleanExtra("isAdmin", false)
        adminId = intent.getStringExtra("adminId") ?: ""
        projectId = intent.getStringExtra("projectId") ?: ""

        checkIsAdmin()

        setupToolbar(member.name)

        setupMember(member)

        sendTask(projectId, member.id)
    }

    private fun checkIsAdmin() {
        if (isAdmin) {
            if (member.id != adminId) {
                binding.addTaskButtonContainer.isVisible = true
                binding.toolbar.menu.isVisible = true
            }
        }
    }

    private fun setupToolbar(memberName: String) {
        binding.toolbar.toolbarTitle.text = memberName
        binding.toolbar.back.setOnClickListener { finish() }
        binding.toolbar.menu.apply {
            setImageResource(R.drawable.ic_menu)
            setOnClickListener { showPopupMenu(it) }
        }
    }

    private enum class ProjectMenuAction { REMOVE }

    private data class CustomMenuItem(
        val text: String,
        val iconRes: Int,
        val action: ProjectMenuAction
    )

    private fun showPopupMenu(anchor: View) {

        val menuItems = buildList {
            add(
                CustomMenuItem(
                    getString(R.string.delete),
                    R.drawable.ic_delete,
                    ProjectMenuAction.REMOVE
                )
            )
        }

        val popup = ListPopupWindow(this).apply {
            anchorView = anchor
            width = (200 * resources.displayMetrics.density).toInt()

            setBackgroundDrawable(
                ContextCompat.getDrawable(
                    this@MemberPage,
                    R.drawable.background_modern_popup
                )
            )

            setAdapter(createMenuAdapter(menuItems))

            setOnItemClickListener { _, _, position, _ ->
                dismiss()

                when (menuItems[position].action) {
                    ProjectMenuAction.REMOVE -> showRemoveMemberDialog()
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

    private fun setupMember(member: MemberRecord) {
        bindMemberAvatar(member.avatar)
        bindMemberInfo(member)
        bindMemberAchievements(member)
    }

    private fun bindMemberAvatar(memberAvatar: String) {
        Glide.with(this)
            .load("https://intime-9hga.onrender.com/api/v1/images/${memberAvatar}")
            .placeholder(R.drawable.ic_profile_default)
            .error(R.drawable.ic_profile_default)
            .into(binding.profileAvatar)
    }

    private fun getMemberRank(memberPoints: Int): String {
        return if (memberPoints <= 100) {
            1.toString()
        } else {
            ((memberPoints / 100) + 1).toString()
        }
    }

    private fun bindMemberAchievements(member: MemberRecord) {
        binding.profileAchievementsCard.level.text = getMemberRank(member.points.totalPoints)
        binding.profileAchievementsCard.rank.text = "0"
        binding.profileAchievementsCard.totalPoints.text = member.points.totalPoints.toString()
    }

    private fun bindMemberInfo(member: MemberRecord) {
        binding.profileInfoCard.usernameRow.bindInfo(
            getString(R.string.username),
            member.name,
            R.drawable.ic_profile
        )
        member.title?.let {
            binding.profileInfoCard.titleRow.bindInfo(
                getString(R.string.title),
                it,
                R.drawable.ic_title
            )
        }
        binding.profileInfoCard.emailRow.bindInfo(
            getString(R.string.email),
            member.email,
            R.drawable.ic_email
        )
        binding.profileInfoCard.phoneRow.bindInfo(
            getString(R.string.phone),
            member.phone.toString(),
            R.drawable.ic_phone
        )
        member.about?.let {
            binding.profileInfoCard.aboutRow.bindInfo(
                getString(R.string.about),
                it,
                R.drawable.ic_about
            )
        }
    }

    private fun showRemoveMemberDialog() {

        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_remove_member, null)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.show()

        dialog.window?.setBackgroundDrawableResource(R.color.transparent)

        setupLogOutDialogButtons(view = dialogView, dialog = dialog)
    }

    private fun setupLogOutDialogButtons(view: View, dialog: AlertDialog) {

        val removeButton = view.findViewById<Button>(R.id.removeButton)
        val cancelButton = view.findViewById<Button>(R.id.cancelButton)

        removeButton.setOnClickListener {
            removeMember(view, dialog)
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun removeMember(view: View, dialog: AlertDialog) {

        setLoading(view, true)

        viewModel.removeMember(projectId, member.id)

        viewModel.removeMembersMessage.observe(this) { message ->

            setLoading(view, false)
            dialog.dismiss()

            if (message == "true") {
                showMessage("You removed $")
            } else {
                showMessage(message)
            }
        }
    }

    private fun sendTask(projectId: String, memberId: String) {
        binding.sendTaskButton.setOnClickListener {
            val intent = Intent(this, CreateTaskProject::class.java)
            intent.putExtra("projectId", projectId)
            intent.putExtra("memberId", memberId)
            startActivity(intent)
        }
    }

    private fun setLoading(view: View, isLoading: Boolean) {

        val removeButton = view.findViewById<Button>(R.id.removeButton)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)

        removeButton.isEnabled = !isLoading
        progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        removeButton.text = when {
            isLoading -> ""
            else -> getString(R.string.remove)
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}