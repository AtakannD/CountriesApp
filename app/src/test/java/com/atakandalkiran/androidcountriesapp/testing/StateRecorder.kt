package com.atakandalkiran.androidcountriesapp.testing

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent

/** Subscribes like a visible screen would, and collects every value. */
@OptIn(ExperimentalCoroutinesApi::class)
fun <T> TestScope.record(flow: Flow<T>): List<T> {
    val values = mutableListOf<T>()
    backgroundScope.launch { flow.collect { values += it } }
    runCurrent()
    return values
}
