package com.ms.bleproject.logitech.data.repository

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.util.Log
import com.ms.bleproject.logitech.domain.model.BleDevice
import com.ms.bleproject.logitech.domain.repository.BleScannerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BleScannerRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : BleScannerRepository {

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    private val scanner = bluetoothAdapter?.bluetoothLeScanner

    private val _foundDevices = MutableStateFlow<List<BleDevice>>(emptyList())
    override val foundDevices: StateFlow<List<BleDevice>> = _foundDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    override val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private var bluetoothGatt: BluetoothGatt? = null
    private var isConnecting = false

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            val deviceAddress = gatt.device.address
            if (status == BluetoothGatt.GATT_SUCCESS) {
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    Log.d("BleScanner", "Connected to GATT server: $deviceAddress")
                    Log.d("BleScanner", "Attempting to start service discovery")
                    gatt.discoverServices()
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    Log.d("BleScanner", "Disconnected from GATT server: $deviceAddress")
                    gatt.close()
                    bluetoothGatt = null
                    isConnecting = false
                }
            } else {
                Log.e("BleScanner", "GATT Error: status $status, newState $newState")
                gatt.close()
                bluetoothGatt = null
                isConnecting = false
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d("BleScanner", "Services discovered for ${gatt.device.address}")
                displayGattServices(gatt)
            } else {
                Log.w("BleScanner", "onServicesDiscovered received: $status")
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                if (characteristic.uuid.toString().equals(BATTERY_LEVEL_CHARACTERISTIC_UUID, ignoreCase = true)) {
                    val batteryLevel = characteristic.getIntValue(BluetoothGattCharacteristic.FORMAT_UINT8, 0)
                    Log.d("BleScanner", "Battery Level Read: $batteryLevel%")
                    updateDeviceBattery(gatt.device.address, batteryLevel)
                }
            }
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                if (characteristic.uuid.toString().equals(BATTERY_LEVEL_CHARACTERISTIC_UUID, ignoreCase = true)) {
                    val batteryLevel = value[0].toInt() and 0xFF
                    Log.d("BleScanner", "Battery Level Read (New API): $batteryLevel%")
                    updateDeviceBattery(gatt.device.address, batteryLevel)
                }
            }
        }
    }

    private fun updateDeviceBattery(address: String, batteryLevel: Int) {
        _foundDevices.update { currentList ->
            currentList.map { device ->
                if (device.address == address) {
                    device.copy(batteryLevel = batteryLevel)
                } else {
                    device
                }
            }
        }
    }

    private fun displayGattServices(gatt: BluetoothGatt) {
        val services = gatt.services
        Log.d("BleScanner", "--- Filtering for Battery Service ---")
        services.forEach { service ->
            if (service.uuid.toString().equals(BATTERY_SERVICE_UUID, ignoreCase = true)) {
                Log.d("BleScanner", "Battery Service Found: ${service.uuid}")
                service.characteristics.forEach { characteristic ->
                    val props = getPropertiesString(characteristic.properties)
                    Log.d("BleScanner", "  Characteristic: ${characteristic.uuid} [Props: $props]")
                    
                    if (characteristic.uuid.toString().equals(BATTERY_LEVEL_CHARACTERISTIC_UUID, ignoreCase = true)) {
                        Log.d("BleScanner", "  Attempting to read battery level...")
                        @SuppressLint("MissingPermission")
                        gatt.readCharacteristic(characteristic)
                    }
                }
            }
        }
        Log.d("BleScanner", "-----------------------------------------")
    }

    private fun getPropertiesString(properties: Int): String {
        val props = mutableListOf<String>()
        if (properties and 0x02 != 0) props.add("READ")
        if (properties and 0x08 != 0) props.add("WRITE")
        if (properties and 0x04 != 0) props.add("WRITE_NO_RESPONSE")
        if (properties and 0x10 != 0) props.add("NOTIFY")
        if (properties and 0x20 != 0) props.add("INDICATE")
        return props.joinToString(", ")
    }

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val scanRecord = result.scanRecord
            
            // Try to get name from device object, then from scan record
            val deviceName = device.name ?: scanRecord?.deviceName
            Log.d("BleScanner", "Found device: $deviceName [${device.address}] RSSI: ${result.rssi}")

            val manufacturerData = scanRecord?.manufacturerSpecificData
            val manufacturerString = if (manufacturerData != null && manufacturerData.size() > 0) {
                val key = manufacturerData.keyAt(0)
                val data = manufacturerData.get(key)
                "ID: $key, Data: ${data.joinToString("") { "%02x".format(it) }}"
            } else null

            // Since we applied ScanFilters, results are already filtered by the system.
            // We'll still do a broad check to ensure we only auto-connect to Logitech/Pebble devices.
            val isLogitech = manufacturerString?.contains("ID: 1133") == true || // 1133 is 0x046D
                             deviceName?.contains("Pebble", ignoreCase = true) == true ||
                             deviceName?.contains("Pabble", ignoreCase = true) == true

            if (isLogitech) {
                val bleDevice = BleDevice(
                    name = deviceName,
                    address = device.address,
                    rssi = result.rssi,
                    manufacturerData = manufacturerString
                )

                _foundDevices.update { currentList ->
                    if (currentList.any { it.address == bleDevice.address }) {
                        currentList.map {
                            if (it.address == bleDevice.address) bleDevice else it
                        }
                    } else {
                        currentList + bleDevice
                    }
                }

                // Auto-connect if it's a Pebble device and we aren't already connecting/connected
                if (!isConnecting && bluetoothGatt == null) {
                    Log.d("BleScanner", "Pebble found! Stopping scan and connecting to ${device.address}")
                    isConnecting = true
                    stopScanning()
                    bluetoothGatt = device.connectGatt(context, false, gattCallback)
                }
            }
        }

        override fun onScanFailed(errorCode: Int) {
            _isScanning.value = false
        }
    }

    @SuppressLint("MissingPermission")
    override fun startScanning() {
        if (scanner == null || _isScanning.value) return
        
        _foundDevices.value = emptyList()
        _isScanning.value = true

        val filters = mutableListOf<ScanFilter>()
        
        // Filter by HID Service (standard for mice)
        filters.add(ScanFilter.Builder()
            .setServiceUuid(android.os.ParcelUuid.fromString(HID_SERVICE_UUID))
            .build())
        
        // Filter by Logitech's Manufacturer ID (0x046D)
        filters.add(ScanFilter.Builder()
            .setManufacturerData(0x046D, byteArrayOf())
            .build())

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()
            
        scanner.startScan(filters, settings, scanCallback)
    }

    @SuppressLint("MissingPermission")
    override fun stopScanning() {
        if (scanner == null || !_isScanning.value) return
        
        _isScanning.value = false
        scanner.stopScan(scanCallback)
    }

    companion object {
        private const val BATTERY_SERVICE_UUID = "0000180f-0000-1000-8000-00805f9b34fb"
        private const val BATTERY_LEVEL_CHARACTERISTIC_UUID = "00002a19-0000-1000-8000-00805f9b34fb"
        private const val HID_SERVICE_UUID = "00001812-0000-1000-8000-00805f9b34fb"
    }
}
