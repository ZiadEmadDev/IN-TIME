package com.ziademad.in_time.ui.profile

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivitySettingsBinding
import com.ziademad.in_time.ui.signing.utils.AuthValidator
import com.ziademad.in_time.ui.utils.image_picker.ImagePicker
import com.ziademad.in_time.viewmodels.ProfileViewModel
import java.io.File

class SettingsPage : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private val viewModel by lazy { ProfileViewModel(this) }

//    Profile Image

    private lateinit var imagePicker: ImagePicker
    private var profileImage: Bitmap? = null
    private var profileImageFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        bindProfileInfo()
        setupImagePicker()

        setupUpdateProfileAvatarButton()
        setupEditProfileButton()
    }

    private fun setupToolbar() {
        binding.toolbar.toolbarTitle.text = getString(R.string.settings)
        binding.toolbar.back.setOnClickListener { finish() }
    }

    private fun setupImagePicker() {
        imagePicker = ImagePicker(this) { selectedImage ->
            profileImage = selectedImage.bitmap
            profileImageFile = selectedImage.file
            binding.profileAvatar.setImageBitmap(selectedImage.bitmap)
        }
    }

    private fun bindProfileInfo() {

        viewModel.profile.observe(this) { profile ->

            binding.profileAvatar.setImageResource(R.drawable.ic_profile_default)

            binding.profileInfoCard.usernameRow.bindInfo(
                getString(R.string.username), profile.name, R.drawable.ic_profile
            )

            binding.profileInfoCard.titleRow.bindInfo(
                getString(R.string.title), profile.title, R.drawable.ic_title
            )

            binding.profileInfoCard.emailRow.bindInfo(
                getString(R.string.email), profile.email, R.drawable.ic_email
            )

            binding.profileInfoCard.phoneRow.bindInfo(
                getString(R.string.phone), profile.phone, R.drawable.ic_phone
            )

            binding.profileInfoCard.aboutRow.bindInfo(
                getString(R.string.about), profile.about, R.drawable.ic_about
            )
        }
    }

    private fun setupUpdateProfileAvatarButton() {
        binding.updateProfileAvatarButton.setOnClickListener {
            imagePicker.showImagePickerDialog()
        }
    }

    private fun setupEditProfileButton() {
        binding.editProfileButton.setOnClickListener {
            setEditing(true)

            editProfile()
        }
    }

    private fun setEditing(isEditing: Boolean) {
        binding.profileInfoCard.usernameRow.infoValue.isVisible = !isEditing
        binding.profileInfoCard.usernameRow.infoTextInputLayout.isVisible = isEditing
        binding.profileInfoCard.titleRow.infoValue.isVisible = !isEditing
        binding.profileInfoCard.titleRow.infoTextInputLayout.isVisible = isEditing
        binding.profileInfoCard.emailRow.infoValue.isVisible = !isEditing
        binding.profileInfoCard.emailRow.infoTextInputLayout.isVisible = isEditing
        binding.profileInfoCard.phoneRow.infoValue.isVisible = !isEditing
        binding.profileInfoCard.phoneRow.infoTextInputLayout.isVisible = isEditing
        binding.profileInfoCard.aboutRow.infoValue.isVisible = !isEditing
        binding.profileInfoCard.aboutRow.infoTextInputLayout.isVisible = isEditing

        binding.editProfileButton.apply {
            text = if (isEditing) getString(R.string.save)
            else getString(R.string.edit_profile)
        }
    }

    private fun editProfile() {
        binding.editProfileButton.setOnClickListener {
            val name = binding.profileInfoCard.usernameRow.infoEditText.text.toString().trim()
            val title = binding.profileInfoCard.titleRow.infoEditText.text.toString().trim()
            val email = binding.profileInfoCard.emailRow.infoEditText.text.toString().trim()
            val phone = binding.profileInfoCard.phoneRow.infoEditText.text.toString().trim()
            val about = binding.profileInfoCard.aboutRow.infoEditText.text.toString().trim()

            clearErrors()

            if (!validateInput(name, title, email, phone, about)) {
                return@setOnClickListener
            }

            setLoading(true)

            viewModel.editProfile(name, title, phone, about, profileImageFile)

            waitingForResponse()
        }
    }

    private fun waitingForResponse() {
        viewModel.editProfileMessage.observe(this) { message ->
            setLoading(false)
            setEditing(false)
            if (message == "true") {
                Toast.makeText(this, "Profile Updated", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearErrors() {
        binding.profileInfoCard.usernameRow.infoTextInputLayout.error = null
        binding.profileInfoCard.emailRow.infoTextInputLayout.error = null
        binding.profileInfoCard.phoneRow.infoTextInputLayout.error = null
    }

    private fun validateInput(
        username: String,
        title: String,
        email: String,
        phone: String,
        about: String
    ): Boolean {

        val usernameValidationResult = AuthValidator.validateUsername(username)
        val emailValidationResult = AuthValidator.validateEmail(email)
        val phoneValidationResult = AuthValidator.validatePhone(phone)

        if (usernameValidationResult != AuthValidator.VALIDATED) {
            binding.profileInfoCard.usernameRow.infoTextInputLayout.error = usernameValidationResult
            return false
        }

        if (title.isBlank()) {
            binding.profileInfoCard.titleRow.infoTextInputLayout.error = "Empty Field"
            return false
        }

        if (emailValidationResult != AuthValidator.VALIDATED) {
            binding.profileInfoCard.emailRow.infoTextInputLayout.error = emailValidationResult
            return false
        }

        if (phoneValidationResult != AuthValidator.VALIDATED) {
            binding.profileInfoCard.phoneRow.infoTextInputLayout.error = phoneValidationResult
            return false
        }

        if (about.isBlank()) {
            binding.profileInfoCard.aboutRow.infoTextInputLayout.error = "Empty Field"
            return false
        }

        return true
    }

    private fun setLoading(isLoading: Boolean) {
        binding.editProfileButton.isEnabled = !isLoading
        binding.progressBar.isVisible = isLoading
        binding.touchOverlay.isVisible = isLoading
        binding.editProfileButton.text = when {
            isLoading -> ""
            else -> getString(R.string.save)
        }
    }
}