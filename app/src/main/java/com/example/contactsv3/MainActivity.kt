package com.example.contactsv3

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import com.example.contactsv3.ui.ListeContactsFragment

// Une seule activité : elle affiche les fragments dans le FragmentContainerView
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Seulement au premier lancement : après une rotation, Android recrée déjà
        // le fragment affiché, on ne doit pas en ajouter un deuxième.
        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.conteneur, ListeContactsFragment())
            }
        }

        // Flèche retour dans la barre quand on n'est pas sur la liste
        supportFragmentManager.addOnBackStackChangedListener { majFlecheRetour() }
        majFlecheRetour()
    }

    // Navigation : replace + addToBackStack (le bouton Retour revient à l'écran précédent)
    fun ouvrir(fragment: Fragment) {
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.conteneur, fragment)
            addToBackStack(null)
        }
    }

    private fun majFlecheRetour() {
        val afficher = supportFragmentManager.backStackEntryCount > 0
        supportActionBar?.setDisplayHomeAsUpEnabled(afficher)
    }

    // Flèche de la barre = bouton Retour du téléphone
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
