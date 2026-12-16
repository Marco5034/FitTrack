package com.example.fittrack.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.fittrack.data.local.database.FitTrackDatabase
import com.example.fittrack.data.local.database.dao.CalendarioDao
import com.example.fittrack.data.local.database.dao.EjercicioDao
import com.example.fittrack.data.local.database.dao.PesoCorporalDao
import com.example.fittrack.data.local.database.dao.PlanificacionDao
import com.example.fittrack.data.local.database.dao.RutinaDao
import com.example.fittrack.data.local.database.dao.SesionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        ejercicioDaoProvider: Provider<EjercicioDao>
    ): FitTrackDatabase {
        return Room.databaseBuilder(
            context,
            FitTrackDatabase::class.java,
            "fittrack_database.db"
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        runCatching {
                            ejercicioDaoProvider.get().insertEjerciciosIfAbsent(FitTrackDatabase.getInitialExercises())
                        }
                    }
                }

                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    CoroutineScope(Dispatchers.IO).launch {
                        runCatching {
                            val dao = ejercicioDaoProvider.get()
                            if (dao.countEjercicios() == 0) {
                                dao.insertEjerciciosIfAbsent(FitTrackDatabase.getInitialExercises())
                            }
                        }
                    }
                }
            })
            .fallbackToDestructiveMigration(false)
            .build()
    }

    @Provides
    fun provideEjercicioDao(db: FitTrackDatabase): EjercicioDao = db.ejercicioDao()

    @Provides
    fun provideRutinaDao(db: FitTrackDatabase): RutinaDao = db.rutinaDao()

    @Provides
    fun provideSesionDao(db: FitTrackDatabase): SesionDao = db.sesionDao()

    @Provides
    fun providePlanificacionDao(db: FitTrackDatabase): PlanificacionDao = db.planificacionDao()

    @Provides
    fun providePesoCorporalDao(db: FitTrackDatabase): PesoCorporalDao = db.pesoCorporalDao()

    @Provides
    fun provideCalendarioDao(db: FitTrackDatabase): CalendarioDao = db.calendarioDao()
}
