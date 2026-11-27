package com.example.contactsv3

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

// ViewModel partagé par les 3 fragments (activityViewModels).
// Il garde la liste en mémoire : elle survit à la rotation de l'écran.
// Quand un contact est enregistré, la LiveData change et la liste se met à jour toute seule.
class ContactViewModel : ViewModel() {

    // Tous les contacts (collection en mémoire, pas de base de données dans ce TP)
    private val tousLesContacts = mutableListOf(
        Contact(1, "Ben Salah", "Amine", "+216 20 123 456", "amine.bensalah@gmail.com", null, 36.8065, 10.1815),
        Contact(2, "Trabelsi", "Sarra", "+216 22 345 678", "sarra.trabelsi@gmail.com", null, 35.8256, 10.6084),
        Contact(3, "Gharbi", "Mohamed", "+216 24 567 890", "mohamed.gharbi@yahoo.fr"),
        Contact(4, "Jaziri", "Ines", "+216 50 789 012", "ines.jaziri@outlook.com", null, 33.8076, 10.8451),
        Contact(5, "Mansouri", "Youssef", "+216 53 901 234", "youssef.mansouri@gmail.com"),
        Contact(6, "Hammami", "Nour", "+216 98 112 233", "nour.hammami@gmail.com", null, 33.5039, 11.1122)
    )

    // Liste affichée (déjà filtrée), observée par ListeContactsFragment
    val contacts = MutableLiveData<List<Contact>>(tousLesContacts.toList())

    // Texte de recherche actuel
    private var filtre = ""

    // Filtre sur le nom, le prénom et le téléphone, sans tenir compte des majuscules
    fun filtrer(texte: String) {
        filtre = texte.trim()
        if (filtre.isEmpty()) {
            contacts.value = tousLesContacts.toList()
            return
        }
        val recherche = filtre.lowercase()
        val rechercheChiffres = recherche.replace(" ", "")
        contacts.value = tousLesContacts.filter { contact ->
            contact.nom.lowercase().contains(recherche) ||
                contact.prenom.lowercase().contains(recherche) ||
                contact.telephone.replace(" ", "").contains(rechercheChiffres)
        }
    }

    // On cherche par identifiant, jamais par position dans la liste
    fun getContact(id: Int): Contact? {
        return tousLesContacts.find { it.id == id }
    }

    // Remplace l'ancien contact par la version modifiée, puis actualise la liste
    fun enregistrer(contact: Contact): Boolean {
        val index = tousLesContacts.indexOfFirst { it.id == contact.id }
        if (index == -1) return false
        tousLesContacts[index] = contact
        filtrer(filtre) // la liste (filtrée ou non) est recalculée
        return true
    }
}
