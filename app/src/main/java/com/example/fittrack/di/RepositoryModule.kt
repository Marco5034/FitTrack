package com.example.fittrack.di

import com.example.fittrack.data.local.database.dao.EjercicioDao
import com.example.fittrack.data.local.database.dao.PesoCorporalDao
import com.example.fittrack.data.local.database.dao.PlanificacionDao
import com.example.fittrack.data.local.database.dao.RutinaDao
import com.example.fittrack.data.local.database.dao.SesionDao
import com.example.fittrack.data.repository.EjercicioRepositoryImpl
import com.example.fittrack.data.repository.PlanificacionRepositoryImpl
import com.example.fittrack.data.repository.RegistroPesoCorporalRepositoryImpl
import com.example.fittrack.data.repository.RutinaRepositoryImpl
import com.example.fittrack.data.repository.SesionEntrenamientoRepositoryImpl
import com.example.fittrack.domain.repository.EjercicioRepository
import com.example.fittrack.domain.repository.PlanificacionRepository
import com.example.fittrack.domain.repository.RegistroPesoCorporalRepository
import com.example.fittrack.domain.repository.RutinaRepository
import com.example.fittrack.domain.repository.SesionEntrenamientoRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideEjercicioRepository(dao: EjercicioDao): EjercicioRepository {
        return EjercicioRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun provideRutinaRepository(
        rutinaDao: RutinaDao,
        ejercicioDao: EjercicioDao
    ): RutinaRepository {
        return RutinaRepositoryImpl(rutinaDao, ejercicioDao)
    }

    @Provides
    @Singleton
    fun provideSesionRepository(dao: SesionDao): SesionEntrenamientoRepository {
        return SesionEntrenamientoRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun providePlanificacionRepository(dao: PlanificacionDao): PlanificacionRepository {
        return PlanificacionRepositoryImpl(dao)
    }

    @Provides
    @Singleton
    fun providePesoCorporalRepository(dao: PesoCorporalDao): RegistroPesoCorporalRepository {
        return RegistroPesoCorporalRepositoryImpl(dao)
    }
}
