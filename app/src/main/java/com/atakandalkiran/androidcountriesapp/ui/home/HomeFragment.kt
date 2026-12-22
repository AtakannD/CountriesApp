package com.atakandalkiran.androidcountriesapp.ui.home

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.*
import androidx.navigation.fragment.findNavController
import com.atakandalkiran.androidcountriesapp.R
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.databinding.FragmentHomeBinding
import com.atakandalkiran.androidcountriesapp.ui.common.CountriesOnClickListener
import com.atakandalkiran.androidcountriesapp.ui.common.CountriesRecyclerViewAdapter
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment(), CountriesOnClickListener {

    private lateinit var viewModel: HomeViewModel
    private lateinit var adapter: CountriesRecyclerViewAdapter

    /** Set when another continent is picked, so its list starts at the top. */
    private var scrollToTopOnNextList = false

    private var _binding: FragmentHomeBinding? = null
    val binding: FragmentHomeBinding
        get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DataBindingUtil.inflate(
            inflater, R.layout.fragment_home, container, false
        )

        binding.lifecycleOwner = viewLifecycleOwner

        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        binding.viewModel = viewModel

        adapter = CountriesRecyclerViewAdapter(this)

        binding.recyclerView.adapter = adapter

        setupObservers()

        setupChips()

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        viewModel.refreshCountries()
    }

    override fun onCurrentChanged() {
        if (scrollToTopOnNextList) {
            binding.recyclerView.scrollToPosition(0)
            scrollToTopOnNextList = false
        }
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect(::render)
            }
        }
    }

    private fun render(state: HomeUiState) {
        adapter.submitList(state.countries)
        binding.loadingStatus.isVisible = state.refreshStatus == RefreshStatus.LOADING
        binding.connectionErrorGroup.isVisible = state.refreshStatus == RefreshStatus.FAILED
        binding.connectionSuccessGroup.isVisible = state.refreshStatus != RefreshStatus.FAILED
    }

    private fun setupChips() {
        binding.containerChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val selectedChipId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            group.findViewById<Chip>(selectedChipId)?.let {
                val continent = it.text.toString()
                // Also called when the chips are restored, without a new selection.
                if (continent != viewModel.uiState.value.selectedContinent) {
                    scrollToTopOnNextList = true
                }
                viewModel.selectContinent(continent)
            }
        }
    }

    override fun onItemClick(view: View, countryInfos: CountryInfos) {
        this.findNavController()
            .navigate(HomeFragmentDirections.actionHomeFragmentToDetailFragment(countryInfos))
    }

    override fun onSaveButtonClickListener(countryInfos: CountryInfos) {
        viewModel.setSaved(countryInfos, true)
    }

    override fun onClearButtonClickListener(countryInfos: CountryInfos) {
        viewModel.setSaved(countryInfos, false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
