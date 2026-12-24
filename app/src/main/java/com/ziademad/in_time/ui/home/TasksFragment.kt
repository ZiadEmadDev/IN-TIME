package com.ziademad.in_time.ui.home

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayoutMediator
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.FragmentTasksBinding
import com.ziademad.in_time.ui.MyViewPagerAdapter
import com.ziademad.in_time.ui.tasks.BacklogTasksFragment
import com.ziademad.in_time.ui.tasks.CompletedTasksFragment
import com.ziademad.in_time.ui.tasks.InProgressTasksFragment

class TasksFragment : Fragment() {
    private var _binding: FragmentTasksBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTasksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupTabLayout()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun setupTabLayout() {

        binding.viewPager.isSaveEnabled = false

        val adapter = MyViewPagerAdapter(childFragmentManager, lifecycle)

        adapter.let {
            it.addFragment(InProgressTasksFragment(), getString(R.string.in_progress))
            it.addFragment(CompletedTasksFragment(), getString(R.string.completed))
            it.addFragment(BacklogTasksFragment(), getString(R.string.backlog))
            it.notifyDataSetChanged()
        }

        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = adapter.getPageTitle(position)
            binding.viewPager.setCurrentItem(tab.position, true)
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}