# E-Bank — Systèmes distribués

Projet d'Abderahim Farahi. L'application regroupe les services Spring de gestion des clients et des comptes, la découverte Eureka, la passerelle et une interface Angular.

## Démonstration de la partie 2

Le module `ebank-bot` expose la simulation et le PDF de crédit, le suivi des demandes et les notifications. Les API utilisent les rôles `CLIENT` et `CONSEILLER` du realm `ebank`.

1. Copier `.env.example` vers `.env` et définir un mot de passe local pour `KC_ADMIN_PASSWORD`.
2. Démarrer Keycloak avec `docker compose -f compose.dev.yaml up -d`.
3. Dans Keycloak, créer les comptes fictifs de démonstration et leur attribuer les rôles correspondants.
4. Pour le lancement des modules Spring hors Docker, transmettre les variables nécessaires à leurs processus. Maven exige Java 21.

Le taux de 4,5 % dans l'exemple est une valeur de démonstration. Pour activer Telegram, définir `TELEGRAM_ENABLED=true` et fournir `TELEGRAM_TOKEN` par variable d'environnement. L'assistant utilise `GROQ_API_KEY`.
