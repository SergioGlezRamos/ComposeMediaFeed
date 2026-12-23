package com.composemediafeed.feature.inbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.CreatorRepository
import com.composemediafeed.core.data.NotificationRepository
import com.composemediafeed.core.model.Creator
import com.composemediafeed.core.model.Notification
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class InboxViewModel @Inject constructor(
    notifications: NotificationRepository,
    private val creators: CreatorRepository,
) : ViewModel() {
    /** Avisos del más reciente al más antiguo, o `null` mientras se cargan. */
    val notifications: StateFlow<List<Notification>?> = notifications.notifications()
        .map { list -> list.sortedByDescending { it.createdAt } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun followBack(creator: Creator) {
        viewModelScope.launch { creators.setFollowed(creator.id, true) }
    }
}
