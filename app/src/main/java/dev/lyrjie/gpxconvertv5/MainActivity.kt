package dev.lyrjie.gpxconvertv5

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dev.lyrjie.gpxconvertv5.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel by lazy {
        MainViewModel(
            converter = Converter(),
        )
    }

    private val createFileLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/gpx+xml")
    ) { uri ->
        uri?.let {
            contentResolver.openOutputStream(it)?.use { output ->
                output.write(viewModel.output.value.orEmpty().toByteArray())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars() + WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.inputEditText.doAfterTextChanged { text ->
            viewModel.onInputChanged(text.toString())
        }

        if (viewModel.input.value.isNotEmpty() && binding.inputEditText.text.toString() != viewModel.input.value) {
            binding.inputEditText.setText(viewModel.input.value)
        }

        binding.convertButton.setOnClickListener {
            viewModel.onConvertClicked()
        }

        lifecycleScope.launch {
            this@MainActivity.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.events
                        .collect { event ->
                            when (event) {
                                is MainViewModel.Event.ShareFile -> {
                                    val fileName = SimpleDateFormat(dateFormat, Locale.getDefault())
                                        .format(Date())
                                    createFileLauncher.launch("$fileName.gpx")
                                }
                            }
                        }
                }
            }
        }
    }

    private companion object {
        private const val dateFormat = "yyyy-MM-dd_HH-mm-ss"
    }
}
