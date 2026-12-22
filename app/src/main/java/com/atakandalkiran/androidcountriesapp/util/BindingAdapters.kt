package com.atakandalkiran.androidcountriesapp.util

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.bumptech.glide.Glide

@BindingAdapter("imageUrl")
fun bindImage(imageView: ImageView, countryInfos: CountryInfos?) {
    val url = countryInfos?.flagPng
    Glide.with(imageView.context)
        .load(url)
        .into(imageView)
}