package com.example.grademanager

import android.database.sqlite.SQLiteConstraintException
import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import com.example.grademanager.data.database.AppDatabase
import com.example.grademanager.data.database.DatabaseProvider
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class UserMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test fun addsUsersTableAndKeepsExistingRecords() {
        val name = "user-migration-test"
        helper.createDatabase(name, 4).apply {
            execSQL("INSERT INTO students VALUES (7, 'S7', 'Alex', 'M', '6A', 'Active')")
            close()
        }
        helper.runMigrationsAndValidate(name, 5, true, DatabaseProvider.MIGRATION_4_5).use { db ->
            db.query("SELECT studentCode FROM students WHERE studentId = 7").use {
                assertTrue(it.moveToFirst())
                assertEquals("S7", it.getString(0))
            }
            // No default account may be created by the upgrade.
            db.query("SELECT COUNT(*) FROM users").use {
                assertTrue(it.moveToFirst())
                assertEquals(0, it.getInt(0))
            }
            val insert = "INSERT INTO users (username, role, passwordHash, salt, iterations, algorithm) " +
                    "VALUES ('head', 'ADMIN', 'h', 's', 1, 'a')"
            db.execSQL(insert)
            assertThrows(SQLiteConstraintException::class.java) { db.execSQL(insert) }
        }
    }
}
