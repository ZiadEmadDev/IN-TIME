package com.ziademad.in_time.ui.notification

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.ActivityNotificationBinding
import com.ziademad.in_time.ui.utils.UiState
import com.ziademad.in_time.viewmodels.HomeViewModel

class NotificationActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNotificationBinding
    private val viewModel by lazy { HomeViewModel(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()

        setupNotifications()
    }

    private fun setupToolbar() {
        binding.toolbar.toolbarTitle.text = getString(R.string.notifications)
        binding.toolbar.back.setOnClickListener { finish() }
    }

    private fun setupNotifications() {
        viewModel.getNotification()
        viewModel.getNotificationsMessage.observe(this) { message ->
            if (message == "true") {
                viewModel.getNotifications.observe(this) { record ->
                    if (record.notifications.isEmpty()) {
                        setupUiState(UiState.EMPTY)
                    } else {
                        binding.recyclerView.adapter = NotificationAdapter(record.notifications)
                        setupUiState(UiState.SUCCESS)
                    }
                }
            } else {
                setupUiState(UiState.ERROR)
            }
            stopShimmer()
        }
    }

    private fun setupUiState(state: UiState) {
        binding.notificationLoadingLayout.root.isVisible = (state == UiState.LOADING)
        binding.error404Layout.root.isVisible = (state == UiState.ERROR)
        binding.emptyNotificationLayout.root.isVisible = (state == UiState.EMPTY)
        binding.recyclerView.isVisible = (state == UiState.SUCCESS)
    }

    private fun stopShimmer() {
        binding.notificationLoadingLayout.notificationShimmer.stopShimmer()
    }
}