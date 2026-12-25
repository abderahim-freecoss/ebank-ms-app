# Captures E-Bank
## 01 — Arborescence du projet
![Arborescence du projet](image.png)

## 02 — Architecture du travail complémentaire
![Schéma d’architecture](image-2.png)

## 03 — Conteneurs Docker
![Conteneurs Docker](image-1.png)

## 04 — Tableau Eureka : trois services enregistrés
![Tableau Eureka : customer-service, ebank-service et gateway-service UP](image-11.png)

## 05 — Clients via Gateway (Postman)
![GET clients via Gateway, réponse 200](image-9.png)

## 06 — Comptes via Gateway (Postman)
![GET comptes via Gateway, réponse 200](image-10.png)

## Swagger — API customer-service
![Swagger du service client](image-7.png)

## 07 — Swagger — GET /customers (réponse 200)
![Réponse GET clients du customer-service](image-8.png)

## Rôles Keycloak dans la configuration du realm
![Rôles CLIENT et CONSEILLER](image-5.png)

## Parcours client — simulation et historique (capture existante)
![Simulation et historique des demandes de crédit](credit-client.png)

## Espace conseiller — pilotage des demandes (capture existante)
![Tableau de pilotage du conseiller](tableau-conseiller.png)

## Notifications client — demande acceptée (capture existante)
![Notification de demande acceptée](notification-client.png)

## 22 – Appel MCP depuis TelegramCreditCommands
![Appel MCP dans la confirmation Telegram](image-3.png)
## Connexion à E-Bank avec Keycloak
![Formulaire de connexion Keycloak](connexion-keycloak.png)

## Simulation de crédit — export PDF
![PDF de simulation de 10 000 MAD sur 24 mois avec la mensualité et le tableau d’amortissement](simulation-credit-pdf.png)

## Dépôt Angular — confirmation de la demande
![Fenêtre de confirmation avant le dépôt de la demande de 10 000 MAD sur 24 mois](confirmation-depot-angular.png)

## Dépôt Angular — demandes enregistrées dans l’historique
![Deux demandes Web de 10 000 MAD sur 24 mois, avec leurs références et le statut En attente](historique-depots-web.png)

## Telegram — génération du code de liaison
![Code de liaison temporaire généré depuis l’espace client Angular](telegram-code-liaison.png)

## Telegram — confirmation de la liaison
![Le bot confirme que le compte Telegram est relié à eBank](telegram-liaison-reussie.png)

## Telegram — récapitulatif avant le dépôt
![Le bot récapitule une demande de 12 000 sur 36 mois et propose de confirmer ou d’annuler](telegram-recapitulatif-credit.png)

## Telegram — annulation avant le dépôt
![Le bot confirme l’annulation du brouillon, puis indique qu’aucune demande ne peut être confirmée](telegram-annulation-credit.png)

## Telegram — dépôt confirmé
![Après la confirmation du client, le bot renvoie la référence de la demande enregistrée](telegram-depot-confirme.png)

## Espace client — historique commun Web et Telegram
![Trois demandes en attente dans le même espace client, dont deux Web et une Telegram](historique-web-et-telegram.png)

## Espace conseiller — décision motivée
![Le conseiller saisit le motif d’acceptation de la demande Telegram](conseiller-decision-motivee.png)

## Espace conseiller — demande Telegram acceptée
![La demande Telegram est acceptée avec son motif, les deux demandes Web restent en attente](conseiller-demande-acceptee.png)

## Notifications — décision reçue après le démarrage du service
![Une notification non lue confirme l’acceptation de la demande déposée via Telegram](notification-apres-redemarrage.png)

## Extension — suivi du statut depuis Telegram
![La commande de suivi affiche le statut ACCEPTED pour la demande du client](telegram-suivi-demande.png)

## Kafka — événements de dépôt et de décision
![Le topic montre les événements CREATED des deux canaux et la décision ACCEPTED avec la référence de crédit comme clé](kafka-evenements-credit.png)

## Kafka — rejeu de la décision
![Le script republie le même événement de décision avec sa clé et son identifiant d’origine](kafka-rejeu-decision.png)

## Notifications — aucun doublon après le rejeu Kafka
![Après le rejeu de la décision, une seule notification apparaît pour la même référence](notifications-apres-rejeu.png)

## Sécurité — contrôle des droits côté API
![La Gateway refuse la consultation de la demande par un autre client et l’accès du client à la liste conseiller](controle-acces-api.png)
