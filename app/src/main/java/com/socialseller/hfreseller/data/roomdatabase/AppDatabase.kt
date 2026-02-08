package com.socialseller.hfreseller.data.roomdatabase

import androidx.room.Database
import androidx.room.RoomDatabase
import com.socialseller.hfreseller.data.roomdatabase.dao.CartDao
import com.socialseller.hfreseller.data.roomdatabase.entity.CartItems


@Database(entities = [CartItems::class], version = 1)
abstract class  AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
}