
package com.print.pkr

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.ViewGroup
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private val PDF_REQUEST = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 40, 32, 32)
        }

        val heading = TextView(this).apply {
            text = "PRINT"
            textSize = 32f
        }

        statusText = TextView(this).apply {
            text = "Welcome! Select a document to print."
            textSize = 16f
            setPadding(0, 24, 0, 24)
        }

        val pdfButton = Button(this).apply {
            text = "Select PDF / Document"
            setOnClickListener { selectPdf() }
        }

        val usbButton = Button(this).apply {
            text = "Check USB Printer"
            setOnClickListener {
                val manager = UsbPrinterManager(this@MainActivity)
                statusText.text = manager.getPrinterSummary()
            }
        }

        layout.addView(heading)
        layout.addView(statusText)
        layout.addView(pdfButton)
        layout.addView(usbButton)

        setContentView(
            layout,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun selectPdf() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf"
        }
        startActivityForResult(intent, PDF_REQUEST)
    }

    @Deprecated("Use Activity Result APIs in a future update")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PDF_REQUEST && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            printPdf(uri)
        }
    }

    private fun printPdf(uri: Uri) {
        val printManager = getSystemService(PRINT_SERVICE) as PrintManager

        val adapter = PdfDocumentAdapter(this, uri)

        printManager.print(
            "PRINT document",
            adapter,
            PrintAttributes.Builder().build()
        )

        statusText.text = "Document sent to Android printing system."
    }
}
