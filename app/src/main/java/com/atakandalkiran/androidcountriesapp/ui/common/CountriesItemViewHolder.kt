package com.atakandalkiran.androidcountriesapp.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.databinding.CountryInfosItemLayoutBinding

class CountriesItemViewHolder(
    private val binding: CountryInfosItemLayoutBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(
        clickListener: CountriesOnClickListener,
        countryInfos: CountryInfos
    ) {
        binding.country = countryInfos
        binding.clickListener = clickListener
        // The buttons switch once the change comes back from Room as a new list.
        binding.savedButton.setOnClickListener {
            clickListener.onSaveButtonClickListener(countryInfos)
        }
        binding.clearButton.setOnClickListener {
            clickListener.onClearButtonClickListener(countryInfos)
        }
        binding.executePendingBindings()
    }

    companion object {
        fun from(parent: ViewGroup): CountriesItemViewHolder {
            val layoutInflater = LayoutInflater.from(parent.context)
            val binding = CountryInfosItemLayoutBinding.inflate(layoutInflater, parent, false)
            return CountriesItemViewHolder(binding)
        }
    }
}