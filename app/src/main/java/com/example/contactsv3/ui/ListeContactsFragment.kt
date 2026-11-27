package com.example.contactsv3.ui

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.contactsv3.ContactViewModel
import com.example.contactsv3.MainActivity
import com.example.contactsv3.R

// Écran liste : champ de recherche + RecyclerView
class ListeContactsFragment : Fragment(R.layout.fragment_liste) {

    // Le même ViewModel que les autres fragments (lié à l'activité)
    private val viewModel: ContactViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etFiltre = view.findViewById<EditText>(R.id.etFiltre)
        val tvVide = view.findViewById<TextView>(R.id.tvVide)
        val rvContacts = view.findViewById<RecyclerView>(R.id.rvContacts)

        val adapter = ContactAdapter { contact -> ouvrirDetail(contact.id) }
        rvContacts.layoutManager = LinearLayoutManager(requireContext())
        rvContacts.adapter = adapter

        // Chaque fois que la liste change (filtre ou enregistrement), on rafraîchit l'écran
        viewModel.contacts.observe(viewLifecycleOwner) { liste ->
            adapter.mettreAJour(liste)
            tvVide.visibility = if (liste.isEmpty()) View.VISIBLE else View.GONE
        }

        // Filtrage pendant la saisie, sans bouton
        etFiltre.doAfterTextChanged { texte ->
            viewModel.filtrer(texte?.toString() ?: "")
        }
    }

    override fun onResume() {
        super.onResume()
        requireActivity().setTitle(R.string.titre_liste)
    }

    // On transmet l'identifiant du contact (Bundle), jamais la position de la ligne
    private fun ouvrirDetail(id: Int) {
        (requireActivity() as MainActivity).ouvrir(DetailContactFragment.nouvelleInstance(id))
    }
}
