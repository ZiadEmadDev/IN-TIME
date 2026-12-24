package com.ziademad.in_time.ui.profile

import android.view.View
import com.ziademad.in_time.databinding.ItemProfileInfoBinding

fun ItemProfileInfoBinding.bindInfo(label: String, value: String, iconRes: Int) {

    infoIcon.setImageResource(iconRes)
    infoLabel.text = label
    infoValue.text = value
    infoEditText.setText(value)

    infoValue.visibility = View.VISIBLE
    infoTextInputLayout.visibility = View.GONE
}