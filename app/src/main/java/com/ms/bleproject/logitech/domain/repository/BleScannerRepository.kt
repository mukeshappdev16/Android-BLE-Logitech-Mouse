package com.ms.bleproject.logitech.domain.repository

import com.ms.bleproject.logitech.domain.model.BleDevice
import kotlinx.coroutines.flow.StateFlow

interface BleScannerRepository {
    val foundDevices: StateFlow<List<BleDevice>>
    val isScanning: StateFlow<Boolean>
    
    fun startScanning()
    fun stopScanning()
}
