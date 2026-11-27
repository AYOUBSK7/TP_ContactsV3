package com.example.contactsv3.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.contactsv3.Contact
import com.example.contactsv3.ContactViewModel
import com.example.contactsv3.MainActivity
import com.example.contactsv3.R
import com.example.contactsv3.afficherPhoto
import com.example.contactsv3.copierPhoto
import com.example.contactsv3.dossierPhotos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// Écran détail : voir, modifier, appeler, e-mail, photo, carte
class DetailContactFragment : Fragment(R.layout.fragment_detail) {

    private val viewModel: ContactViewModel by activityViewModels()

    private var contactId = 0
    private var photo: String? = null        // chemin de la photo affichée
    private var fichierCamera: File? = null  // fichier où la caméra enregistre la photo
    private var formulaireRempli = false     // pour ne pas écraser les saisies au retour de la carte

    private lateinit var ivPhoto: ImageView
    private lateinit var etNom: EditText
    private lateinit var etPrenom: EditText
    private lateinit var etTelephone: EditText
    private lateinit var etEmail: EditText
    private lateinit var etLatitude: EditText
    private lateinit var etLongitude: EditText

    // Galerie : renvoie l'URI de l'image choisie (null si l'utilisateur annule)
    private val choisirPhoto =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri == null) message(R.string.msg_photo_annulee) else changerPhoto(uri, null)
        }

    // Caméra : renvoie true si la photo a été prise
    private val prendrePhoto =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { reussi ->
            val fichier = fichierCamera
            if (reussi && fichier != null) changerPhoto(Uri.fromFile(fichier), fichier)
            else message(R.string.msg_photo_annulee)
        }

    // Permission caméra demandée à l'exécution
    private val demanderCamera =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { accordee ->
            if (accordee) ouvrirCamera() else message(R.string.msg_camera_refusee)
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        contactId = requireArguments().getInt(ARG_ID)

        ivPhoto = view.findViewById(R.id.ivPhoto)
        etNom = view.findViewById(R.id.etNom)
        etPrenom = view.findViewById(R.id.etPrenom)
        etTelephone = view.findViewById(R.id.etTelephone)
        etEmail = view.findViewById(R.id.etEmail)
        etLatitude = view.findViewById(R.id.etLatitude)
        etLongitude = view.findViewById(R.id.etLongitude)

        if (savedInstanceState != null) {
            // Rotation : les EditText se restaurent tout seuls, on récupère la photo
            photo = savedInstanceState.getString(ETAT_PHOTO)
            savedInstanceState.getString(ETAT_CAMERA)?.let { fichierCamera = File(it) }
        } else if (!formulaireRempli) {
            // Premier affichage : on remplit le formulaire avec le contact
            val contact = viewModel.getContact(contactId)
            if (contact == null) {
                message(R.string.msg_contact_introuvable)
                retourListe()
                return
            }
            remplirFormulaire(contact)
        }
        formulaireRempli = true
        afficherPhoto(ivPhoto, photo)

        view.findViewById<Button>(R.id.btnGalerie).setOnClickListener { choisirPhoto.launch("image/*") }
        view.findViewById<Button>(R.id.btnCamera).setOnClickListener { clicCamera() }
        view.findViewById<Button>(R.id.btnAppeler).setOnClickListener { appeler() }
        view.findViewById<Button>(R.id.btnEmail).setOnClickListener { envoyerEmail() }
        view.findViewById<Button>(R.id.btnCarte).setOnClickListener { voirSurLaCarte() }
        view.findViewById<Button>(R.id.btnEnregistrer).setOnClickListener { enregistrer() }
        view.findViewById<Button>(R.id.btnAnnuler).setOnClickListener { retourListe() }
    }

    override fun onResume() {
        super.onResume()
        requireActivity().setTitle(R.string.titre_detail)
    }

    // Sauvegarde avant une rotation
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(ETAT_PHOTO, photo)
        outState.putString(ETAT_CAMERA, fichierCamera?.absolutePath)
    }

    private fun remplirFormulaire(contact: Contact) {
        etNom.setText(contact.nom)
        etPrenom.setText(contact.prenom)
        etTelephone.setText(contact.telephone)
        etEmail.setText(contact.email)
        etLatitude.setText(contact.latitude?.toString() ?: "")
        etLongitude.setText(contact.longitude?.toString() ?: "")
        photo = contact.photo
    }

    // ---------- Enregistrer / Annuler ----------

    private fun enregistrer() {
        val contact = lireFormulaire() ?: return // un champ est invalide : rien n'est enregistré
        if (viewModel.enregistrer(contact)) {
            message(R.string.msg_contact_enregistre)
            retourListe()
        } else {
            message(R.string.msg_contact_introuvable)
        }
    }

    // Annuler = retour sans rien enregistrer (le contact du ViewModel n'a pas changé)
    private fun retourListe() {
        if (!parentFragmentManager.isStateSaved) parentFragmentManager.popBackStack()
    }

    // Vérifie les champs et renvoie le contact modifié (ou null si erreur)
    private fun lireFormulaire(): Contact? {
        var valide = true

        // Nom, prénom et téléphone obligatoires
        for (champ in listOf(etNom, etPrenom, etTelephone)) {
            if (texte(champ).isEmpty()) {
                champ.error = getString(R.string.msg_champ_obligatoire)
                valide = false
            }
        }

        // E-mail facultatif, mais valide s'il est rempli
        val email = texte(etEmail)
        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = getString(R.string.msg_email_invalide)
            valide = false
        }

        // GPS : les deux vides (pas de position) ou les deux corrects
        val latTexte = texte(etLatitude).replace(',', '.')
        val lonTexte = texte(etLongitude).replace(',', '.')
        var latitude: Double? = null
        var longitude: Double? = null
        if (latTexte.isNotEmpty() || lonTexte.isNotEmpty()) {
            latitude = latTexte.toDoubleOrNull()
            longitude = lonTexte.toDoubleOrNull()
            if (latitude == null || latitude !in -90.0..90.0) {
                etLatitude.error = getString(R.string.msg_latitude_invalide)
                valide = false
            }
            if (longitude == null || longitude !in -180.0..180.0) {
                etLongitude.error = getString(R.string.msg_longitude_invalide)
                valide = false
            }
        }

        if (!valide) return null

        return Contact(
            id = contactId,
            nom = texte(etNom),
            prenom = texte(etPrenom),
            telephone = texte(etTelephone),
            email = email,
            photo = photo,
            latitude = latitude,
            longitude = longitude
        )
    }

    private fun texte(champ: EditText): String = champ.text.toString().trim()

    // ---------- Carte ----------

    private fun voirSurLaCarte() {
        // La carte affiche la position enregistrée : si on vient de la changer,
        // il faut d'abord enregistrer (sinon la carte montrerait l'ancienne).
        val enregistre = viewModel.getContact(contactId)
        val latTexte = texte(etLatitude).replace(',', '.')
        val lonTexte = texte(etLongitude).replace(',', '.')
        if (enregistre != null &&
            (latTexte.toDoubleOrNull() != enregistre.latitude || lonTexte.toDoubleOrNull() != enregistre.longitude)
        ) {
            message(R.string.msg_enregistrer_avant_carte)
            return
        }
        (requireActivity() as MainActivity).ouvrir(CarteContactFragment.nouvelleInstance(contactId))
    }

    // ---------- Appel et e-mail (Intents implicites) ----------

    private fun appeler() {
        val telephone = texte(etTelephone)
        if (telephone.isEmpty()) {
            etTelephone.error = getString(R.string.msg_champ_obligatoire)
            return
        }
        // ACTION_DIAL : ouvre le composeur avec le numéro, aucune permission nécessaire
        lancer(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", telephone, null)))
    }

    private fun envoyerEmail() {
        val email = texte(etEmail)
        if (email.isEmpty()) {
            etEmail.error = getString(R.string.msg_champ_obligatoire)
            return
        }
        lancer(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null)))
    }

    // Lance une autre application, avec un message si aucune n'est installée
    private fun lancer(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            message(R.string.msg_aucune_application)
        }
    }

    // ---------- Photo ----------

    private fun clicCamera() {
        if (!requireContext().packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            message(R.string.msg_camera_indisponible)
        } else if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            ouvrirCamera()
        } else {
            demanderCamera.launch(Manifest.permission.CAMERA)
        }
    }

    private fun ouvrirCamera() {
        // Fichier vide donné à la caméra grâce au FileProvider
        val fichier = File(dossierPhotos(requireContext()), "camera.jpg")
        fichierCamera = fichier
        val uri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", fichier)
        try {
            prendrePhoto.launch(uri)
        } catch (e: ActivityNotFoundException) {
            message(R.string.msg_aucune_application)
        }
    }

    // Copie l'image dans filesDir (hors du thread principal) puis l'affiche.
    // La photo n'est gardée dans le contact qu'après "Enregistrer".
    private fun changerPhoto(uri: Uri, fichierTemporaire: File?) {
        val contexte = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            val chemin = withContext(Dispatchers.IO) { copierPhoto(contexte, uri) }
            fichierTemporaire?.delete() // la photo brute de la caméra ne sert plus
            if (chemin == null) {
                message(R.string.msg_photo_erreur)
            } else {
                photo = chemin
                afficherPhoto(ivPhoto, photo)
            }
        }
    }

    private fun message(texte: Int) {
        Toast.makeText(requireContext(), texte, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val ARG_ID = "contact_id"
        private const val ETAT_PHOTO = "photo"
        private const val ETAT_CAMERA = "fichier_camera"

        // L'identifiant du contact est passé par Bundle
        fun nouvelleInstance(id: Int): DetailContactFragment {
            val fragment = DetailContactFragment()
            fragment.arguments = bundleOf(ARG_ID to id)
            return fragment
        }
    }
}
