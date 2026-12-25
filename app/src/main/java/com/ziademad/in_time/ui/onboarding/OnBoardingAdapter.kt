package com.ziademad.in_time.ui.on_boarding

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.ziademad.in_time.R

class OnBoardingAdapter(
    private val imageResources: List<Int>
) : RecyclerView.Adapter<OnBoardingAdapter.OnBoardingViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnBoardingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_onboarding_page, parent, false)
        return OnBoardingViewHolder(view)
    }

    override fun onBindViewHolder(holder: OnBoardingViewHolder, position: Int) {
        holder.bind(imageResources[position])
    }

    override fun getItemCount(): Int = imageResources.size

    class OnBoardingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val image: ImageView = itemView.findViewById(R.id.onboardingImage)

        fun bind(imageResource: Int) {
            image.setImageResource(imageResource)
        }
    }

    companion object {
        const val PAGE_COUNT = 3
    }
}
