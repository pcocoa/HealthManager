package com.example.healthmanager.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthmanager.data.HealthRepository
import com.example.healthmanager.data.IndicatorPoint
import com.example.healthmanager.data.IndicatorSeries
import com.example.healthmanager.data.MedicalRecord
import com.example.healthmanager.data.RecordMetric
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HealthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HealthRepository(application)

    private val _records = MutableStateFlow<List<MedicalRecord>>(emptyList())
    val records: StateFlow<List<MedicalRecord>> = _records.asStateFlow()

    private val _indicators = MutableStateFlow<Map<String, IndicatorSeries>>(emptyMap())
    val indicators: StateFlow<Map<String, IndicatorSeries>> = _indicators.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            repository.recordsFlow.collect { _records.value = it }
        }
        viewModelScope.launch {
            repository.indicatorsFlow.collect { _indicators.value = it }
        }
    }

    fun recordById(id: Long): MedicalRecord? = _records.value.find { it.id == id }

    fun addRecord(date: String, hospital: String, note: String, metrics: List<RecordMetric>) {
        viewModelScope.launch {
            repository.addRecord(
                MedicalRecord(
                    id = System.currentTimeMillis(),
                    date = date,
                    hospital = hospital,
                    note = note,
                    metrics = metrics
                )
            )
        }
    }

    fun deleteRecord(id: Long) {
        viewModelScope.launch {
            repository.deleteRecord(id)
        }
    }

    fun addIndicatorPoint(indicatorName: String, unit: String, refMin: Double, refMax: Double, date: String, value: Double) {
        viewModelScope.launch {
            repository.addIndicatorPoint(indicatorName, unit, refMin, refMax, IndicatorPoint(date, value))
        }
    }
}
