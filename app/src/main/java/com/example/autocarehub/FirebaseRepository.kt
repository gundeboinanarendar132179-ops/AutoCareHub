package com.example.autocarehub

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseRepository {

    private val db = FirebaseFirestore.getInstance()

    fun saveRequest(
        type: String,
        item: String,
        price: Int,
        customerName: String,
        phone: String,
        date: String,
        quantity: Int,
        returnDate: String = "",
        onResult: (Boolean, String) -> Unit
    ) {
        val request = hashMapOf(
            "type" to type,
            "item" to item,
            "price" to price,
            "customerName" to customerName,
            "phone" to phone,
            "date" to date,
            "returnDate" to returnDate,
            "quantity" to quantity,
            "status" to "Pending",
            "createdAt" to Timestamp.now()
        )

        db.collection("requests")
            .add(request)
            .addOnSuccessListener {
                onResult(true, "Request saved successfully!")
            }
            .addOnFailureListener { error ->
                onResult(
                    false,
                    error.localizedMessage ?: "Unable to save request"
                )
            }
    }
}