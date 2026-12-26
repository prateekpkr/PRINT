
package com.print.pkr

import android.content.Context
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbManager

class UsbPrinterManager(context: Context) {

    private val usbManager =
        context.getSystemService(Context.USB_SERVICE) as UsbManager

    fun getPrinterSummary(): String {
        val devices = usbManager.deviceList.values

        if (devices.isEmpty()) {
            return "No USB device detected. Connect your printer using an OTG cable."
        }

        val printers = devices.filter { device ->
            (0 until device.interfaceCount).any { index ->
                device.getInterface(index).interfaceClass ==
                    UsbConstants.USB_CLASS_PRINTER
            }
        }

        if (printers.isEmpty()) {
            return "USB device detected, but no standard USB printer interface was found."
        }

        return printers.joinToString(
            separator = "\n\n",
            prefix = "USB printer detected:\n\n"
        ) { device ->
            "Device: ${device.deviceName}\n" +
            "Vendor ID: ${device.vendorId}\n" +
            "Product ID: ${device.productId}"
        } + "\n\nDetection only: printing support is not installed yet."
    }
}
