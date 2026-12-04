package com.aelokia.music.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aelokia.music.data.local.ProfileImagePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ProfileImageViewModel @Inject constructor(
    private val preferences: ProfileImagePreferences,
) : ViewModel() {
    val image = preferences.image

    fun setImage(uri: String?) {
        viewModelScope.launch {
            withContext(NonCancellable) { preferences.setImage(uri) }
        }
    }
}
