package chess.openings

import android.content.Context
import chess.openings.data.AppLanguage
import chess.openings.data.OpeningCatalog
import chess.openings.data.OpeningJsonCatalog
import chess.openings.data.OpeningRepository
import chess.openings.data.local.OpeningDatabase
import chess.openings.data.local.RoomOpeningRepository
import chess.openings.ui.sound.SoundPlayer
import chess.openings.ui.sound.SoundPoolPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.withContext

object AppContainer {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var repository: OpeningRepository
        private set

    lateinit var sounds: SoundPlayer
        private set

    fun init(context: Context) {
        val appContext = context.applicationContext
        sounds = SoundPoolPlayer(appContext)
        val database = OpeningDatabase.create(appContext)
        repository = RoomOpeningRepository(
            dao = database.practiceResultDao(),
            scope = applicationScope,
            catalog = OpeningCatalog.localized(AppLanguage.isChinese(appContext)),
            extraOpeningsLoader = {
                withContext(Dispatchers.IO) { OpeningJsonCatalog.load(appContext) }
            },
        )
    }
}