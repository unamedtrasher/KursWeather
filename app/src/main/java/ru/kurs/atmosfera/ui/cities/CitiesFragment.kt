package ru.kurs.atmosfera.ui.cities

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.kurs.atmosfera.R
import ru.kurs.atmosfera.databinding.CityItemBinding
import ru.kurs.atmosfera.databinding.FragmentCitiesBinding
import ru.kurs.atmosfera.databinding.SearchResultBinding
import ru.kurs.atmosfera.ui.WeatherScreen
import ru.kurs.atmosfera.ui.art

class CitiesFragment : WeatherScreen(R.layout.fragment_cities) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentCitiesBinding.bind(view)
        with(binding) {
            fun find() {
                WindowCompat.getInsetsController(requireActivity().window, query).hide(WindowInsetsCompat.Type.ime())
                query.clearFocus()
                model.search(query.text.toString())
            }
            query.doAfterTextChanged { model.resetSearch() }
            query.setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_SEARCH) {
                    find()
                    true
                } else false
            }
            search.setOnClickListener { find() }
            key.setOnClickListener { promptKey(binding) }
            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    model.lookup.collect { result ->
                        key.setText(if (model.hasKey) R.string.key_set else R.string.key_label)
                        busy.isVisible = result.busy
                        search.isEnabled = !result.busy
                        feedback.isVisible = result.message != null
                        result.message?.let { feedback.setText(it) }
                        results.removeAllViews()
                        result.results.forEach { city ->
                            with(SearchResultBinding.inflate(layoutInflater, results, true)) {
                                title.text = cityName(city.name)
                                location.text = getString(R.string.location, city.country, city.latitude, city.longitude)
                                add.setOnClickListener { model.editCities(city) }
                            }
                        }
                    }
                }
            }
        }
        observe { state ->
            binding.entries.removeAllViews()
            state.cities.forEach { city ->
                with(CityItemBinding.inflate(layoutInflater, binding.entries, true)) {
                    name.text = cityName(city.city)
                    check.isVisible = city.cityId == state.selectedId
                    banner.setImageResource(city.conditions.art.banner)
                    temperature.text = state.unit.format(city.temperature)
                    condition.setText(city.conditions.art.title)
                    range.text = getString(R.string.span, state.unit.format(city.maximum), state.unit.format(city.minimum))
                    remove.isVisible = state.cities.size > 1
                    remove.contentDescription = getString(R.string.remove_label, cityName(city.city))
                    remove.setOnClickListener {
                        MaterialAlertDialogBuilder(requireContext())
                            .setMessage(getString(R.string.remove_confirm, cityName(city.city)))
                            .setNegativeButton(R.string.cancel_city, null)
                            .setPositiveButton(R.string.remove_city) { _, _ -> model.editCities(removeId = city.cityId) }
                            .show()
                    }
                    root.setOnClickListener {
                        model.select(city.cityId)
                        host.showWeather()
                    }
                }
            }
        }
    }

    private fun promptKey(binding: FragmentCitiesBinding) {
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            isSaveEnabled = false
            setSingleLine()
            hint = getString(R.string.key_label)
            val pad = (24 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad / 2, pad, pad / 2)
        }
        val builder = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.key_title)
            .setMessage(R.string.key_hint)
            .setView(input)
            .setNegativeButton(R.string.cancel_city, null)
            .setPositiveButton(R.string.use_key) { _, _ ->
                val key = input.text.toString().trim()
                if (key.isNotEmpty()) {
                    model.changeKey(key)
                    binding.key.setText(R.string.key_set)
                    if (binding.query.text.isNotBlank()) model.search(binding.query.text.toString())
                }
            }
        if (model.hasKey) builder.setNeutralButton(R.string.forget_key) { _, _ ->
            model.changeKey("")
            binding.key.setText(R.string.key_label)
        }
        val dialog = builder.create()
        dialog.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        dialog.setOnDismissListener { input.text.clear() }
        dialog.show()
    }
}
