package uy.edu.fing.tse.hcenapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de Hilt para la aplicación HCEN.
 * Hilt inicializa los componentes de inyección aquí antes de cualquier Activity.
 */
@HiltAndroidApp
class HcenApp : Application()
