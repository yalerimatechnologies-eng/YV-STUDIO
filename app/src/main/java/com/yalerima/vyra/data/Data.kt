package com.yalerima.vyra.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long,
    val clipsJson: String = "[]"
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun get(id: Long): ProjectEntity?

    @Insert suspend fun insert(p: ProjectEntity): Long
    @Update suspend fun update(p: ProjectEntity)
    @Delete suspend fun delete(p: ProjectEntity)
}

@Database(entities = [ProjectEntity::class], version = 1, exportSchema = false)
abstract class YVDatabase : RoomDatabase() {
    abstract fun projects(): ProjectDao
}

class ProjectRepository(private val dao: ProjectDao) {
    val projects: Flow<List<ProjectEntity>> = dao.observeAll()

    suspend fun create(): Long {
        val now = System.currentTimeMillis()
        val label = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(now))
        return dao.insert(ProjectEntity(name = "Project $label", createdAt = now, updatedAt = now))
    }
    suspend fun get(id: Long) = dao.get(id)
    suspend fun save(p: ProjectEntity) = dao.update(p)
    suspend fun duplicate(p: ProjectEntity) {
        val now = System.currentTimeMillis()
        dao.insert(p.copy(id = 0, name = p.name + " (copy)", createdAt = now, updatedAt = now))
    }
    suspend fun delete(p: ProjectEntity) = dao.delete(p)
}

data class Clip(
    val uri: String,
    val name: String,
    val durationMs: Long,
    val startMs: Long,
    val endMs: Long
) {
    val lengthMs: Long get() = endMs - startMs
}

object ClipCodec {
    fun encode(clips: List<Clip>): String {
        val arr = JSONArray()
        clips.forEach {
            arr.put(JSONObject().put("uri", it.uri).put("name", it.name)
                .put("duration", it.durationMs).put("start", it.startMs).put("end", it.endMs))
        }
        return arr.toString()
    }
    fun decode(json: String): List<Clip> = runCatching {
        val arr = JSONArray(json)
        (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            Clip(o.getString("uri"), o.getString("name"), o.getLong("duration"), o.getLong("start"), o.getLong("end"))
        }
    }.getOrDefault(emptyList())
}
