package chess.openings.data.local

import chess.openings.data.Opening
import chess.openings.data.OpeningCatalog
import chess.openings.data.OpeningProgress
import chess.openings.data.OpeningRepository
import chess.openings.data.PracticeResult
import chess.openings.data.toProgressByOpening
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Serves the catalog immediately and folds in the openings.json asset as soon as the
 * background parse finishes, so the list can render before all 1,500 lines are ready.
 */
class RoomOpeningRepository(
    private val dao: PracticeResultDao,
    private val scope: CoroutineScope,
    catalog: List<Opening> = OpeningCatalog.OPENINGS,
    private val extraOpeningsLoader: (suspend () -> List<Opening>)? = null,
) : OpeningRepository {
    private val allOpenings = MutableStateFlow(catalog)
    private val loading = MutableStateFlow(extraOpeningsLoader != null)

    override val progress: StateFlow<Map<String, OpeningProgress>> = dao.observeAll()
        .map { rows -> rows.map { it.toPracticeResult() }.toProgressByOpening() }
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    override val openings: StateFlow<List<Opening>> = allOpenings.asStateFlow()

    override val isLoadingOpenings: StateFlow<Boolean> = loading.asStateFlow()

    init {
        val loader = extraOpeningsLoader
        if (loader != null) {
            scope.launch {
                val extra = runCatching { loader() }.getOrDefault(emptyList())
                allOpenings.value = catalog + extra
                loading.value = false
            }
        }
    }

    override fun getOpenings(): List<Opening> = allOpenings.value

    override fun getOpening(id: String): Opening? = allOpenings.value.firstOrNull { it.id == id }

    override suspend fun recordResult(result: PracticeResult) {
        scope.launch { dao.insert(PracticeResultEntity.from(result)) }.join()
    }
}