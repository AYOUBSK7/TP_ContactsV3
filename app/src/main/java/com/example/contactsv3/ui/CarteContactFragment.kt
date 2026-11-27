package com.example.contactsv3.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.contactsv3.ContactViewModel
import com.example.contactsv3.R
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

// Affiche la position du contact sur Google Maps avec un marqueur portant son nom
class CarteContactFragment : Fragment(R.layout.fragment_carte) {

    private val viewModel: ContactViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val tvMessage = view.findViewById<TextView>(R.id.tvMessage)
        val btnOuvrirMaps = view.findViewById<Button>(R.id.btnOuvrirMaps)

        val id = requireArguments().getInt(ARG_ID)
        val contact = viewModel.getContact(id)
        if (contact == null) {
            afficherMessage(tvMessage, getString(R.string.msg_contact_introuvable))
            return
        }

        val latitude = contact.latitude
        val longitude = contact.longitude
        // Coordonnées absentes ou hors limites : message à la place de la carte
        if (latitude == null || longitude == null ||
            latitude !in -90.0..90.0 || longitude !in -180.0..180.0
        ) {
            afficherMessage(tvMessage, getString(R.string.msg_pas_de_position, contact.prenom, contact.nom))
            return
        }

        // Carte : centrée sur le contact avec un marqueur (clé API dans local.properties)
        val carte = childFragmentManager.findFragmentById(R.id.carte) as? SupportMapFragment
        carte?.getMapAsync { googleMap ->
            val position = LatLng(latitude, longitude)
            val marqueur = googleMap.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(getString(R.string.nom_complet, contact.prenom, contact.nom))
            )
            marqueur?.showInfoWindow()
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 14f))
        }

        // En plus : ouvrir la même position dans l'appli Google Maps (sans clé API)
        btnOuvrirMaps.visibility = View.VISIBLE
        btnOuvrirMaps.setOnClickListener { ouvrirGoogleMaps(latitude, longitude) }
    }

    override fun onResume() {
        super.onResume()
        requireActivity().setTitle(R.string.titre_carte)
    }

    private fun ouvrirGoogleMaps(latitude: Double, longitude: Double) {
        val lien = Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, lien))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.msg_aucune_application, Toast.LENGTH_SHORT).show()
        }
    }

    private fun afficherMessage(tvMessage: TextView, texte: String) {
        tvMessage.text = texte
        tvMessage.visibility = View.VISIBLE
    }

    companion object {
        private const val ARG_ID = "contact_id"

        // L'identifiant du contact est passé par Bundle
        fun nouvelleInstance(id: Int): CarteContactFragment {
            val fragment = CarteContactFragment()
            fragment.arguments = bundleOf(ARG_ID to id)
            return fragment
        }
    }
}
