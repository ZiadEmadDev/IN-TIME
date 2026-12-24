package com.ziademad.in_time.ui

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.ziademad.in_time.R

@BindingAdapter("avatar")
fun bindAvatar(imageView: ImageView, avatar: String?) {
    Glide.with(imageView.context)
        .load(avatar)
        .placeholder(R.drawable.ic_profile_default)
        .error(R.drawable.ic_profile_default)
        .into(imageView)
}