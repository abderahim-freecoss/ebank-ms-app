# E-Bank — Systèmes distribués

Application d'Abderahim Farahi. La partie initiale couvre les clients et les comptes, Eureka, la passerelle, Angular et l’assistant Spring AI. Le travail complémentaire ajoute les demandes de crédit, leur suivi par le conseiller et les notifications.

## Démarrage local

Prérequis : Java 21, Node.js 24.15 ou supérieur sur la branche 24, Docker et Docker Compose.

1. Copier `.env.example` vers `.env`. Renseigner `KC_ADMIN_PASSWORD` et définir une valeur privée commune d’au moins 32 caractères pour `EBANK_MCP_SHARED_SECRET`. Le taux illustratif est de 4,5 % en MAD.
2. Lancer `docker compose -f compose.dev.yaml up -d` pour démarrer Keycloak et Kafka. Keycloak importe le realm `ebank` sur le port 8181. Kafka écoute sur 9092 et utilise le topic `ebank.credit.events`.
3. Dans la console Keycloak, créer trois utilisateurs fictifs : `client.demo` et `client.autre` avec le rôle `CLIENT`, puis `conseiller.demo` avec le rôle `CONSEILLER`. Attribuer un mot de passe de démonstration propre à chaque utilisateur.
4. Charger les variables de `.env` dans l’environnement des processus Spring. Docker Compose lit ce fichier automatiquement pour ses conteneurs, mais Maven ne le lit pas. Lancer `./mvnw spring-boot:run` dans des terminaux séparés depuis `discovery-service`, `customer-service`, `ebank-service`, `credit-service`, `notification-service`, `ebank-bot` et `gateway-service`. Sous Windows, utiliser `mvnw.cmd`. Le crédit et les notifications démarrent sur 8061 et 8062 et possèdent chacun leur base H2 de démonstration.
5. Dans `angular-front`, lancer `npm ci` puis `npm start`. Ouvrir http://localhost:4200. La Gateway écoute sur 9999.
6. Pour Telegram, renseigner `TELEGRAM_TOKEN` et activer `TELEGRAM_ENABLED=true` sur le processus du bot. `GROQ_API_KEY` sert au chat IA. Le dépôt et le suivi de crédit par commandes dédiées passent directement par MCP.

## Architecture du travail complémentaire

```mermaid
flowchart LR
    Angular -->|Connexion OIDC| Keycloak
    Angular -->|API avec JWT| Gateway
    Gateway --> Credit[Service crédit]
    Gateway --> Notifications[Service notifications]
    Gateway -->|Association authentifiée| Bot[Service assistant Telegram]
    Telegram -->|Code puis confirmation en privé| Bot
    Bot -->|Dépôt et suivi via MCP| Credit
    Credit --> CreditDB[(Base crédit et outbox)]
    Credit -->|Après validation en base, clé référence| Kafka
    Kafka -->|Événement de décision| Notifications
    Notifications --> NotificationDB[(Base notifications, ID unique)]
```

## Scénarios à présenter

1. Avec `client.demo`, faire une demande depuis **Mes crédits** et noter sa référence.
2. Dans l’onglet **Telegram**, générer un code et envoyer `/link CODE` en privé. Envoyer `/credit 12000 36`, puis `/confirmer_credit`. Vérifier que les deux références apparaissent dans le même espace client. Faire un second essai avec `/annuler_credit` avant de confirmer et vérifier que la liste reste identique.
3. Avec `conseiller.demo`, filtrer sur la date de dépôt, retrouver les deux canaux et vérifier les compteurs et le délai moyen. Décider avec un motif.
4. Vérifier qu’un autre client ne peut pas consulter la référence et qu’un client ne peut ni accéder à l’API conseiller ni prendre une décision.
5. Arrêter `notification-service` avant une décision. Redémarrer le service et vérifier qu’une notification apparaît dans Angular. Rejouer le même message Kafka avec le même identifiant d’événement et vérifier que la liste ne comporte qu’une notification pour cet événement.
6. Présenter l’extension avec `/suivi REFERENCE` dans Telegram. Vérifier une référence appartenant au compte lié, puis une référence appartenant à un autre client.

## Captures de la démonstration

Captures prises dans Angular avec des comptes Keycloak fictifs, sur les données du scénario de validation.

- [Demandes de crédit côté client](docs/screenshots/credit-client.png)
- [Tableau de bord conseiller](docs/screenshots/tableau-conseiller.png)
- [Notification de décision](docs/screenshots/notification-client.png)
