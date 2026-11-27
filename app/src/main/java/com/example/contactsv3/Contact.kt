package com.example.contactsv3

// Modèle d'un contact.
// latitude / longitude = null quand le contact n'a pas de position GPS.
data class Contact(
    val id: Int,
    val nom: String,
    val prenom: String,
    val telephone: String,
    val email: String,
    val photo: String? = null,      // chemin de la photo dans filesDir (null = avatar par défaut)
    val latitude: Double? = null,
    val longitude: Double? = null
)
