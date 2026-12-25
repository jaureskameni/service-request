# API REST du microservice `service-request`

Cette documentation résume le contrat défini dans [`main.yml`](../openapi/inbound/main.yml) et les règles d’accès de [`SecurityConfig.java`](../../src/main/java/cm/klg/service_request/config/SecurityConfig.java). En local, l’API écoute sur `http://localhost:8086`.

## Authentification et autorisations

- Les routes marquées **JWT** nécessitent un Bearer JWT valide.
- Les routes marquées **Publique** acceptent les appels sans token.
- Toute action faite en tant que prestataire exige que son statut local soit `APPROVED`. Un prestataire banni ne peut pas accéder aux demandes qui lui sont attribuées ni répondre au suivi.
- Les demandes peuvent être consultées par leur client ou par le prestataire approuvé auquel elles sont assignées. Les autres utilisateurs authentifiés reçoivent `403 SERVICE_REQUEST_403_005`.
- Le masquage d’un avis nécessite le scope `review:hide`, attribué à l’administrateur dans Keycloak.

## Prérequis de démarrage

L’application requiert PostgreSQL, Kafka et un serveur Keycloak configurés. Les propriétés `KEYCLOAK_ISSUER_URI` et `KAFKA_URL` doivent être définies. PostgreSQL utilise par défaut `localhost:5432`, la base `service-request`, l’utilisateur `zlink` et un mot de passe vide; configurez `POSTGRES_HOST`, `APP_POSTGRES_PORT`, `APP_DB_NAME`, `POSTGRES_ADMIN_USER` et `POSTGRES_ADMIN_PASSWORD` selon votre environnement.

## Routes

| Méthode et route | Accès | Description et paramètres | Réponses principales |
|---|---|---|---|
| `GET /service-request/has-active-request?providerId={uuid}&serviceTypeId={uuid}` | JWT utilisateur | Vérifie si le client connecté possède déjà une demande `PENDING` ou `ACCEPTED` pour ce provider et ce type de service. | `200 true` si la création serait bloquée; `200 false` sinon. |
| `POST /service-request` | JWT utilisateur | Crée une demande. Corps `ServiceRequestRegister` : `providerId`, `serviceTypeId` et `phoneNumber` requis; `title`, `description`, `location` optionnels. Le téléphone est un objet `{"phoneNumber":"+237699000000"}`. Un client peut demander un même type à plusieurs prestataires, mais ne peut avoir qu’une demande active à la fois pour le même prestataire et le même type de service. Il peut demander un autre type au même prestataire. | `201 CreationResponse`; `400 SERVICE_REQUEST_400_004` téléphone absent/vide; `403 SERVICE_REQUEST_403_003` prestataire cible non approuvé, `SERVICE_REQUEST_403_006` le prestataire demande à son propre compte, ou `SERVICE_REQUEST_403_007` le demandeur prestataire demande un type qu’il propose; `404 SERVICE_REQUEST_404_002` prestataire introuvable; `409 SERVICE_REQUEST_409_006` demande active déjà existante auprès de ce prestataire pour ce type. |
| `GET /service-request/{serviceRequestId}` | JWT, client propriétaire ou prestataire assigné et `APPROVED` | Lit le détail. Le prestataire ne reçoit le téléphone du client qu’après acceptation (`ACCEPTED`); le client ne reçoit pas ce champ dans cette réponse. | `200 ServiceRequest`; `403 SERVICE_REQUEST_403_005` appelant non associé ou prestataire non approuvé; `404 SERVICE_REQUEST_404_003` demande absente. |
| `PUT /service-request/{serviceRequestId}/accept` | JWT prestataire au statut `APPROVED` | Accepte une demande reçue. Aucun corps. | `204`; `403 SERVICE_REQUEST_403_001` demande assignée à un autre prestataire ou `SERVICE_REQUEST_403_003` prestataire non approuvé; `404 SERVICE_REQUEST_404_003`; `409 SERVICE_REQUEST_409_001`. |
| `PUT /service-request/{serviceRequestId}/reject` | JWT prestataire au statut `APPROVED` | Rejette une demande reçue. Corps `{"reason":"..."}`. | `204`; `403 SERVICE_REQUEST_403_001` ou `SERVICE_REQUEST_403_003`; `404 SERVICE_REQUEST_404_003`; `409 SERVICE_REQUEST_409_001`. |
| `PUT /service-request/{serviceRequestId}/cancel` | JWT client | Annule une demande appartenant au client connecté. Aucun corps. | `204`; `403 SERVICE_REQUEST_403_002`; `404 SERVICE_REQUEST_404_003`; `409 SERVICE_REQUEST_409_001`. |
| `GET /my/service-request` | JWT client | Liste ses demandes. Query : `status` optionnel; `page` (défaut `0`, minimum `0`); `limit` (défaut `10`, de `10` à `100`). | `200 ServiceRequestPaginate`; `400 SERVICE_REQUEST_400_001`. |
| `GET /my/service-request/count` | JWT client | Compte les demandes créées par l’utilisateur connecté. Query : `status` optionnel; sans statut, tous les statuts sont comptés. | `200 CountResponse` (`count`). |
| `GET /my/provider/service-requests` | JWT prestataire approuvé | Liste les demandes reçues. Mêmes paramètres de pagination que ci-dessus. | `200 ServiceRequestPaginate`; `400 SERVICE_REQUEST_400_001`; `403 SERVICE_REQUEST_403_003`. |
| `GET /my/provider/service-requests/count` | JWT prestataire approuvé | Compte les demandes reçues. Query : `status` optionnel; sans statut, tous les statuts sont comptés. | `200 CountResponse` (`count`); `403 SERVICE_REQUEST_403_003`. |
| `GET /me/reviews/count` | JWT prestataire approuvé | Compte ses avis publiés. Query : `rating` optionnel, de 1 à 5. | `200 CountResponse` (`count`); `404 SERVICE_REQUEST_404_002`. |
| `GET /service-provider/{providerId}/reviews/count` | Publique | Compte les avis publiés du prestataire. Query : `rating` optionnel, de 1 à 5. | `200 CountResponse` (`count`); `404 SERVICE_REQUEST_404_002`. |
| `GET /service-request/{serviceRequestId}/follow-up` | JWT client ou prestataire associé et `APPROVED` | Lit l’état bilatéral du suivi et les actions disponibles. | `200 ServiceRequestFollowUp`; `403 SERVICE_REQUEST_403_004` ou `SERVICE_REQUEST_403_005` (dont prestataire non approuvé); `404 SERVICE_REQUEST_404_003` ou `SERVICE_REQUEST_404_004`; `409 SERVICE_REQUEST_409_001`. |
| `PUT /service-request/{serviceRequestId}/follow-up/agreement` | JWT client ou prestataire associé et `APPROVED` | Enregistre la réponse d’accord. Corps `{"answer":"YES"}` ou `{"answer":"NO"}`. | `204`; `403 SERVICE_REQUEST_403_004` ou `SERVICE_REQUEST_403_005` (dont prestataire non approuvé); `404 SERVICE_REQUEST_404_003` ou `SERVICE_REQUEST_404_004`; `409 SERVICE_REQUEST_409_001` ou `SERVICE_REQUEST_409_002`. |
| `PUT /service-request/{serviceRequestId}/follow-up/service-completion` | JWT client ou prestataire associé et `APPROVED` | Déclare si le service est terminé. Même corps que pour l’accord. | `204`; `403 SERVICE_REQUEST_403_004` ou `SERVICE_REQUEST_403_005` (dont prestataire non approuvé); `404 SERVICE_REQUEST_404_003`; `409 SERVICE_REQUEST_409_001`, `SERVICE_REQUEST_409_002` ou `SERVICE_REQUEST_409_003`. |
| `POST /service-request/{serviceRequestId}/review` | JWT client | Publie un avis si le client est éligible. Corps `ReviewRequest`. | `204`; `400 SERVICE_REQUEST_400_002`; `403 SERVICE_REQUEST_403_002`; `404 SERVICE_REQUEST_404_003` ou `SERVICE_REQUEST_404_004`; `409 SERVICE_REQUEST_409_004` ou `SERVICE_REQUEST_409_005`. |
| `GET /service-provider/{providerId}/reviews` | Publique, prestataire au statut `APPROVED` | Liste les avis publics. `providerId` UUID; `limit` optionnel (défaut `10`, de `10` à `100`); `page` optionnel (défaut `0`, minimum `0`). | `200 ProviderReviews`; `400 SERVICE_REQUEST_400_001`; `404 SERVICE_REQUEST_404_002` si le prestataire est absent ou non approuvé. |
| `GET /service-provider/{providerId}/reviews/summary` | Publique, prestataire au statut `APPROVED` | Renvoie la note moyenne, le nombre d’avis et leur distribution. `providerId` UUID. | `200 ReviewSummary`; `404 SERVICE_REQUEST_404_002` si le prestataire est absent ou non approuvé. |
| `GET /me/reviews/summary` | JWT prestataire au statut `APPROVED` | Renvoie les statistiques publiques des avis du prestataire connecté. | `200 ReviewSummary`; `404 SERVICE_REQUEST_404_002` si aucun prestataire approuvé n’est associé au compte. |
| `PUT /reviews/{reviewId}/hide` | JWT avec le scope `review:hide` (administrateur) | Masque un avis. Corps `ReviewModerationRequest` : `reason` requis, longueur de 1 à 2000 caractères. | `204`; `400 SERVICE_REQUEST_400_003`; `404 SERVICE_REQUEST_404_005`. |

## Schémas principaux

### Demandes

`ServiceRequest` contient les identifiants `id`, `userId`, `providerId` et `serviceTypeId`, son `status`, sa date `createdAt`, ainsi que les champs optionnels `title`, `description`, `location`, `phoneNumber`, `updatedAt` et `reason`. `phoneNumber` a la forme `{"phoneNumber":"..."}`. Dans `GET /service-request/{serviceRequestId}`, le client demandeur et le prestataire assigné et approuvé voient chacun le numéro de l’autre si le statut de la demande est `ACCEPTED` ou `COMPLETED`. Pour tous les autres statuts, le champ est absent. Le numéro du client est uniquement celui fourni avec la demande; s’il n’y est pas présent, aucun numéro client n’est renvoyé. Le numéro provider vient du profil de l’utilisateur propriétaire du provider. Les vues paginées ne renvoient pas `phoneNumber`. Les statuts sont `PENDING`, `ACCEPTED`, `REJECTED`, `CANCELLED` et `COMPLETED`. Une demande passe à `COMPLETED` lorsque les deux parties déclarent le service terminé; à ce moment, le user est considéré client du provider.

`ServiceRequestPaginate` contient `serviceRequest` (tableau) et `count` (nombre total d’éléments). La création renvoie `CreationResponse` avec `newId`.

### Suivi

`FollowUpAnswerRequest.answer` vaut `YES` ou `NO`. `ServiceRequestFollowUp` contient les réponses et dates du client et du prestataire, `scheduledAt`, `agreementConfirmedAt`, `completionConfirmedAt`, le statut, ainsi que `canSubmitReview`, `canAnswerAgreement` et `canAnswerCompletion`. `completionConfirmedAt` est renseigné lorsque les deux parties confirment la fin de la prestation. Les réponses et dates peuvent être `null`. Une étape est clôturée après les réponses des deux parties; les réponses ne sont alors plus modifiables.

Les statuts de suivi sont `WAITING_FOR_AGREEMENT`, `AGREEMENT_DISPUTED`, `NO_AGREEMENT`, `WAITING_FOR_COMPLETION`, `COMPLETION_REPORTED_BY_CLIENT`, `COMPLETION_CONFIRMED`, `COMPLETION_DISPUTED` et `NOT_COMPLETED`.

`completionAvailableAt` indique quand la déclaration de fin devient disponible. Après accord des deux parties, cette date est `scheduledAt` si elle est définie; sinon, elle correspond à `agreementConfirmedAt` plus le délai configuré.

### Avis

`ReviewRequest.rating` est un entier de 1 à 5; `comment` est optionnel et limité à 2000 caractères. Un avis public fournit une confirmation parmi `CONFIRMED_BY_BOTH`, `REPORTED_BY_CLIENT` et `CONTESTED_BY_PROVIDER`.

`ReviewSummary` contient `averageRating`, `reviewCount` et les nombres d’avis de une à cinq étoiles.

`CountResponse` contient un seul champ `count` (`int64`). Les routes `/count` renvoient cette réponse; les filtres optionnels `status` (demandes) et `rating` (avis) limitent ce décompte. Sans filtre, le nombre total correspondant est renvoyé.

## Erreurs hors codes métier

Les codes `SERVICE_REQUEST_*` sont les erreurs métier listées dans [`ERROR_CODES.md`](ERROR_CODES.md). Les erreurs de sécurité ou de transport qui ne correspondent pas à une exception métier — par exemple un token absent ou un JSON mal formé — peuvent utiliser le format d’erreur commun sans code `SERVICE_REQUEST_*`.
