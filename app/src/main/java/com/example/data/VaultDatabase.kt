package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "vault_items")
data class VaultItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // ACCOUNTS, PASSWORDS, CONTACTS, WEBSITES, NOTES, BUSINESS, STUDY
    val usernameOrEmail: String = "",
    val password: String = "",
    val phoneNumber: String = "",
    val recoveryEmail: String = "",
    val websiteUrl: String = "",
    val notes: String = "",
    val isFavorite: Boolean = false,
    val category: String = "Others",
    val lastUpdated: Long = System.currentTimeMillis()
)

@Dao
interface VaultItemDao {
    @Query("SELECT * FROM vault_items ORDER BY lastUpdated DESC")
    fun getAllItems(): Flow<List<VaultItem>>

    @Query("SELECT * FROM vault_items WHERE id = :id")
    suspend fun getItemById(id: Int): VaultItem?

    @Query("SELECT * FROM vault_items WHERE type = :type ORDER BY lastUpdated DESC")
    fun getItemsByType(type: String): Flow<List<VaultItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: VaultItem)

    @Update
    suspend fun updateItem(item: VaultItem)

    @Query("DELETE FROM vault_items WHERE id = :id")
    suspend fun deleteItemById(id: Int)

    @Query("UPDATE vault_items SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Int, isFavorite: Boolean)
}

@Database(entities = [VaultItem::class], version = 2, exportSchema = false)
abstract class VaultDatabase : RoomDatabase() {
    abstract fun vaultItemDao(): VaultItemDao

    companion object {
        @Volatile
        private var INSTANCE: VaultDatabase? = null

        fun getDatabase(context: Context): VaultDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VaultDatabase::class.java,
                    "personal_digital_vault_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class VaultRepository(private val vaultItemDao: VaultItemDao) {
    val allItems: Flow<List<VaultItem>> = vaultItemDao.getAllItems()

    suspend fun getItemById(id: Int): VaultItem? {
        return vaultItemDao.getItemById(id)
    }

    fun getItemsByType(type: String): Flow<List<VaultItem>> {
        return vaultItemDao.getItemsByType(type)
    }

    suspend fun insert(item: VaultItem) {
        vaultItemDao.insertItem(item)
    }

    suspend fun update(item: VaultItem) {
        vaultItemDao.updateItem(item)
    }

    suspend fun deleteById(id: Int) {
        vaultItemDao.deleteItemById(id)
    }

    suspend fun toggleFavorite(id: Int, isFavorite: Boolean) {
        vaultItemDao.toggleFavorite(id, isFavorite)
    }
}
