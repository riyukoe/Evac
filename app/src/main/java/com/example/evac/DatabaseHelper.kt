package com.example.evac

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "LoginDetails.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase){
        val createTable = "CREATE TABLE LoginDetails (id INTEGER PRIMARY KEY AUTOINCREMENT, firstName TEXT, lastName TEXT, contactNumber TEXT, email TEXT, addressLine1 TEXT, addressLine2 TEXT)"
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
            put("addressLine1", acctDetails.addressLine1)
            put("addressLine2", acctDetails.addressLine2)
        }
        db.insert("LoginDetails", null, values)
        db.close()
    }
}

