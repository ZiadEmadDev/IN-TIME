package com.ziademad.in_time.ui.projects

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.ziademad.in_time.databinding.FragmentProjectsAsMemberBinding
import com.ziademad.in_time.ui.projects.project.ProjectsAdapter
import com.ziademad.in_time.ui.utils.UiState
import com.ziademad.in_time.viewmodels.ProjectViewModel

class AsMemberFragment : Fragment() {
    private var _binding: FragmentProjectsAsMemberBinding? = null
    private val binding get() = _binding!!
    private val viewModel by lazy { ProjectViewModel(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProjectsAsMemberBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupProjects()
    }

    private fun setupProjects() {
        viewModel.getProjects("user")
        viewModel.getProjectsMessage.observe(viewLifecycleOwner) { message ->
            if (message == "Get all projects success") {
                viewModel.getProjects.observe(viewLifecycleOwner) { projects ->
                    stopShimmer()
                    if (projects.isEmpty()) {
                        setupUiState(UiState.EMPTY)
                    } else {
                        binding.recyclerView.adapter =
                            ProjectsAdapter(requireContext(), projects as ArrayList)
                        setupUiState(UiState.SUCCESS)
                    }
                }
            } else {
                setupUiState(UiState.ERROR)
            }
        }
    }

    private fun setupUiState(state: UiState) {
        binding.projectsLoadingLayout.root.isVisible = (state == UiState.LOADING)
        binding.error404Layout.root.isVisible = (state == UiState.ERROR)
        binding.emptyProjectsLayout.root.isVisible = (state == UiState.EMPTY)
        binding.recyclerViewLayout.isVisible = (state == UiState.SUCCESS)
    }

    private fun stopShimmer() {
        binding.projectsLoadingLayout.projectsShimmer.stopShimmer()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}