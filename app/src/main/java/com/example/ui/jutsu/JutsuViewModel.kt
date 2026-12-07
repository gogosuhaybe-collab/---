package com.example.ui.jutsu

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ShinobiProgressRepository
import com.example.model.HandSeal
import com.example.model.JutsuCatalog
import com.example.model.JutsuElement
import com.example.model.JutsuMove
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JutsuUiState(
    val selectedElement: JutsuElement = JutsuElement.ALL,
    val searchQuery: String = "",
    val selectedSealPreview: HandSeal? = HandSeal.TORA,
    val activeJutsu: JutsuMove? = null,
    val practiceStepIndex: Int = 0,
    val practiceCompleted: Boolean = false,
    val practiceMistakeCount: Int = 0,
    val lastMistakeSeal: HandSeal? = null,
    val masteredJutsuIds: Set<String> = emptySet(),
    val filteredMoves: List<JutsuMove> = JutsuCatalog.allMoves,
)

class JutsuViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ShinobiProgressRepository(application)
    private val localState = MutableStateFlow(JutsuUiState())

    val uiState: StateFlow<JutsuUiState> = combine(
        localState,
        repository.masteredJutsuIds,
    ) { state, mastered ->
        val filtered = JutsuCatalog.allMoves.filter { move ->
            val matchesElement = state.selectedElement == JutsuElement.ALL || move.element == state.selectedElement
            val q = state.searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                move.nameAr.contains(q, ignoreCase = true) ||
                move.nameJp.contains(q, ignoreCase = true) ||
                move.userAr.contains(q, ignoreCase = true)
            matchesElement && matchesQuery
        }
        state.copy(
            masteredJutsuIds = mastered,
            filteredMoves = filtered,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = JutsuUiState(),
    )

    fun selectElement(element: JutsuElement) {
        localState.update { it.copy(selectedElement = element) }
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun previewSeal(seal: HandSeal) {
        localState.update { it.copy(selectedSealPreview = seal) }
    }

    fun openJutsu(move: JutsuMove) {
        localState.update {
            it.copy(
                activeJutsu = move,
                practiceStepIndex = 0,
                practiceCompleted = false,
                practiceMistakeCount = 0,
                lastMistakeSeal = null,
            )
        }
    }

    fun closeJutsu() {
        localState.update { it.copy(activeJutsu = null) }
    }

    fun resetPractice() {
        localState.update {
            it.copy(
                practiceStepIndex = 0,
                practiceCompleted = false,
                practiceMistakeCount = 0,
                lastMistakeSeal = null,
            )
        }
    }

    fun onPracticeSealTapped(seal: HandSeal) {
        val current = localState.value
        val jutsu = current.activeJutsu ?: return
        if (current.practiceCompleted) return

        val expected = jutsu.seals.getOrNull(current.practiceStepIndex) ?: return
        if (seal == expected) {
            val nextIdx = current.practiceStepIndex + 1
            if (nextIdx >= jutsu.seals.size) {
                localState.update {
                    it.copy(
                        practiceStepIndex = nextIdx,
                        practiceCompleted = true,
                        lastMistakeSeal = null,
                    )
                }
                viewModelScope.launch {
                    repository.markJutsuMastered(jutsu.id)
                }
            } else {
                localState.update {
                    it.copy(
                        practiceStepIndex = nextIdx,
                        lastMistakeSeal = null,
                    )
                }
            }
        } else {
            localState.update {
                it.copy(
                    practiceMistakeCount = it.practiceMistakeCount + 1,
                    lastMistakeSeal = seal,
                )
            }
        }
    }
}
