package com.peerless.hisabeunnoti

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "hisab_e_unnoti.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE accounts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                phone TEXT,
                is_paused INTEGER DEFAULT 0
            )
        """)
        db.execSQL("""
            CREATE TABLE transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                account_id INTEGER NOT NULL,
                gave REAL DEFAULT 0,
                got REAL DEFAULT 0,
                date TEXT,
                time TEXT,
                note TEXT,
                FOREIGN KEY(account_id) REFERENCES accounts(id) ON DELETE CASCADE
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS transactions")
        db.execSQL("DROP TABLE IF EXISTS accounts")
        onCreate(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        db.execSQL("PRAGMA foreign_keys=ON")
    }

    fun addAccount(name: String, phone: String): Long {
        val cv = ContentValues().apply {
            put("name", name)
            put("phone", phone)
            put("is_paused", 0)
        }
        return writableDatabase.insert("accounts", null, cv)
    }

    fun updateAccount(id: Long, name: String, phone: String) {
        val cv = ContentValues().apply {
            put("name", name)
            put("phone", phone)
        }
        writableDatabase.update("accounts", cv, "id=?", arrayOf(id.toString()))
    }

    fun togglePauseAccount(id: Long, paused: Boolean) {
        val cv = ContentValues().apply { put("is_paused", if (paused) 1 else 0) }
        writableDatabase.update("accounts", cv, "id=?", arrayOf(id.toString()))
    }

    fun deleteAccount(id: Long) {
        writableDatabase.delete("accounts", "id=?", arrayOf(id.toString()))
    }

    fun addTransaction(accountId: Long, gave: Double, got: Double, date: String, time: String, note: String) {
        val cv = ContentValues().apply {
            put("account_id", accountId)
            put("gave", gave)
            put("got", got)
            put("date", date)
            put("time", time)
            put("note", note)
        }
        writableDatabase.insert("transactions", null, cv)
    }

    fun updateTransaction(id: Long, gave: Double, got: Double, date: String, time: String, note: String) {
        val cv = ContentValues().apply {
            put("gave", gave)
            put("got", got)
            put("date", date)
            put("time", time)
            put("note", note)
        }
        writableDatabase.update("transactions", cv, "id=?", arrayOf(id.toString()))
    }

    fun deleteTransaction(id: Long) {
        writableDatabase.delete("transactions", "id=?", arrayOf(id.toString()))
    }

    fun getAllAccounts(query: String = ""): List<Account> {
        val list = mutableListOf<Account>()
        val sql = """
            SELECT a.id, a.name, a.phone, a.is_paused,
                   IFNULL(SUM(t.gave), 0) as sum_gave,
                   IFNULL(SUM(t.got), 0) as sum_got
            FROM accounts a
            LEFT JOIN transactions t ON a.id = t.account_id
            WHERE a.name LIKE ? OR a.phone LIKE ?
            GROUP BY a.id
            ORDER BY a.id DESC
        """
        val cursor = readableDatabase.rawQuery(sql, arrayOf("%$query%", "%$query%"))
        while (cursor.moveToNext()) {
            list.add(
                Account(
                    cursor.getLong(0),
                    cursor.getString(1),
                    cursor.getString(2) ?: "",
                    cursor.getInt(3) == 1,
                    cursor.getDouble(4),
                    cursor.getDouble(5)
                )
            )
        }
        cursor.close()
        return list
    }

    fun getAccountById(id: Long): Account? {
        val sql = """
            SELECT a.id, a.name, a.phone, a.is_paused,
                   IFNULL(SUM(t.gave), 0), IFNULL(SUM(t.got), 0)
            FROM accounts a
            LEFT JOIN transactions t ON a.id = t.account_id
            WHERE a.id = ?
            GROUP BY a.id
        """
        val c = readableDatabase.rawQuery(sql, arrayOf(id.toString()))
        val acc = if (c.moveToFirst()) {
            Account(c.getLong(0), c.getString(1), c.getString(2) ?: "", c.getInt(3) == 1, c.getDouble(4), c.getDouble(5))
        } else null
        c.close()
        return acc
    }

    fun getTransactions(accountId: Long): List<Transaction> {
        val list = mutableListOf<Transaction>()
        val c = readableDatabase.rawQuery(
            "SELECT id, account_id, gave, got, date, time, note FROM transactions WHERE account_id=? ORDER BY id DESC",
            arrayOf(accountId.toString())
        )
        while (c.moveToNext()) {
            list.add(Transaction(c.getLong(0), c.getLong(1), c.getDouble(2), c.getDouble(3), c.getString(4), c.getString(5), c.getString(6) ?: ""))
        }
        c.close()
        return list
    }
}
