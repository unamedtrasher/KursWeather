package ru.kurs.atmosfera

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import ru.kurs.atmosfera.databinding.ActivityMainBinding
import ru.kurs.atmosfera.ui.WeatherViewModel

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var nav: NavController
    val weather by lazy {
        val factory = viewModelFactory {
            initializer { WeatherViewModel((application as AtmosferaApp).container.weather) }
        }
        ViewModelProvider(this, factory)[WeatherViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
        nav = (supportFragmentManager.findFragmentById(R.id.host) as NavHostFragment).navController
        binding.bottom.setupWithNavController(nav)
        binding.bottom.setOnItemReselectedListener {
            if (it.itemId == R.id.weather) nav.popBackStack(R.id.overview, false)
        }
    }

    fun showWeather() {
        binding.bottom.selectedItemId = R.id.weather
        if (nav.currentDestination?.id == R.id.details) nav.popBackStack()
    }
}
