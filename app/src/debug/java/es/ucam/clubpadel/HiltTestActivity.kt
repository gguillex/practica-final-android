package es.ucam.clubpadel

import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Actividad vacía para los tests instrumentados (solo existe en debug).
 *
 * `createComposeRule()` usa una `ComponentActivity` normal, en la que `hiltViewModel()` no
 * funciona porque Hilt no la conoce. Los tests usan `createAndroidComposeRule<HiltTestActivity>()`:
 * al ser `@AndroidEntryPoint`, las pantallas pueden pedir sus ViewModels a Hilt.
 */
@AndroidEntryPoint
class HiltTestActivity : ComponentActivity()
