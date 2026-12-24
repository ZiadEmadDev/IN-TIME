package com.ziademad.in_time.ui.home

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayoutMediator
import com.ziademad.in_time.R
import com.ziademad.in_time.databinding.FragmentProjectsBinding
import com.ziademad.in_time.ui.MyViewPagerAdapter
import com.ziademad.in_time.ui.projects.AllProjectsFragment
import com.ziademad.in_time.ui.projects.AsAdminFragment
import com.ziademad.in_time.ui.projects.AsMemberFragment

class ProjectsFragment : Fragment() {
    private var _binding: FragmentProjectsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProjectsBinding.inflate(inflater, container, false)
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
            it.addFragment(AllProjectsFragment(), getString(R.string.all_projects))
            it.addFragment(AsAdminFragment(), getString(R.string.as_admin))
            it.addFragment(AsMemberFragment(), getString(R.string.as_member))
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