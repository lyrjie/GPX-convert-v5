package dev.lyrjie.gpxconvertv5

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel(
    private val converter: Converter,
) : ViewModel() {

    private val _events = MutableSharedFlow<Event>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val events = _events.asSharedFlow()

    private val _input = MutableStateFlow("")
    val input = _input.asStateFlow()

    private val _output = MutableStateFlow<String?>(null)
    val output = _output.asStateFlow()

    fun onInputChanged(newText: String) {
        _input.value = newText
    }

    fun onConvertClicked() {
        val result = converter.convert(input.value.lines())
        Log.i("MainViewModel", "Conversion result: $result")
        _output.value = result
        _events.tryEmit(Event.ShareFile)
    }

    sealed interface Event {
        data object ShareFile : Event
    }
}