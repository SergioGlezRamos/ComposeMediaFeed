package com.composemediafeed.feature.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.composemediafeed.core.data.CreatorRepository
import com.composemediafeed.core.model.Creator
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.Normalizer
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [creators] es `null` mientras se cargan. */
data class FriendsUiState(val query: String = "", val creators: List<Creator>? = null)

@HiltViewModel
class FriendsViewModel @Inject constructor(private val repository: CreatorRepository) : ViewModel() {
    private val query = MutableStateFlow("")

    val state: StateFlow<FriendsUiState> = combine(query, repository.others()) { text, creators ->
        FriendsUiState(text, creators.filter { it.matches(text) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FriendsUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun setFollowed(creator: Creator, followed: Boolean) {
        viewModelScope.launch { repository.setFollowed(creator.id, followed) }
    }
}

private val Diacritics = Regex("\\p{Mn}+")

private fun String.normalized() =
    Normalizer.normalize(trim(), Normalizer.Form.NFD).replace(Diacritics, "").lowercase()

/** Busca en el nombre y el usuario sin distinguir mayúsculas ni tildes. */
internal fun Creator.matches(query: String): Boolean {
    val text = query.normalized()
    return text in displayName.normalized() || text in handle.normalized()
}
