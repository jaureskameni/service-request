# Flow des réponses de suivi

## En une phrase

Le suivi contient **deux décisions bilatérales distinctes** : d’abord confirmer l’accord entre le client et le provider, puis confirmer que le travail est terminé.

```mermaid
flowchart TD
    A[Demande acceptée<br/>un suivi existe] --> B[Client ou provider répond à l’accord]
    B --> C{Les deux ont répondu OUI ?}
    C -- Pas encore --> D[On attend l'autre réponse]
    D --> B
    C -- Non --> E[Accord refusé ou contesté<br/>pas de confirmation d'accord]
    C -- Oui --> F[Accord confirmé<br/>agreementConfirmedAt est défini]
    F --> I[Après la date prévue ou le délai configuré<br/>client ou provider répond à la fin du travail]
    I --> J{Les deux ont répondu OUI ?}
    J -- Pas encore --> K[On attend l'autre réponse]
    K --> I
    J -- Non --> L[Travail non confirmé comme terminé<br/>ou situation contestée]
    J -- Oui --> M[completionConfirmedAt est enregistré<br/>demande COMPLETED]
    M --> N[Le client est considéré client du provider]
```

## Analogie : choisir un plombier

Imagine que tu contactes quatre plombiers pour le même problème.

1. **Accord** : tu confirmes avec un plombier que vous allez travailler ensemble. Les autres demandes restent actives, ce qui permet d’organiser plusieurs prestations en parallèle.
2. **Prestation terminée** : après le travail, toi et le plombier confirmez chacun que la prestation est terminée. La demande passe alors à `COMPLETED`. C’est cette confirmation des deux côtés qui marque le client comme client de ce provider.

Donc, **dire “oui, on se met d’accord” ne veut pas encore dire “le travail est fini”**.

## Qui fait quoi dans le code ?

Les deux personnes impliquées peuvent répondre : le **client** ou le **provider lié à la demande**. Le domaine détermine de quel côté vient la réponse.

### Réponse à l’accord

`AnswerServiceRequestAgreementUseCase.execute` coordonne le travail : il charge la demande et son provider, demande à `ServiceRequest.answerAgreement(...)` d’appliquer la réponse, puis sauvegarde la demande modifiée.

La règle métier est dans l’agrégat `ServiceRequest` : il délègue le suivi à `ServiceRequestFollowUp`. Quand les deux réponses d’accord sont `YES`, `agreementConfirmedAt` est renseigné. Les autres demandes restent actives.

### Réponse à la fin de la prestation

`AnswerServiceRequestCompletionUseCase.execute` charge la demande, valide qui répond, puis appelle `ServiceRequest.answerCompletion(...)`. Le suivi vérifie que l’accord a bien été confirmé par les deux parties et que le délai ou la date prévue permet de répondre.

La demande passe à `COMPLETED` seulement quand **les deux réponses de fin de prestation sont `YES`**. À l’arrivée de la deuxième réponse, `completionConfirmedAt` mémorise l’heure de confirmation bilatérale. Une seule réponse positive ne suffit pas.

## À retenir

| Étape | Réponses nécessaires | Effet |
|---|---|---|
| Accord | Client `YES` + provider `YES` | Accord confirmé; les autres demandes restent actives |
| Fin de prestation | Client `YES` + provider `YES` | Demande `COMPLETED` et relation client-provider confirmée |

Les méthodes nombreuses se rangent donc en trois rôles : le **use case** orchestre chargements et sauvegardes, `ServiceRequest` porte les règles métier, et `ServiceRequestFollowUp` garde les réponses et leur état.

## Rôle détaillé des méthodes du domaine

Voici le parcours de l’appel, puis le rôle de chaque méthode du domaine qu’il traverse. Les méthodes privées sont incluses aussi : elles portent les petits contrôles qui rendent le parcours moins visible quand on lit le code.

### 1. Accord : du use case vers l’agrégat

Dans `AnswerServiceRequestAgreementUseCase.execute`, l’appel métier arrive ici :

```text
ServiceRequest.answerAgreement(userId, serviceProvider, answer)
```

Cette méthode de `ServiceRequest` vérifie le rôle de la personne puis enregistre sa réponse :

1. `ensureProviderOwnerIsNotClient(serviceProvider.getUserId())` vérifie que le même compte n’est pas à la fois client et propriétaire du provider.
2. `getProviderIdIfUserCanActAsProvider(serviceProvider, userId)` renvoie l’identifiant du provider seulement si le compte répondant est bien son propriétaire et que le provider est approuvé. Sinon, il renvoie `ServiceProviderId.NULL`.
3. `answerAgreement(userId, providerId, answer)` identifie la partie qui répond et transmet la réponse au suivi.

L’autre surcharge `answerAgreement(userId, providerId, answer)` appelle `involvedFollowUpParty(...)`, demande au suivi d’enregistrer la réponse, puis met à jour `updatedAt`. Aucune autre demande n’est modifiée.

### 2. Identifier et autoriser la partie qui répond

- **`involvedFollowUpParty(userId, providerId)`** — vérifie que la demande est `ACCEPTED` ou `COMPLETED`, puis détermine si le compte est le client ou le provider de cette demande. Si personne ne correspond, elle lève l’exception adaptée.
- **`getProviderIdIfUserCanActAsProvider(provider, userId)`** — ne reconnaît le répondant comme provider que si le provider est approuvé et appartient à ce compte. La réponse peut toujours être reconnue comme venant du client par `involvedFollowUpParty`.
- **`ensureProviderOwnerIsNotClient(userId)`** — empêche le propriétaire du provider de répondre aussi en tant que client de sa propre demande.
- **`existingFollowUp()`** — refuse de continuer si la demande n’a pas de suivi; sinon, retourne le suivi attaché à la demande.

Ces méthodes servent à identifier **qui parle** et **sur quel suivi**. Elles ne décident pas à elles seules si le travail est terminé.

### 3. Enregistrer les réponses dans `ServiceRequestFollowUp`

#### Création et restauration

- **`start()`** — crée un suivi neuf avec un identifiant généré. Les réponses des deux étapes et leurs dates sont vides.
- **`empty(id)`** *(privée)* — construit cet état vide. Elle est utilisée par `start()` et pour la valeur sentinelle `NULL`.
- **`reconstitute(...)`** — reconstruit un suivi existant à partir des réponses et dates déjà stockées. La persistance l’utilise au chargement; elle ne fait pas progresser le processus.
- **Le constructeur privé** — rassemble l’identifiant, les deux groupes de réponses, la date prévue et la date de confirmation de l’accord. On ne crée pas directement le suivi depuis l’extérieur : on passe par `start()` ou `reconstitute()`.

#### Première étape : accord

- **`answerAgreement(party, answer)`** *(package-private)* — vérifie que l’étape est encore ouverte avec `requireOpenStage`, crée l’horodatage, remplace la réponse de la partie correspondante via `BilateralAnswers.withAnswer`, puis inscrit `agreementConfirmedAt` si les deux réponses sont `YES`.
- **`bothPartiesAnsweredYes()`** *(package-private)* — vérifie que les deux réponses à l’accord sont `YES`. Ce test sert aussi de garde avant les réponses de fin.

À noter : `agreementConfirmedAt` est une date qui mémorise la confirmation bilatérale. Elle n’est pas la date de fin de prestation.

#### Deuxième étape : fin du travail

- **`answerCompletion(party, answer, completionDelay)`** *(package-private)* — vérifie que cette étape est ouverte, que les deux réponses à l’accord sont `YES` et que la date d’ouverture est atteinte. Ensuite, elle enregistre la réponse et sa date. Elle ne change pas le statut de la demande par elle-même.
- Quand `answerCompletion` enregistre le deuxième `YES`, elle pose aussi `completionConfirmedAt` à l’heure de cette réponse. C’est l’instant précis où les deux confirmations existent.
- **`completionResponseWindowStartsAt(completionDelay)`** *(privée)* — renvoie la date à partir de laquelle les réponses de fin sont possibles : `scheduledAt` si une date de prestation est fixée, sinon `agreementConfirmedAt + completionDelay`. Renvoie une date nulle tant que les deux réponses à l’accord ne sont pas `YES`.

C’est ensuite **`ServiceRequest.answerCompletion(...)`** qui regarde les deux réponses enregistrées. Si elles sont toutes deux `YES`, l’entité demande passe à `COMPLETED` et met à jour `updatedAt`.

#### Actions, état et lecture

- **`availableActionsFor(party, completionDelay, reviewAlreadyExists)`** *(package-private)* — fabrique le résumé des actions disponibles pour l’écran : répondre à l’accord, répondre à la fin, envoyer un avis, et date d’ouverture de la fin. Il ne modifie pas le suivi.
- **`isReviewEligible()`** — vérifie si le client a répondu `YES` à la fin. C’est une condition d’éligibilité à un avis; ce n’est pas la confirmation bilatérale qui fait passer la demande à `COMPLETED`.
- **`followUpStatus()`** — calcule l’état courant du suivi. Avant confirmation de l’accord, distingue l’attente, le refus commun et les réponses opposées. Après confirmation, deux `YES` donnent `COMPLETION_CONFIRMED`, deux `NO` donnent `NOT_COMPLETED`, deux réponses différentes donnent `COMPLETION_DISPUTED`; avec une réponse manquante, le suivi attend, sauf si le client a déjà signalé la fin (`COMPLETION_REPORTED_BY_CLIENT`).
- **`isNull()`** — indique si l’objet est la sentinelle `ServiceRequestFollowUp.NULL`, c’est-à-dire l’absence de suivi.
- **`requireOpenStage(answer, answers)`** *(privée)* — garde commune aux deux étapes : rejette l’absence de suivi, une réponse `NULL`, ou une étape déjà close. Cela empêche de répondre deux fois à une étape terminée.

Les getters (`getClientAgreement`, `getProviderAgreement`, leurs dates, `getScheduledAt`, `getAgreementConfirmedAt`, les réponses de fin et leurs dates, `getCompletionConfirmedAt`, ainsi que `getId`) servent à lire l’état pour la persistance ou la réponse REST. Ils ne changent rien au processus.

### 4. Le petit objet `BilateralAnswers`

`BilateralAnswers` contient les réponses client/provider et leurs dates pour **une seule étape**. Le suivi en possède deux : `agreement` et `completion`.

- **`withAnswer(party, answer, at)`** — retourne une nouvelle valeur avec la réponse et la date de la partie qui vient de répondre; conserve celles de l’autre partie.
- **`isClosed()`** — vrai quand les deux parties ont répondu, peu importe `YES` ou `NO`.
- **`bothYes()`** — vrai seulement si les deux réponses sont `YES`.
- **`EMPTY`** — état initial où les deux réponses et dates valent `NULL`.

C’est cette petite valeur qui évite de répéter la même mécanique client/provider séparément pour l’accord et la fin.

### 5. Annulation manuelle

La confirmation d’un accord ne déclenche pas d’annulation automatique. Le client peut toujours annuler une demande manuellement; cette action suit son propre use case et peut émettre un événement d’annulation.
