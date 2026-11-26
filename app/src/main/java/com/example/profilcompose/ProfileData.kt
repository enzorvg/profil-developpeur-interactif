package com.example.profilcompose

// Données locales de l'application : tout est écrit directement dans le code Kotlin
// (pas d'API, pas de base de données).

// Une compétence affichée dans la liste horizontale (LazyRow).
data class Skill(
    val name: String,
    val level: String
)

// Un projet ou une expérience affiché dans la liste des projets.
data class Project(
    val title: String,
    val description: String,
    val technologies: List<String>
)

// Toutes les informations du profil, regroupées dans un seul objet
// pour ne passer qu'un paramètre à ProfileScreen.
data class DeveloperProfile(
    val name: String,
    val role: String,
    val description: String,
    val email: String,
    val location: String,
    val availability: String,
    val isAvailable: Boolean,
    val skills: List<Skill>,
    val projects: List<Project>
)

// Profil affiché dans l'application.
val enzoProfile = DeveloperProfile(
    name = "Enzo Ravignon",
    role = "Développeur full-stack & DevOps en alternance chez Gcontact",
    description = "Étudiant en alternance chez Gcontact, je développe des applications web " +
        "et mobiles et j'automatise leur déploiement : conteneurs, CI/CD et infrastructure as code.",
    email = "enzo.ravignon@example.com",
    location = "Reims, France",
    availability = "En alternance chez Gcontact",
    isAvailable = false,
    skills = listOf(
        Skill(name = "Kotlin", level = "Intermédiaire"),
        Skill(name = "Jetpack Compose", level = "Intermédiaire"),
        Skill(name = "JavaScript", level = "Avancé"),
        Skill(name = "Docker", level = "Intermédiaire"),
        Skill(name = "Kubernetes", level = "Débutant"),
        Skill(name = "Terraform", level = "Débutant"),
        Skill(name = "GitLab CI", level = "Intermédiaire"),
        Skill(name = "Git", level = "Avancé")
    ),
    projects = listOf(
        Project(
            title = "Plateforme DevOps",
            description = "Cluster Kubernetes local (kind) et ArgoCD déployés avec Terraform.",
            technologies = listOf("Terraform", "Kubernetes", "ArgoCD")
        ),
        Project(
            title = "Pipeline CI/CD GitLab",
            description = "Application de tâches avec build, tests, audit de sécurité " +
                "et déploiements staging / production.",
            technologies = listOf("GitLab CI", "Node.js", "HTML")
        ),
        Project(
            title = "Product Explorer",
            description = "Catalogue de produits Android avec écran d'accueil, liste et fiche détail.",
            technologies = listOf("Kotlin", "Compose", "Material 3")
        )
    )
)

// Second profil, utilisé seulement dans une preview pour montrer
// que les composables fonctionnent avec d'autres données.
val camilleProfile = DeveloperProfile(
    name = "Camille Durand",
    role = "Développeuse full-stack",
    description = "Cinq ans d'expérience sur des applications web et mobiles, " +
        "de l'API jusqu'à l'interface.",
    email = "camille.durand@example.com",
    location = "Nantes, France",
    availability = "En poste, non disponible",
    isAvailable = false,
    skills = listOf(
        Skill(name = "TypeScript", level = "Avancé"),
        Skill(name = "React", level = "Avancé"),
        Skill(name = "Node.js", level = "Avancé"),
        Skill(name = "Docker", level = "Intermédiaire")
    ),
    projects = listOf(
        Project(
            title = "Plateforme e-commerce",
            description = "Refonte du front et de l'API de paiement.",
            technologies = listOf("React", "Node.js", "PostgreSQL")
        ),
        Project(
            title = "Application mobile de réservation",
            description = "Réservation de créneaux en temps réel.",
            technologies = listOf("Kotlin", "Compose")
        )
    )
)
