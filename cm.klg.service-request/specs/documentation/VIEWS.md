# Vue de lecture — `service-request`

Les vues sont les projections de lecture utilisées par les repositories et les cas d'utilisation. L'API expose une
seule projection, `ServiceRequestView1`, définie dans
[`ServiceRequestViews.java`](../../src/main/java/cm/klg/service_request/application/views/ServiceRequestViews.java).
Elle alimente le détail d'une demande ainsi que les listes de demandes de l'utilisateur courant et du prestataire
courant.

## `ServiceRequestView1`

| Champ               | Type Java                | Champ REST      | Signification                                                   |
|---------------------|--------------------------|-----------------|-----------------------------------------------------------------|
| `id`                | `UUID`                   | `id`            | Identifiant de la demande.                                      |
| `userId`            | `UUID`                   | `userId`        | Identifiant de l'utilisateur ayant créé la demande.             |
| `serviceProviderId` | `UUID`                   | `providerId`    | Identifiant du prestataire destinataire.                        |
| `serviceTypeId`     | `UUID`                   | `serviceTypeId` | Identifiant du type de service demandé.                         |
| `title`             | `String` nullable        | `title`         | Titre de la demande, absent si non renseigné.                   |
| `description`       | `String` nullable        | `description`   | Détails de la demande, absents si non renseignés.               |
| `location`          | `String` nullable        | `location`      | Lieu d'intervention, absent si non renseigné.                   |
| `status`            | `String`                 | `status`        | Statut : `PENDING`, `ACCEPTED`, `REJECTED`, `CANCELLED` ou `COMPLETED`. |
| `reason`            | `String` nullable        | `reason`        | Motif fourni lors du rejet, sinon absent.                       |
| `createdAt`         | `LocalDateTime`          | `createdAt`     | Date de création de la demande.                                 |
| `updatedAt`         | `LocalDateTime` nullable | `updatedAt`     | Date de la dernière transition, absente avant toute transition. |

## Réponses REST associées

- `GET /service-request/{serviceRequestId}` retourne un `ServiceRequestView1` mappé en `ServiceRequest`.
- `GET /my/service-request` et `GET /my/provider/service-requests` retournent chacun une collection de demandes et le
  nombre total correspondant, sous la forme `ServiceRequestPaginate` : `serviceRequest` (liste de `ServiceRequest`) et
  `count`.
- Le DTO REST nomme l'identifiant du prestataire `providerId`, tandis que la projection applicative le nomme
  `serviceProviderId`.
- `GET /my/service-request/count` compte les demandes créées par l'utilisateur connecté; `GET
  /my/provider/service-requests/count` compte celles assignées au prestataire connecté. Les deux routes acceptent le
  filtre optionnel `status`; lorsqu'il est absent, le comptage porte sur tous les statuts.
- Le détail REST `ServiceRequest` expose aussi `phoneNumber` selon les règles d'accès : il n'est renvoyé au prestataire
  qu'après acceptation et n'est pas renvoyé au client dans cette réponse. Ce champ ne fait pas partie de la projection
  `ServiceRequestView1` utilisée pour les listes.

Le contrat des champs REST est défini dans
[`main.yml`](../openapi/inbound/main.yml). Cette vue ne contient aucune information de profil du prestataire ou de
l'utilisateur, ni de données de catalogue; elle ne représente que les champs de demande exposés par le contrat.
