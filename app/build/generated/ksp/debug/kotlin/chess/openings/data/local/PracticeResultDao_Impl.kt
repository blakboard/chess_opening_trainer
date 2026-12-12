package chess.openings.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class PracticeResultDao_Impl(
  __db: RoomDatabase,
) : PracticeResultDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPracticeResultEntity: EntityInsertAdapter<PracticeResultEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfPracticeResultEntity = object : EntityInsertAdapter<PracticeResultEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `practice_results` (`id`,`openingId`,`lineName`,`mistakes`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PracticeResultEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.openingId)
        statement.bindText(3, entity.lineName)
        statement.bindLong(4, entity.mistakes.toLong())
      }
    }
  }

  public override suspend fun insert(result: PracticeResultEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfPracticeResultEntity.insert(_connection, result)
  }

  public override fun observeAll(): Flow<List<PracticeResultEntity>> {
    val _sql: String = "SELECT * FROM practice_results ORDER BY id"
    return createFlow(__db, false, arrayOf("practice_results")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfOpeningId: Int = getColumnIndexOrThrow(_stmt, "openingId")
        val _columnIndexOfLineName: Int = getColumnIndexOrThrow(_stmt, "lineName")
        val _columnIndexOfMistakes: Int = getColumnIndexOrThrow(_stmt, "mistakes")
        val _result: MutableList<PracticeResultEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PracticeResultEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOpeningId: String
          _tmpOpeningId = _stmt.getText(_columnIndexOfOpeningId)
          val _tmpLineName: String
          _tmpLineName = _stmt.getText(_columnIndexOfLineName)
          val _tmpMistakes: Int
          _tmpMistakes = _stmt.getLong(_columnIndexOfMistakes).toInt()
          _item = PracticeResultEntity(_tmpId,_tmpOpeningId,_tmpLineName,_tmpMistakes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
