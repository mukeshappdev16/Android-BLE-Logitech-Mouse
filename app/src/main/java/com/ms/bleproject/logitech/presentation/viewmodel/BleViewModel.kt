package com.ms.bleproject.logitech.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ms.bleproject.logitech.domain.model.BleDevice
import com.ms.bleproject.logitech.domain.repository.BleScannerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BleViewModel @Inject constructor(
    private val bleScannerRepository: BleScannerRepository
) : ViewModel() {

    val foundDevices: StateFlow<List<BleDevice>> = bleScannerRepository.foundDevices
    val isScanning: StateFlow<Boolean> = bleScannerRepository.isScanning

    fun startScan() {
        bleScannerRepository.startScanning()
    }

    fun stopScan() {
        bleScannerRepository.stopScanning()
    }
    
    override fun onCleared() {
        super.onCleared()
        bleScannerRepository.stopScanning()
    }
}
