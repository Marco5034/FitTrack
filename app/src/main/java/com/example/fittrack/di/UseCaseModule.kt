package com.example.fittrack.di

import com.example.fittrack.domain.repository.RutinaRepository
import com.example.fittrack.domain.repository.SesionEntrenamientoRepository
import com.example.fittrack.domain.usecase.analytics.Calcular1RMEstimadoUseCase
import com.example.fittrack.domain.usecase.analytics.CalcularVolumenTotalSesionUseCase
import com.example.fittrack.domain.usecase.plan.BuildCoachContextUseCase
import com.example.fittrack.domain.usecase.plan.CalcularObjetivoSemanalEjercicioUseCase
import com.example.fittrack.domain.usecase.plan.CalcularProgresionSiguienteSemanaUseCase
import com.example.fittrack.domain.usecase.routine.CrearRutinaUseCase
import com.example.fittrack.domain.usecase.workout.CancelarSesionUseCase
import com.example.fittrack.domain.usecase.workout.FinalizarSesionUseCase
import com.example.fittrack.domain.usecase.workout.IniciarSesionEntrenamientoUseCase
import com.example.fittrack.domain.usecase.workout.RegistrarSerieUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideIniciarSesionEntrenamientoUseCase(
        rutinaRepository: RutinaRepository,
        sesionRepository: SesionEntrenamientoRepository
    ): IniciarSesionEntrenamientoUseCase {
        return IniciarSesionEntrenamientoUseCase(rutinaRepository, sesionRepository)
    }

    @Provides
    fun provideRegistrarSerieUseCase(
        sesionRepository: SesionEntrenamientoRepository
    ): RegistrarSerieUseCase {
        return RegistrarSerieUseCase(sesionRepository)
    }

    @Provides
    fun provideFinalizarSesionUseCase(
        sesionRepository: SesionEntrenamientoRepository
    ): FinalizarSesionUseCase {
        return FinalizarSesionUseCase(sesionRepository)
    }

    @Provides
    fun provideCancelarSesionUseCase(
        sesionRepository: SesionEntrenamientoRepository
    ): CancelarSesionUseCase {
        return CancelarSesionUseCase(sesionRepository)
    }

    @Provides
    fun provideCrearRutinaUseCase(
        rutinaRepository: RutinaRepository
    ): CrearRutinaUseCase {
        return CrearRutinaUseCase(rutinaRepository)
    }

    @Provides
    fun provideCalcular1RMEstimadoUseCase(): Calcular1RMEstimadoUseCase {
        return Calcular1RMEstimadoUseCase()
    }

    @Provides
    fun provideCalcularVolumenTotalSesionUseCase(): CalcularVolumenTotalSesionUseCase {
        return CalcularVolumenTotalSesionUseCase()
    }

    @Provides
    fun provideCalcularProgresionSiguienteSemanaUseCase(): CalcularProgresionSiguienteSemanaUseCase {
        return CalcularProgresionSiguienteSemanaUseCase()
    }

    @Provides
    fun provideCalcularObjetivoSemanalEjercicioUseCase(): CalcularObjetivoSemanalEjercicioUseCase {
        return CalcularObjetivoSemanalEjercicioUseCase()
    }

    @Provides
    fun provideBuildCoachContextUseCase(
        calcularObjetivoSemanalEjercicioUseCase: CalcularObjetivoSemanalEjercicioUseCase
    ): BuildCoachContextUseCase {
        return BuildCoachContextUseCase(calcularObjetivoSemanalEjercicioUseCase)
    }
}
