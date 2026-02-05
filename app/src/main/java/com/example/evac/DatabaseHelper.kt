package com.example.evac

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper


class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "LoginDetails.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase){
        val createTable = "CREATE TABLE LoginDetails (id INTEGER PRIMARY KEY AUTOINCREMENT, firstName TEXT, lastName TEXT, contactNumber TEXT, email TEXT, password TEXT, addressLine1 TEXT, addressLine2 TEXT)"
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS LoginDetails")
        onCreate(db)
    }

    fun addUser(acctDetails: UserAccount) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("firstName", acctDetails.firstName)
            put("lastName", acctDetails.lastName)
            put("contactNumber", acctDetails.contactNumber)
            put("email", acctDetails.email)
            put("password", acctDetails.password)
            put("addressLine1", acctDetails.addressLine1)
            put("addressLine2", acctDetails.addressLine2)
        }
        db.insert("LoginDetails", null, values)
        db.close()
    }

    fun checkUser(email: String, password: String): UserAccount? {
        val db = this.readableDatabase
        val cursor = db.query(
            "LoginDetails", null, "email = ? AND password = ?", arrayOf(email, password), null, null, null)
        
        var user: UserAccount? = null
        if (cursor != null && cursor.moveToFirst()) {
            user = UserAccount(
                firstName = cursor.getString(cursor.getColumnIndexOrThrow("firstName")),
                lastName = cursor.getString(cursor.getColumnIndexOrThrow("lastName")),
                contactNumber = cursor.getString(cursor.getColumnIndexOrThrow("contactNumber")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                password = cursor.getString(cursor.getColumnIndexOrThrow("password")),
                addressLine1 = cursor.getString(cursor.getColumnIndexOrThrow("addressLine1")),
                addressLine2 = cursor.getString(cursor.getColumnIndexOrThrow("addressLine2"))
            )
        }
        cursor?.close()
        db.close()
        return user
    }
}


