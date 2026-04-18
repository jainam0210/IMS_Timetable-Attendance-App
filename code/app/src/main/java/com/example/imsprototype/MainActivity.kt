package com.example.imsprototype

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.lifecycle.ViewModelProvider
import com.example.imsprototype.data.AppDatabase
import com.example.imsprototype.data.ImsRepository
import com.example.imsprototype.ui.ImsApp
import com.example.imsprototype.ui.MainViewModel
import com.example.imsprototype.ui.MainViewModelFactory
import com.example.imsprototype.ui.theme.AcademicAtelierTheme

/** Entry-point Activity that initialises the Room database, repository, and ViewModel, then hosts [ImsApp]. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(this)
        val repository = ImsRepository(db.attendanceDao(), db.timetableDao())
        val viewModel = ViewModelProvider(this, MainViewModelFactory(repository))[MainViewModel::class.java]

        setContent {
            AcademicAtelierTheme {
                Surface {
                    ImsApp(viewModel)
                }
            }
        }
    }
}
