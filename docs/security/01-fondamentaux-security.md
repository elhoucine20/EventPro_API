# Spring Security : Fondamentaux & Basic Authentication

## [1.1. Authentification et autorisation]()

<span style="color: green;">**L'authentification :**</span> est le processus 
de confirmation de l’identité d’un utilisateur. Il s’agit généralement de 
l’étape initiale du processus de sécurité.


<span style="color: green;">**L'autorisation :**</span> est le
processus consistant à donner à un utilisateur l’autorisation d’accéder à un 
ressource basée sur des informations


<span style="color: green;">**Authentification VS Autorisation :**</span> 
L’authentification est un processus pour authentifier un utilisateur, 
c’est-à-dire pour vérifier que quelqu’un est bien celui qu’il prétend être. 
L’autorisation consiste à déterminer le niveau d’accès d’un utilisateur, 
puis à accorder l’accès en fonction de ce niveau.

<span style="color: green;">**HTTP 401 Authentication problem :**</span> **Unauthorized**
signifier que le serveur ne peut pas confirmer ton identité  

<span style="color: green;">**HTTP 403 Authorization problem :**</span> **Forbidden** 
signifier que le serveur connait ton identité, mais l'acces demander n'est pas autorisé .

<span style="color: green;">**Role :**</span> représente le type d'utilisateur dans l'application 
(ADMIN, ORGANIZER, USER).

<span style="color: green;">**Permission :**</span> Permission : représente une action précise qu'un 
utilisateur est autorisé à effectuer (CREATE_EVENT, DELETE_EVENT).

<span style="color: green;">**Authority :**</span> **GrantedAuthority** 
représente une autorité reconnue par spring security.elle peut correspond 
a un role ou a une permission (ROLE_ADMIN, CREATE_EVENT).


<span style="color: green;">**Moindre Privilège :**</span> **Il consiste à donner 
à chaque utilisateur uniquement les permissions nécessaires pour accomplir 
ses tâches, sans lui accorder des privilèges supplémentaires.**
En Darija : kol utilisateur khasso yakhod ghir les permissions li mhtaj f khdmto, machi kolchi.


## [1.2. Principales attaques Web]()

### 1. Brute Force (Force brute)

<span style="color: green;">**Nature :** Une attaque.</span>

**Définition :** Une attaque par force brute est une technique qui consiste à essayer automatiquement un grand nombre de combinaisons de mots de passe jusqu'à trouver le bon.

**En Darija :** L'attaquant kayb9a yjrb bzaf dyal les mots de passe automatiquement 7ta yl9a le mot de passe s7i7.

**Principe de fonctionnement :**
1. L'attaquant cible une page de connexion.
2. Il utilise un programme pour essayer plusieurs mots de passe.
3. Il répète les tentatives jusqu'à trouver le bon mot de passe ou atteindre une limite.

**Exemple dans EventPro :**
Un attaquant essaie automatiquement des milliers de mots de passe sur la page de connexion d'EventPro pour accéder au compte d'un organisateur.

**Risques associés :**
- Accès non autorisé aux comptes utilisateurs.
- Vol de données personnelles.
- Usurpation d'identité.

**Mécanismes de protection :**
- Limiter le nombre de tentatives de connexion.
- Mettre en place un délai temporaire après plusieurs échecs.
- Utiliser un CAPTCHA.
- Activer l'authentification à deux facteurs (MFA).
- Stocker les mots de passe avec un algorithme de hachage sécurisé comme BCrypt ou Argon2.

---

### 2. Cross-Site Scripting (XSS)

<span style="color: red;">**Nature :** Une vulnérabilité de sécurité.</span>

**Définition :** Le XSS est une vulnérabilité qui permet à un attaquant d'injecter du code JavaScript malveillant dans une page web consultée par d'autres utilisateurs.

**En Darija :** L'attaquant kaydkhel code JavaScript khayeb f page web, w had code kayt'exécuta 3nd les utilisateurs li kaydkhlo dik page.

**Principe de fonctionnement :**
1. L'attaquant injecte du code JavaScript malveillant dans un champ de saisie.
2. L'application enregistre ou affiche ce contenu sans protection suffisante.
3. Le navigateur exécute le code lorsqu'un autre utilisateur consulte la page.

**Exemple dans EventPro :**
Un attaquant ajoute un script JavaScript malveillant dans la description d'un événement. Lorsqu'un autre utilisateur consulte cet événement, le script s'exécute dans son navigateur.

**Risques associés :**
- Vol de données accessibles depuis la page.
- Détournement de session dans certaines conditions.
- Modification du contenu affiché.
- Actions malveillantes au nom de l'utilisateur.

**Mécanismes de protection :**
- Valider et nettoyer les données reçues.
- Encoder les données avant de les afficher dans une page HTML.
- Éviter l'utilisation dangereuse de `innerHTML`.
- Mettre en place une Content Security Policy (CSP).
- Utiliser les mécanismes de protection XSS intégrés aux frameworks front-end comme Angular.

---

### 3. Cross-Site Request Forgery (CSRF)

<span style="color: red;">**Nature :** Une attaque.</span>

**Définition :** Le CSRF est une attaque qui consiste à tromper un utilisateur authentifié pour déclencher involontairement des actions sur une application web en utilisant sa session.

**En Darija :** L'attaquant kaystaghl belli user deja connecté f chi site, w kaykhlli navigateur dyalo ysift chi requête bla ma user y3ref wla y'accepter.

**Principe de fonctionnement :**
1. L'utilisateur se connecte à EventPro.
2. Le navigateur conserve son cookie de session.
3. L'utilisateur visite un site malveillant.
4. Ce site déclenche une requête vers EventPro.
5. Si le navigateur envoie automatiquement le cookie et que l'application ne vérifie pas la requête, l'action peut être exécutée.

**Exemple dans EventPro :**
Un organisateur est connecté à EventPro. Il visite ensuite un site malveillant qui déclenche une requête pour supprimer un événement. Si EventPro ne possède pas de protection CSRF adaptée, la suppression peut être effectuée avec sa session.

**Risques associés :**
- Exécution d'actions sans le consentement de l'utilisateur.
- Modification ou suppression de données.
- Réalisation d'opérations non souhaitées au nom de l'utilisateur.

**Mécanismes de protection :**
- Utiliser des jetons CSRF (CSRF Tokens).
- Configurer les cookies avec l'attribut `SameSite`.
- Vérifier les en-têtes `Origin` et `Referer`.
- Activer la protection CSRF de Spring Security lorsque l'application utilise une authentification basée sur les cookies.

---

### 4. Session Fixation (Fixation de session)

<span style="color: red;">**Nature :** Une attaque.</span>

**Définition :** La Session Fixation est une attaque dans laquelle un pirate force une victime à utiliser un identifiant de session qu'il connaît déjà. Après l'authentification, il peut réutiliser cet identifiant pour tenter d'accéder à son compte.

**En Darija :** L'attaquant kay3ti l'utilisateur wa7d Session ID li howa 3arfou mn lwel. L'utilisateur kaydkhol l'application w kaydir Login, walakin l'application katkhlli nafs Session ID. L'attaquant y9der ysta3mlo bach y7awel ydkhol l compte dyalo.

**Principe de fonctionnement :**
1. L'attaquant obtient ou choisit un identifiant de session.
2. Il pousse la victime à utiliser cet identifiant.
3. La victime se connecte à son compte.
4. Si l'application conserve le même identifiant après l'authentification, l'attaquant peut tenter de le réutiliser.

**Exemple dans EventPro :**
Un pirate fait utiliser à un organisateur un identifiant de session qu'il connaît déjà. Après la connexion de l'organisateur, le pirate réutilise cet identifiant pour tenter d'accéder à son compte.

**Risques associés :**
- Prise de contrôle d'une session utilisateur.
- Accès non autorisé aux données personnelles.
- Réalisation d'actions au nom de la victime.

**Mécanismes de protection :**
- Régénérer l'identifiant de session après l'authentification.
- Utiliser la protection contre la fixation de session de Spring Security, par exemple `changeSessionId()`.
- Utiliser HTTPS pour protéger les communications.
- Configurer correctement les cookies de session avec `HttpOnly` et `Secure`.

---

### 5. Session Hijacking (Détournement de session)

<span style="color: red;">**Nature :** Une attaque.</span>

**Définition :** La Session Hijacking est une attaque dans laquelle un pirate vole l'identifiant de session d'un utilisateur authentifié afin de prendre le contrôle de sa session.

**En Darija :** Hiya attaque fin l'attaquant kayser9 Session ID dyal user li deja connecté, w kaysta3mlo bach ywelli kayban l'application b7al ila howa dak user.

**Principe de fonctionnement :**
1. L'utilisateur se connecte à EventPro.
2. Le serveur lui attribue un identifiant de session.
3. L'attaquant réussit à récupérer cet identifiant.
4. Il utilise cet identifiant pour tenter de prendre le contrôle de la session de l'utilisateur.

**Exemple dans EventPro :**
Un organisateur est connecté à EventPro. Un attaquant récupère son identifiant de session à cause d'une communication non sécurisée ou d'un appareil compromis, puis l'utilise pour accéder à son compte.

**Risques associés :**
- Usurpation d'identité.
- Accès non autorisé au compte.
- Consultation ou modification des données.
- Réalisation d'actions sans autorisation.

**Mécanismes de protection :**
- Utiliser HTTPS pour chiffrer les communications.
- Configurer les cookies avec `HttpOnly` et `Secure`.
- Régénérer les identifiants de session après l'authentification.
- Expirer les sessions après une période d'inactivité.
- Invalider la session lors de la déconnexion.

---

### 6. Broken Object Level Authorization (BOLA)

<span style="color: red;">**Nature :** Une vulnérabilité de sécurité liée au contrôle d'autorisation.</span>

**Définition :** BOLA est une vulnérabilité qui permet à un utilisateur d'accéder à une ressource appartenant à un autre utilisateur sans autorisation.

**En Darija :** Hiya faille de sécurité fin user y9der ywsel l données dyal user akhor, ghir b tabdil ID f URL, 7it API ma katverifich wach 3ando l'autorisation.

**Principe de fonctionnement :**
1. Un utilisateur demande une ressource à travers une API.
2. Il modifie l'identifiant de cette ressource dans la requête.
3. L'API ne vérifie pas si cet utilisateur possède le droit d'accéder à cette ressource.
4. L'API retourne les données sans autorisation.

**Exemple dans EventPro :**

Un utilisateur consulte sa réservation :

`GET /api/reservations/101`

Il remplace ensuite l'identifiant `101` par `202` :

`GET /api/reservations/202`

Si l'API retourne la réservation d'un autre utilisateur sans vérifier les droits d'accès, il s'agit d'une vulnérabilité BOLA.

**Risques associés :**
- Accès aux données personnelles d'autres utilisateurs.
- Consultation ou modification des réservations d'autrui.
- Suppression de ressources appartenant à d'autres utilisateurs.
- Fuite de données confidentielles.

**Mécanismes de protection :**
- Vérifier les autorisations pour chaque ressource demandée.
- Vérifier que la ressource appartient bien à l'utilisateur connecté lorsque cela est nécessaire.
- Utiliser les règles d'autorisation de Spring Security.
- Ne jamais se fier uniquement à l'identifiant fourni dans l'URL.
- Effectuer des tests d'autorisation avec plusieurs utilisateurs.

---

### Résumé

| Attaque / Vulnérabilité | Objectif de l'attaquant |
|---|---|
| Brute Force | Deviner un mot de passe. |
| XSS | Injecter du JavaScript malveillant. |
| CSRF | Déclencher une action sans le consentement de l'utilisateur. |
| Session Fixation | Faire utiliser à la victime un identifiant de session connu. |
| Session Hijacking | Voler une session existante. |
| BOLA | Accéder aux ressources d'un autre utilisateur sans autorisation. |

## [1.3. Sécurité des communications]()

### 1. HTTPS (HyperText Transfer Protocol Secure) 
**HTTPS est une version sécurisée du protocole HTTP qui permet de protéger les échanges de données entre un navigateur et un serveur grâce au chiffrement TLS.**
HTTPS howa version sécurisée dyal HTTP, kay7mi les données li katsift bin navigateur w serveur bach may9der 7ta wa7d ytla3 3lihom wla ybdlhom facilement.

###### Exemple dans EventPro : Lorsqu'un utilisateur se connecte à EventPro, HTTPS protège les données envoyées, comme son email et son mot de passe, pendant leur transmission.

### 2.TLS (Transport Layer Security)
**TLS est un protocole cryptographique qui assure la confidentialité, l'intégrité et l'authentification des communications entre deux systèmes.**
En Darija : TLS howa protocole kaychفر les données, kay7miha mn taghyir, w kayverifi belli rak katconnecta m3a serveur s7i7.

###### Exemple dans EventPro : TLS protège les informations échangées entre le navigateur de l'utilisateur et le serveur EventPro contre l'interception et la modification.
###### À retenir : HTTPS utilise TLS pour sécuriser les communications entre le client et le serveur.

<span style="color: green;">**1. Confidentialité (Confidentiality) :**</span>
**La confidentialité garantit que seules les personnes autorisées peuvent accéder aux informations.** Ghir les personnes li 3andhom l'autorisation y9dro ychofو les données. Ay wa7d akhor mamsmohch lih ytl3 3lihom.
###### Exemple dans EventPro : Un utilisateur ne peut consulter que ses propres informations personnelles et ses réservations privées.

<span style="color: green;">**2. Intégrité (Integrity) :**</span>
**L'intégrité garantit que les données ne sont pas modifiées ou supprimées de manière non autorisée.**  En Darija : katdmn belli les données yb9aw kifma tsifto, w ma ytbdlo wla ytms7o bla autorisation
###### Exemple dans EventPro : Exemple dans EventPro : Le prix d'un ticket ne doit pas être modifié par un utilisateur non autorisé pendant une réservation.


<span style="color: green;">**3. Authenticité (Authenticity) :**</span>
**Définition en français : L'authenticité garantit que l'identité d'un utilisateur ou l'origine d'une information est bien celle qu'elle prétend être.**  En Darija : kat2kd  belli user li kaytconnecta howa dak user li kaygol belli howa, w belli les données jayin mn source s7i7a.
###### Exemple dans EventPro : Lorsqu'un organisateur se connecte, EventPro vérifie son identité pour s'assurer qu'il est bien la personne qu'il prétend être.

<span style="color: green;">**HSTS (HTTP Strict Transport Security) :**</span>
**HSTS est un mécanisme de sécurité qui oblige le navigateur à communiquer avec un site web uniquement via HTTPS pendant une période définie.** HSTS howa mécanisme kayjbr navigateur dyalk yst3ml HTTPS bohdo, w maykhalihch yconnecta b HTTP, bach y7mi communication mn les attaques.

<span style="color: green;">**Pourquoi HTTPS est indispensable pour HTTP Basic ? :**</span>

**HTTP** Basic est un mécanisme d'authentification qui transmet le nom d'utilisateur et le mot de passe encodés en Base64 dans chaque requête HTTP.
###### En Darija : HTTP Basic kayseft username w password m3a kol request, walakin kaydir lihom ghir encodage Base64, machi chiffrement. Ay wa7d y9der yintercepti request w yqra les identifiants.

**Pourquoi HTTPS est indispensable ?** HTTPS utilise TLS pour chiffrer les communications entre le client et le serveur. Ainsi, les identifiants envoyés avec HTTP Basic ne peuvent pas être lus facilement par un attaquant qui intercepte les échanges.

- **Sans HTTPS :** un attaquant peut intercepter la requête et récupérer les identifiants.
- **Avec HTTPS :** TLS chiffre la communication et protège ces identifiants pendant leur transmission.


## [1.4. Sécurité des API REST]()

**Pourquoi le frontend ne peut pas assurer seul la sécurité du backend ?** Le frontend ne peut pas assurer seul la sécurité du backend, car les contrôles effectués côté client peuvent être modifiés ou contournés par un attaquant. Le backend doit donc vérifier lui-même les données, l'authentification et les autorisations
###### Frontend howa dakchi li kayban l'utilisateur, walakin l'attaquant y9der ybdel code dyalo, y7yed les validations wla yseft requests directement l'API. 3la hadchi backend khaso yverifi kolchi بوحدو, w mayti9ch f frontend.

> **Exemple dans EventPro :\
> ** Un utilisateur normal ne peut pas supprimer un événement réservé aux administrateurs.\
> Même si le frontend cache le bouton « Supprimer », l'utilisateur peut envoyer directement une requête :\
> **DELETE /api/events/15**\
> Si le backend ne vérifie pas le rôle de l'utilisateur, la suppression peut être effectuée.


<span style="color: red;">**Les risques liés aux appels directs avec Postman et cURL**</span>
**Les appels directs avec Postman et cURL permettent d'envoyer des requêtes directement au backend
sans passer par le frontend. Un attaquant peut ainsi contourner les contrôles effectués uniquement 
côté client.**
###### Postman w cURL kaykhelliw l'utilisateur ysift requests directement l backend bla may7taj frontend. L'attaquant y9der ytجاوز les restrictions li kaynin f frontend, w yjرب ydir des actions mamسموحش lih.

**Principe de fonctionnement :**
> 1. L'attaquant analyse les endpoints de l'API.\
>2. Il utilise Postman ou cURL pour envoyer des requêtes directement au backend.\
>3. Il modifie les paramètres, les identifiants ou les données envoyées.\
>4. Si le backend ne vérifie pas correctement les autorisations, il peut accéder à des ressources ou effectuer des actions non autorisées.\

**Risques associés :**
- Contournement des validations du frontend.
- Accès non autorisé aux données.
- Modification ou suppression de ressources.
- Exploitation des failles d'autorisation comme BOLA.

**Mécanismes de protection :**
- Vérifier les rôles et permissions côté backend avec Spring Security.
- Valider toutes les données reçues côté serveur.
- Vérifier les autorisations pour chaque ressource.
- Ne jamais faire confiance aux données envoyées par le client.
- Protéger les endpoints sensibles.



## [1.3. OWASP API Security Top 10]()
## 1. API1:2023 – Broken Object Level Authorization (BOLA)
**Une vulnérabilité qui permet à un utilisateur d'accéder aux ressources d'un autre utilisateur sans autorisation.**
 User y9der ywsel l données dyal user akhor ghir b tabdil ID f URL, 7it API ma katverifich wach 3ando l'autorisation.

**Exemple dans EventPro :**
###### Un utilisateur modifie /api/reservations/101 en /api/reservations/202 et arrive à consulter la réservation d'un autre utilisateur.
**Risques :**
- Accès non autorisé aux données personnelles.
- Modification ou suppression des ressources d'autres utilisateurs.

**Protection :**
- Vérifier les autorisations pour chaque ressource.
- Vérifier que la ressource appartient à l'utilisateur connecté lorsque nécessaire.

## 2. API2:2023 – Broken Authentication
**Une vulnérabilité qui permet à un attaquant de contourner ou d'exploiter les mécanismes d'authentification pour usurper l'identité d'un utilisateur.**
Hiya faille fin système dyal Login ma kayverifich l'identité dyal user b tari9a sécurisée, w l'attaquant y9der ydkhol l compte dyal chi wa7d akhor.

**Exemple dans EventPro :**
###### Un attaquant récupère un token JWT volé et l'utilise pour accéder au compte d'un organisateur.
**Risques :**
- Usurpation d'identité.
- Accès non autorisé aux comptes.
- Vol de données personnelles.

**Protection :**

- Utiliser une authentification sécurisée.
- Protéger les tokens et vérifier leur signature et leur expiration.
- Utiliser HTTPS.
- Mettre en place une authentification multifacteur (MFA).

## 3. API3:2023 – Broken Object Property Level Authorization
**Une vulnérabilité qui permet à un utilisateur de consulter ou de modifier des propriétés d'un objet auxquelles il ne devrait pas avoir accès.**
Hna mochkil machi f l'accès l'objet kaml, walakin f les informations li dakhel fih. User y9der ychof wla ybdel des propriétés mamsmohch lih.

**Exemple dans EventPro :**
###### Un utilisateur modifie sa requête pour ajouter :
###### "role": "ADMIN"
###### Si le backend accepte cette propriété sans vérifier les autorisations, l'utilisateur peut essayer de devenir administrateur.


**Risques :**

- Modification des rôles et permissions.
- Exposition d'informations sensibles.
- Modification de données importantes.

**Protection :**

- Utiliser des DTO pour contrôler les propriétés modifiables.
- Ne jamais accepter automatiquement toutes les propriétés envoyées par le client.
- Vérifier les autorisations au niveau des propriétés.
- Ignorer les champs sensibles comme role, id ou status lorsqu'ils ne sont pas modifiables par l'utilisateur.

## 4. API4:2023 – Unrestricted Resource Consumption
**Une vulnérabilité qui permet à un attaquant de consommer excessivement les ressources d'une API sans limites suffisantes.**
L'attaquant kayseft bzaf dyal requests l API, w kaysthlk ressources b7al CPU, RAM w bandwidth, 7ta y9der ybt2 wla ystopper serveur.

**Exemple dans EventPro :**
###### Un attaquant envoie des milliers de requêtes simultanées vers l'endpoint de recherche des événements, ce qui surcharge le serveur.

**Risques :**
- Ralentissement de l'application.
- Indisponibilité du serveur (DoS).
- Augmentation des coûts d'infrastructure.

**Protection :**
- Mettre en place un Rate Limiting.
- Limiter la taille des requêtes.
- Limiter le nombre de résultats par page.
- Configurer des délais d'expiration (Timeouts).
- Limiter les ressources consommées par chaque requête.

## 5. API5:2023 – Broken Function Level Authorization

**Une vulnérabilité qui permet à un utilisateur d'accéder à des fonctionnalités qu'il n'est pas autorisé à utiliser.**
User y9der ysta3mel fonction mamsmohach lih, b7al fonction dyal ADMIN, 7it API ma katverifich rôle w permissions dyalo.

**Exemple dans EventPro :**
###### Un utilisateur normal envoie directement une requête :
###### DELETE /api/admin/events/15
###### Si le backend ne vérifie pas qu'il possède le rôle ADMIN, il peut supprimer un événement.

**Risques :**
- Accès aux fonctionnalités administratives.
- Modification ou suppression non autorisée des données.
- Prise de contrôle de certaines fonctionnalités.

**Protection :**
- Utiliser Spring Security.
- Vérifier les rôles et permissions pour chaque endpoint.
- Utiliser @PreAuthorize pour protéger les méthodes sensibles.
- Ne jamais se fier uniquement aux restrictions du frontend.

## 6. API6:2023 – Unrestricted Access to Sensitive Business Flows
**Un risque qui apparaît lorsqu'une fonctionnalité métier sensible peut être utilisée de manière excessive et automatisée sans protection suffisante.**
L'attaquant kaystghl chi fonctionnalité importante f application w kay3awed ysta3melha automatiquement bzzaf, bach ydir darar l business.

###### Un attaquant utilise un script pour réserver automatiquement un très grand nombre de tickets, empêchant les vrais utilisateurs d'acheter leurs billets.

**Risques :**
- Réservation massive de tickets.
- Blocage des disponibilités.
- Perte financière.
- Perturbation de l'activité commerciale.

**Protection :**
- Limiter le nombre de réservations par utilisateur.
- Mettre en place des mécanismes anti-bots.
- Ajouter des CAPTCHA lorsque nécessaire.
- Détecter les comportements anormaux.
- Mettre en place des limites et des règles métier adaptées.


## 7. API7:2023 – Server Side Request Forgery (SSRF)
**Une vulnérabilité qui permet à un attaquant de forcer le serveur à envoyer des requêtes vers des destinations non autorisées.**
L'attaquant kaykhlli serveur dyal application ysift request l adresse howa li kaykhtar, b7al chi serveur interne li normalement ma khasch user ywsel lih.

###### EventPro permet à un organisateur d'importer une image à partir d'une URL. Un attaquant fournit une URL pointant vers un service interne du serveur. Si l'API ne vérifie pas cette URL, le serveur peut envoyer une requête vers ce service.
**Risques :**
- Accès à des ressources internes.
- Exposition d'informations sensibles.
- Accès à des services qui ne sont pas accessibles directement depuis Internet.

**Protection :**
- Valider les URL fournies par les utilisateurs.
- Autoriser uniquement les domaines nécessaires.
- Bloquer les adresses IP internes et privées.
- Configurer des règles réseau pour limiter les connexions sortantes.

## 8. API8:2023 – Security Misconfiguration
**Une vulnérabilité causée par une configuration incorrecte ou insuffisamment sécurisée de l'API ou de son environnement.**
Hiya mouchkil kayw9e3 mlli développeur kayconfiguri application b tari9a ghalta wla kaykhlli paramètres de sécurité désactivés.

###### Le développeur laisse activé un endpoint de debug en production qui affiche des informations techniques sensibles sur le serveur.
**Risques :**
- Exposition d'informations sensibles.
- Accès non autorisé.
- Facilitation d'autres attaques.

- **Protection :**
- Désactiver les endpoints de debug en production.
- Configurer correctement Spring Security.
- Ne pas exposer les messages d'erreur détaillés.
- Protéger les variables d'environnement et les secrets.
- Utiliser des configurations différentes pour le développement et la production.


## 9. API9:2023 – Improper Inventory Management
**Un risque qui apparaît lorsqu'une organisation ne gère pas correctement ses endpoints, ses versions et la documentation de ses API.**
En Darija : Développeur y9der ykhelli API ancienne wla endpoint ma ba9ich مستعمل f production bla ma y7mih. L'attaquant y9der ystghl had endpoints bach ywsel l données.

###### EventPro utilise une ancienne version /api/v1/users qui n'est plus maintenue et qui ne possède pas les mêmes protections que /api/v2/users.
**Risques :**

- Exploitation des anciennes versions d'API.
- Accès à des endpoints oubliés.
- Exposition de données sensibles.

**Protection :**
- Maintenir un inventaire de tous les endpoints.
- Documenter les versions des API.
- Supprimer ou désactiver les anciennes versions inutilisées.
- Protéger les endpoints de test et de debug.
- Effectuer des audits réguliers.


## 10. API10:2023 – Unsafe Consumption of APIs
**Un risque qui apparaît lorsqu'une application fait confiance aux données reçues d'API externes sans les vérifier correctement.**
En Darija : Application dyalk kat3ayet l API externe bach tjib données, walakin kat9bel dakchi li jat bla ma tverifi wach sécurisé wla s7i7. Ila API externe fiha données malveillantes, y9dro y2atro 3la application dyalk.

###### EventPro utilise une API externe pour récupérer les informations d'un paiement. Si l'application accepte directement les données reçues sans vérifier leur authenticité et leur validité, un attaquant peut exploiter cette faiblesse.

**Risques :**
- Réception de données malveillantes.
- Manipulation des informations.
- Exécution de traitements incorrects.
- Compromission de l'application.

**Protection :**
- Valider les données reçues des API externes.
- Utiliser HTTPS pour les communications.
- Vérifier l'authenticité des réponses.
- Gérer correctement les erreurs et les délais d'attente.
- Ne jamais faire confiance automatiquement aux API externes.


###  **Defense in Depth (Défense en profondeur).**
**La défense en profondeur est une stratégie de sécurité qui consiste à mettre en place plusieurs couches de protection afin d'empêcher une attaque ou de limiter ses conséquences si une protection échoue.**
Hiya stratégie fin kandiro plusieurs couches de protection f application dyalna. Ila l'attaquant 9der ydouz mn wa7d couche, kayl9a couche khra kat7mina. Ma kan3tamdouch 3la protection wa7da.

**Exemple dans EventPro :**
> Pour protéger l'accès aux comptes utilisateurs, EventPro utilise plusieurs couches :
> 1. Frontend : Validation des formulaires avant l'envoi.
> 2. Backend : Validation des données reçues.
> 3. Authentification : Vérification de l'identité avec JWT.
> 4. Autorisation : Vérification des rôles et permissions avec Spring Security.
> 5. Communication : Utilisation de HTTPS pour protéger les échanges.
> 6. Base de données : Protection des données et limitation des accès.

**Risques évités ou réduits :**
> - Accès non autorisé aux comptes.
> - Vol ou modification des données.
> - Exploitation des vulnérabilités.
> - Compromission complète de l'application.




