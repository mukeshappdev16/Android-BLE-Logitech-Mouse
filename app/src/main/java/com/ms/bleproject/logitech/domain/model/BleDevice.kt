package com.ms.bleproject.logitech.domain.model

data class BleDevice(
    val name: String?,
    val address: String,
    val rssi: Int,
    val manufacturerData: String? = null,
    val batteryLevel: Int? = null
)
