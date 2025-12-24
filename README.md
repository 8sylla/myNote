
# 📝 MyNotes - Application Android Native

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Material Design](https://img.shields.io/badge/Material%20Design-757575?style=for-the-badge&logo=material-design&logoColor=white)

> **MyNotes** est une application de gestion de notes personnelle, moderne et intuitive, développée en Java natif. Elle démontre l'utilisation avancée des composants Android, la gestion du stockage multimédia et l'implémentation du Dark Mode automatique.

---

## Démonstration et Visuels

### 🎥 Vidéo de Démonstration

[![Demo Video](https://img.youtube.com/vi/ywRKwI24ua4/0.jpg)](https://youtube.com/shorts/ywRKwI24ua4?feature=share)

---

## Fonctionnalités Clés

*   **CRUD Complet :** Créer, Lire, Mettre à jour et Supprimer des notes.
*   **Intégration Multimédia :** Prise de photo via la Caméra et sauvegarde automatique dans la **Galerie Publique** du téléphone (MediaStore API).
*   **Dark Mode Support :** Gestion automatique du thème jour/nuit via les attributs de thème Material (`?attr/colorSurface`).
*   **Task Management :** Possibilité de cocher/décocher une note directement depuis la liste (effet barré dynamique).
*   **UI/UX Soignée :**
    *   Code couleur par niveau de priorité (Basse, Moyenne, Haute).
    *   Utilisation de `CardView`, `CoordinatorLayout` et `FloatingActionButton`.
    *   Feedback utilisateur (Toast, Dialogues de confirmation).

---

## 🛠 Architecture Technique

Le projet respecte les standards de développement Android natif et une séparation propre des responsabilités.

### Structure du projet
```text
com.mynotes
├── 📂 adapter       # Gestion de l'affichage (ViewHolder Pattern)
│   └── NoteAdapter.java
├── 📂 manager       # Singleton pour la gestion des données
│   └── NoteManager.java
├── 📂 model         # POJO (Serializable)
│   └── Note.java
├── 📂 ui            # Activités (Ecrans)
│   ├── NoteListActivity.java
│   ├── AddNoteActivity.java
│   └── DetailsNoteActivity.java
```

### Concepts Android Maîtrisés
1.  **ListView Optimisée :** Utilisation d'un `BaseAdapter` personnalisé avec le pattern **ViewHolder** pour des performances de défilement optimales.
2.  **Focus Management :** Résolution des conflits de clics entre `ListView` et `CheckBox` (`descendantFocusability`).
3.  **Intents & Navigation :**
    *   Passage d'objets complexes entre activités via l'interface `Serializable`.
    *   Gestion du cycle de vie (`onResume` pour rafraîchir la liste).
4.  **Stockage & Permissions :**
    *   Utilisation de `ContentResolver` et `MediaStore` pour écrire des fichiers image compatibles Android 10+ (Scoped Storage).
    *   Gestion dynamique des permissions Runtime (Caméra).
5.  **Theming System :** Utilisation des attributs sémantiques (`?android:attr/textColorPrimary`) pour un Dark Mode sans duplication de code.

---

## Installation

1.  Cloner le dépôt :
    ```bash
    git clone https://github.com/8sylla/myNote.git
    ```
2.  Ouvrir le projet dans **Android Studio**.
3.  Laisser Gradle synchroniser les dépendances.
4.  Lancer sur un émulateur ou un appareil physique (Min SDK : 24).

---

## 👨‍💻 Auteur

**Votre Nom**
*   [LinkedIn](https://www.linkedin.com/in/8sylla)


