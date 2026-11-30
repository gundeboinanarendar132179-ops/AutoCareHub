
package com.example.autocarehub

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Calendar
import java.util.Locale

data class CatalogItem(
    val name: String,
    val price: Int
)

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnGarage).setOnClickListener {
            showCatalog(
                "Garage",
                listOf(
                    CatalogItem("General Service", 1500),
                    CatalogItem("Engine Oil Change", 800),
                    CatalogItem("Brake Repair", 1200),
                    CatalogItem("Car Washing", 400),
                    CatalogItem("AC Service", 1000)
                )
            )
        }

        findViewById<Button>(R.id.btnParts).setOnClickListener {
            showCatalog(
                "SparePart",
                listOf(
                    CatalogItem("Engine Oil", 800),
                    CatalogItem("Oil Filter", 350),
                    CatalogItem("Brake Pads", 1500),
                    CatalogItem("Air Filter", 500),
                    CatalogItem("Spark Plugs", 600)
                )
            )
        }

        findViewById<Button>(R.id.btnRental).setOnClickListener {
            showCatalog(
                "Rental",
                listOf(
                    CatalogItem("Hatchback (per day)", 1800),
                    CatalogItem("Sedan (per day)", 2500),
                    CatalogItem("SUV (per day)", 4000)
                )
            )
        }
    }

    private fun showCatalog(
        type: String,
        items: List<CatalogItem>
    ) {
        val labels = items.map {
            "${it.name} - ₹${it.price}" +
                    if (type == "Rental") "/day" else ""
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(
                when (type) {
                    "Garage" -> "Garage Services"
                    "SparePart" -> "Spare Parts"
                    else -> "Available Rental Cars"
                }
            )
            .setItems(labels) { _, index ->
                showRequestForm(type, items[index])
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showRequestForm(
        type: String,
        item: CatalogItem
    ) {
        val rental = type == "Rental"
        val parts = type == "SparePart"

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 12, 40, 0)
        }

        fun addInput(hint: String): EditText {
            val input = EditText(this).apply {
                this.hint = hint
                isSingleLine = true
            }
            layout.addView(
                input,
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            return input
        }

        val nameInput = addInput("Customer name")
        val phoneInput = addInput("Phone number")

        val dateButton = Button(this).apply {
            text = "Select ${if (rental) "pickup" else "request"} date"
        }
        layout.addView(dateButton)

        val returnButton = Button(this).apply {
            text = "Select return date"
        }

        var selectedDate = ""
        var returnDate = ""

        fun chooseDate(onChosen: (String) -> Unit) {
            val today = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val date = String.format(
                        Locale.US,
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        day
                    )
                    onChosen(date)
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        dateButton.setOnClickListener {
            chooseDate {
                selectedDate = it
                dateButton.text = "Date: $it"
            }
        }

        if (rental) {
            layout.addView(returnButton)
            returnButton.setOnClickListener {
                chooseDate {
                    returnDate = it
                    returnButton.text = "Return: $it"
                }
            }
        }

        val countInput = addInput(
            if (rental) "Number of rental days"
            else if (parts) "Quantity"
            else "Number of services"
        )
        countInput.inputType = 2

        val totalLabel = TextView(this).apply {
            text = "Price: ₹${item.price}" +
                    if (rental) " per day" else " each"
            textSize = 16f
        }
        layout.addView(totalLabel)

        AlertDialog.Builder(this)
            .setTitle(item.name)
            .setView(layout)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Submit", null)
            .create()
            .also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener {
                            val name = nameInput.text.toString().trim()
                            val phone = phoneInput.text.toString().trim()
                            val count = countInput.text.toString()
                                .trim().toIntOrNull()

                            when {
                                name.isEmpty() ->
                                    toast("Enter your name")

                                phone.length < 10 ->
                                    toast("Enter a valid phone number")

                                selectedDate.isEmpty() ->
                                    toast("Select a date")

                                count == null || count < 1 ->
                                    toast("Enter a valid quantity or number of days")

                                rental && returnDate.isEmpty() ->
                                    toast("Select return date")

                                rental && returnDate <= selectedDate ->
                                    toast("Return date must be after pickup date")

                                else -> {
                                    FirebaseRepository.saveRequest(
                                        type = type,
                                        item = item.name,
                                        price = item.price,
                                        customerName = name,
                                        phone = phone,
                                        date = selectedDate,
                                        quantity = count,
                                        returnDate = returnDate
                                    ) { success, message ->
                                        runOnUiThread {
                                            toast(message)
                                            if (success) dialog.dismiss()
                                        }
                                    }
                                }
                            }
                        }
                }
                dialog.show()
            }
    }

    private fun toast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }
}
