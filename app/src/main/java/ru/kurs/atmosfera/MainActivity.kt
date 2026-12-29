package ru.kurs.atmosfera

import android.os.Bundle
import android.content.Context
import ru.kurs.atmosfera.ui.Appearance
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.kurs.atmosfera.ui.Sync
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
            initializer {
                val container = (application as AtmosferaApp).container
                WeatherViewModel(container.weather, container.preferences, container.cities)
            }
        }
        ViewModelProvider(this, factory)[WeatherViewModel::class.java]
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(Appearance(newBase).localized(newBase))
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
        binding.retry.setOnClickListener { weather.refresh() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { weather.schedule() }
                launch {
                    weather.storageErrors.collect {
                        android.widget.Toast.makeText(this@MainActivity, R.string.storage_error, android.widget.Toast.LENGTH_LONG).show()
                    }
                }
                weather.state.collect { state ->
                    binding.host.isVisible = state.cities.isNotEmpty()
                    binding.bottom.isVisible = state.cities.isNotEmpty()
                    binding.progress.isVisible = state.sync == Sync.LOADING
                    binding.issue.isVisible = state.sync == Sync.FAILED
                    binding.message.setText(if (state.cities.isEmpty()) R.string.offline else R.string.stale)
                }
            }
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
