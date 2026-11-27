package com.example.contactsv3.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.contactsv3.Contact
import com.example.contactsv3.R
import com.example.contactsv3.afficherPhoto

// Adapter de la RecyclerView : crée les lignes et les remplit avec les contacts
class ContactAdapter(
    private val onClic: (Contact) -> Unit   // clic sur une ligne -> on renvoie le contact
) : RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    private var contacts: List<Contact> = emptyList()

    // ViewHolder : garde les vues d'une ligne (pas de findViewById à chaque défilement)
    class ContactViewHolder(vue: View) : RecyclerView.ViewHolder(vue) {
        val ivPhoto: ImageView = vue.findViewById(R.id.ivPhoto)
        val tvNom: TextView = vue.findViewById(R.id.tvNom)
        val tvTelephone: TextView = vue.findViewById(R.id.tvTelephone)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun mettreAJour(liste: List<Contact>) {
        contacts = liste
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val vue = LayoutInflater.from(parent.context).inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(vue)
    }

    override fun getItemCount(): Int = contacts.size

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = contacts[position]
        holder.tvNom.text = holder.itemView.context.getString(R.string.nom_complet, contact.nom, contact.prenom)
        holder.tvTelephone.text = contact.telephone
        afficherPhoto(holder.ivPhoto, contact.photo)

        // On passe le contact de CETTE ligne (donc son id), pas la position :
        // après un filtrage, la position 0 n'est plus le même contact.
        holder.itemView.setOnClickListener { onClic(contact) }
    }
}
