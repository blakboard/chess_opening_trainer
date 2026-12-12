package chess.openings.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class OpeningDatabase_Impl : OpeningDatabase() {
  private val _practiceResultDao: Lazy<PracticeResultDao> = lazy {
    PracticeResultDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "ac13ad4c5cc0887f9424f7d3ddf0b983", "73ebbdf63fd9d0e8648e930da6b317d2") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `practice_results` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `openingId` TEXT NOT NULL, `lineName` TEXT NOT NULL, `mistakes` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'ac13ad4c5cc0887f9424f7d3ddf0b983')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `practice_results`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsPracticeResults: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPracticeResults.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPracticeResults.put("openingId", TableInfo.Column("openingId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPracticeResults.put("lineName", TableInfo.Column("lineName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPracticeResults.put("mistakes", TableInfo.Column("mistakes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPracticeResults: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPracticeResults: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPracticeResults: TableInfo = TableInfo("practice_results", _columnsPracticeResults, _foreignKeysPracticeResults, _indicesPracticeResults)
        val _existingPracticeResults: TableInfo = read(connection, "practice_results")
        if (!_infoPracticeResults.equals(_existingPracticeResults)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |practice_results(chess.openings.data.local.PracticeResultEntity).
              | Expected:
              |""".trimMargin() + _infoPracticeResults + """
              |
              | Found:
              |""".trimMargin() + _existingPracticeResults)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "practice_results")
  }

  public override fun clearAllTables() {
    super.performClear(false, "practice_results")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(PracticeResultDao::class, PracticeResultDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun practiceResultDao(): PracticeResultDao = _practiceResultDao.value
}
