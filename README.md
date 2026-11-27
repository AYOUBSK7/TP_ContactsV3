# Contacts V3

TP Android Kotlin — Ayoub Boussoukaya, L3 DSI

Gestion de contacts avec une seule activité et des fragments, une RecyclerView filtrable et Google Maps.

## Fonctionnalités

- `MainActivity` + 3 fragments : liste, détail, carte (navigation avec `replace` + `addToBackStack`)
- ViewModel partagé : la liste est actualisée dès qu'un contact est enregistré
- RecyclerView avec photo, nom, prénom et téléphone
- Recherche pendant la saisie (nom, prénom, téléphone, sans tenir compte des majuscules)
- Détail : modifier, Annuler, Appeler, E-mail, Galerie, Caméra
- Latitude / longitude vérifiées, bouton « Voir sur la carte » (marqueur au nom du contact)

## Lancer le projet

1. Ouvrir le dossier dans Android Studio (Gradle JDK 17 ou 21).
2. Pour la carte, mettre la clé Google Maps dans `local.properties` (ce fichier n'est pas envoyé sur GitHub) :
   ```
   MAPS_API_KEY=votre_cle
   ```
3. Lancer sur un émulateur avec Google Play.

Compte rendu : `Compte_rendu_TP_ContactsV3.pdf`
