# JOUR 3 — Mécanismes d'authentification et concepts avancés

## [3.1 Configuration moderne de Spring Security]()

**SecurityFilterChain :** 
C'est une configuration qui représente une chaîne de filtres de sécurité appliquée aux requêtes HTTP qui correspondent à ses critères.

**en darija :**
>Hiya wa7d chaîne fiha plusieurs filtres de Spring Security. Kol request katmatchi m3a had chaîne, katdouz men les filtres dyalha.

**HttpSecurity :**
C'est un objet fourni par Spring Security qui permet de configurer les mécanismes de sécurité HTTP.

**en darija :**
>HttpSecurity howa l'outil li kansta3mlo bach nconfiguriw sécurité dyal HTTP, b7al authentification, autorisation, CSRF, CORS...

**DSL Lambda :** 
Le DSL Lambda est une manière moderne et concise de configurer Spring Security en utilisant des expressions Lambda Java.

**en darija :**
>DSL Lambda hiya tari9a li kanektbo biha configuration b tari9a mratba w wad7a, bla ma nktbo code twil.

**[authorizeHttpRequests() :]()**
C'est une méthode de **HttpSecurity** qui permet de définir les règles d'autorisation pour les requêtes HTTP.

**en darija :** 
>Hadi hiya li kanhddo biha chkon y9der accéder l chi endpoint, w chno les conditions li khaso yh99.
**Attention : authorizeHttpRequests()** kathdd les règles d'autorisation, machi l'authentification.

**[requestMatchers() : ]()**
Cette méthode permet de spécifier les URL ou les requêtes HTTP auxquelles une règle d'autorisation doit s'appliquer.

**en darija :**
>Kathdd lina achmen endpoint bghina ntb9o 3lih wa7d règle.
[.requestMatchers("/api/admin/**").hasRole("ADMIN")]()

**[csrf()]() :**
CSRF (Cross-Site Request Forgery) est une attaque qui consiste à faire exécuter une action non souhaitée par un utilisateur authentifié, à son insu.

>CSRF hiya wa7d no3 dyal attack. L'attaquant kaykhlli user connecté f chi site ydir action f site akhor bla ma y3ref.

**2. Comment Spring Security protège contre CSRF ?**
>Spring Security utilise un mécanisme appelé **CSRF Token.**\
L'idée : pour les requêtes qui modifient les données (`POST`, `PUT`, `DELETE`...), le serveur exige un token CSRF valide.\
L'attaquant ne peut normalement pas lire ce token depuis un autre site à cause de la politique Same-Origin du navigateur.

**[cors() : ]()**
CORS (Cross-Origin Resource Sharing) est un mécanisme de sécurité du navigateur qui contrôle les requêtes HTTP provenant d'une autre origine.
>CORS kayt7km f wach frontend li kaykhdem f origine mo3ayana y9der ycommunica m3a backend li kaykhdem f origine okhra.

**exemple :**
>   [@Bean\
    public CorsConfigurationSource corsConfigurationSource() {\
> \
    CorsConfiguration config = new CorsConfiguration();\
    config.setAllowedOrigins(
        List.of("http://localhost:4200")
    );\
> \
    config.setAllowedMethods(
        List.of("GET", "POST", "PUT", "DELETE")
    );\
    config.setAllowedHeaders(
        List.of("Authorization", "Content-Type")
    );\
    UrlBasedCorsConfigurationSource source =
        new UrlBasedCorsConfigurationSource();\
    source.registerCorsConfiguration("/**", config);\
> \
    return source;\
    }]()

**sessionManagement() :** est une méthode de **HttpSecurity** qui permet de configurer la gestion des sessions HTTP et la politique de création et d'utilisation des sessions.

>Had méthode katkhallina nthkmo f kifach Spring Security kayt3amel m3a les sessions dyal users.

**Chno hiya Session ?** Session hiya mécanisme kaykhlli serveur y7fed l'état dyal utilisateur bin plusieurs requêtes HTTP.

**Les politiques de session :** 

- `ALWAYS` => Créer toujours une session
- `IF_REQUIRED` => Créer une session si nécessaire
- `NEVER` => Ne pas créer de session, mais utiliser une session existante
- `STATELESS`=> Ne pas créer ni utiliser une session HTTP pour conserver le contexte de sécurité

**[Exemple : API REST avec JWT :]()** Ila EventPro kayst3mel JWT et Stateless Authentication :
>http\
.sessionManagement(session -> session\
.sessionCreationPolicy(SessionCreationPolicy.STATELESS)\
);

**[Exemple : application avec Session :]()** 
>http\
.sessionManagement(session -> session\
.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)\
);


**[httpBasic()]() : est une méthode de configuration de Spring Security qui active l'authentification HTTP Basic**
Hiya wa7d mécanisme d'authentification, fin client kayseft username w password f HTTP Header smito Authorization.
>**GET** /api/events
**Authorization:** Basic dXNlcjpwYXNzd29yZA==

**exceptionHandling() :** est une méthode de configuration de Spring Security qui permet de définir comment gérer les erreurs liées à la sécurité, notamment :
- `AuthenticationException` : l'utilisateur n'est pas authentifié.
- `AccessDeniedException` : l'utilisateur est authentifié, mais il n'a pas les droits nécessaires.
>http.exceptionHandling(exception -> exception\
.authenticationEntryPoint((request, response, ex) ->\
response.sendError(HttpServletResponse.SC_UNAUTHORIZED)\
)\
.accessDeniedHandler((request, response, ex) ->\
response.sendError(HttpServletResponse.SC_FORBIDDEN)\
)\
);

## 3.2. HTTP Basic Authentication
## [3.2.1 — Définition de HTTP Basic Authentication et RFC 7617]()

**[HTTP Basic Authentication]() est un mécanisme d'authentification HTTP qui permet à un client de transmettre son `username` et son `password` au serveur à travers le header Authorization.**
>HTTP Basic howa mécanisme d'authentification. Client kayseft `username` w `password` l serveur f header Authorization.
Mais ma kayseftch les identifiants directement. Kaydir lihom **encodage Base64**.

**exemple**\
``GET /api/events
Authorization: Basic dXNlcjpwYXNzd29yZA==
``

>**[Chno hiya RFC 7617 ?]()**
   RFC 7617 hiya document technique li kaychre7 kifach HTTP Basic Authentication khaso ykhdem.

- **HTTP Basic Authentication** = mécanisme li bghina nesta3mlo.
- **RFC 7617** = document li kay3tina les règles dyal had mécanisme.

**[Donc]()** : 
> >>HTTP Basic howa le mécanisme, w RFC 7617 hiya spécification li kat3ti les règles dyalo.

## [3.2.2 — Fonctionnement du header Authorization]()
Bghina nfahmo kifach client kaywjed username w password bach yseftohom l serveur.

**Étape 1 : 3andna les identifiants :**
>>**username** = user\
**password** = password

**Étape 2 : kanjm3ohom f format wa7ed :**
>>username:password\
> **result =>** user:password

**Étape 3 : Kan encodiw had string b Base64 :**
>>dXNlcjpwYXNzd29yZA==

**Étape 4 : Kanseftoha f HTTP Header :**
>>[Authorization]() : **Basic** dXNlcjpwYXNzd29yZA==
> **restrecture =>** Authorization: Basic `credentials`

- `Authorization` : nom du header.
- `Basic` : schéma d'authentification.
- `credentials` : username et password encodés en Base64.

## [3.2.3 — Encodage et décodage Base64]()

**[Base64]() est un mécanisme d'encodage qui permet de représenter des données sous forme de caractères `ASCII`.**
>[Base64]() hiya tariqa kanbdlo biha représentation dyal les données l format akhor, bach ywelliw caractères li sahlin l transmission.

>>>**[Base64]()** ma kat7mich les identifiants, ghir katbdel représentation dyalhom.
- [Encodage]() : changement de représentation des données.
- [Décodage]() : récupération des données originales.
- [Chiffrement]() : protection des données à l'aide d'une clé.


## [3.2.4 — Rôle de BasicAuthenticationFilter]()
`BasicAuthenticationFilter` est un filtre fourni par Spring Security qui 
extrait les identifiants du header `Authorization` lorsque le schéma 
utilisé est `Basic`, puis déclenche le processus d'authentification.
>Mlli request katwsel l Spring Security, had filter kaychof header Authorization.
Ila l9a Basic, kaydir had les étapes :
>1. Kayakhod les credentials men header.
>2. Kaydecodi Base64.
>3. kaykhrj username w password.
>4. Kaycréé un objet `Authentication`.
>5. Kay3ayet l `AuthenticationManager` bach yverifi les identifiants.

**[Le challenge WWW-Authenticate]()**\
`WWW-Authenticate` est un header HTTP utilisé par le serveur pour indiquer 
au client le mécanisme d'authentification requis.

>Matalan client bgha yaccessi endpoint protégé, walakin ma seft ta credentials.\
Server y9der yrje3 lih :
HTTP/1.1 401 Unauthorized
WWW-Authenticate: Basic realm="EventPro"

## [3.2.5 — Avantages, limites et importance de HTTPS]()
>**1. Avantages de HTTP Basic**
>- Simple à configurer et à utiliser.
>- Supporté par presque tous les clients HTTP.
>- Facile à tester avec Postman ou cURL.
>- Intégré directement dans Spring Security.

>- 2.Limites de HTTP Basic
>- Les identifiants sont envoyés dans chaque requête.
>- Base64 n'est pas un chiffrement.
>- Ma kaynch mécanisme natif dyal expiration des credentials.
>- Ila credentials tsr9o, l'attaquant y9der y3awed yst3melhom.


>**3.Importance de HTTPS** 
HTTPS howa HTTP protégé b TLS.
>**[Kaywfr lina 3 protections principales :]()**
>- Confidentialité : les données transmises sont chiffrées.
>- Intégrité : kay7mi les données men modification pendant transmission.
>- Authentification du serveur : kayverifi identité dyal serveur grâce au certificat TLS.

**Dernier récapitulatif de HTTP Basic Authentication :**
>1. [RFC 7617]() : document li kayhdd les règles de HTTP Basic.
>2. [Authorization]() : header li kayseft fih client les credentials.
>3. [username:password]() : format dyal les identifiants.
>4. [Base64]() : encodage, machi chiffrement.
>5. [BasicAuthenticationFilter]() : kayextracti w kaydecodi les credentials, puis kaydéclenche l'authentification.
>6. [WWW-Authenticate]() : header li kayseft serveur bach ytlb l'authentification.
>7. [HTTPS/TLS]() : kaychfr communication bach y7mi les données pendant transmission.


## 3.3 — Gestion des mots de passe.

## [3.3.1 — PasswordEncoder]()
**est une interface de Spring Security qui définit les méthodes permettant d'encoder un mot de passe et de vérifier un mot de passe saisi avec sa version stockée.**
>**Elle propose principalement deux méthodes :**
>- `encode()` : transforme le mot de passe avant son stockage.
>- `matches()` : vérifie si le mot de passe saisi correspond au mot de passe stocké.

**exemple**
>*`PasswordEncoder encoder = new BCryptPasswordEncoder();`*\
>// Inscription\
>*`String encodedPassword = encoder.encode("password123");`*\
>// Connexion\
>*`boolean isValid = encoder.matches("password123",encodedPassword);`*

>`Important` : matches() ma katdirch déchiffrement. kat3awd t7seb lhash b tariqa adaptée, w kat9aren résultat.

## [3.3.2 — BCryptPasswordEncoder]()
**est une implémentation de l'interface PasswordEncoder fournie par Spring Security. Elle utilise l'algorithme BCrypt pour hacher les mots de passe de manière sécurisée.**

## [3.3.3 — Le salage (Salt)]()
**Le Salt est une valeur aléatoire ajoutée au mot de passe avant son hachage afin que deux mots de passe identiques puissent produire des hashes différents.**

>>**Tkhayel 3andna jouj utilisateurs f EventPro, bjoj 3andhom nafs password :**\
User A : password123\
User B : password123\
Ila hashina les deux passwords bla Salt, [momkin ykono 3andhom nafs hash]().

>>**Important :** [BCrypt]() kaystocki Salt m3a hash f nafs la chaîne. Ma khasnach nkhazno Salt bohdo.

## [3.3.4 — Le facteur de coût (Cost Factor)]()
**Le facteur de coût est un paramètre de BCrypt qui détermine le nombre de calculs nécessaires pour hacher un mot de passe.**
>BCrypt kaykhdem b wa7d niveau dyal difficulté. Had niveau kansmiwh Cost Factor.\
Kolma kanzido Cost Factor, kolma kaywli calcul dyal hash akthar lent, donc kayhtaj ressources akthar.

>**exemple**
>- new BCryptPasswordEncoder(**10**);
>- new BCryptPasswordEncoder(**12**);
>- new BCryptPasswordEncoder(**14**);


## [3.3.5 — Comparaison ``BCrypt``, ``MD5``, ``SHA-256`` et ``Argon2`` :]()


- ``MD5`` : 9dim w rapide bzaaf, attacker y9der yjrb passwords b sor3a.
- ``SHA-256`` : cryptographic hash function, walakin rapide, donc machi idéal bohdo pour les passwords.
- ``BCrypt`` : mkhss l passwords, kayst3mel Salt w Cost Factor.
- ``Argon2`` : algorithme mkhss l passwords, kayst3mel Salt, temps de calcul w mémoire.

>**4. Exemple dans Spring Security**\
   **BCrypt :**\
   @Bean\
   public PasswordEncoder passwordEncoder() {\
   return new BCryptPasswordEncoder(12);\
   }\
>**Argon2 :**\
>@Bean
>public PasswordEncoder passwordEncoder() {
>return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
>}

## [3.3.6 — DelegatingPasswordEncoder]()

**``DelegatingPasswordEncoder`` est une implémentation de ``PasswordEncoder`` qui permet de gérer plusieurs algorithmes de hachage et de reconnaître l'algorithme utilisé pour chaque mot de passe stocké.**
>Tkhayel f EventPro, 3andna des anciens utilisateurs li passwords dyalhom stockés avec ``BCrypt``, w des nouveaux utilisateurs li bghina nkhazno passwords dyalhom avec ``Argon2``.\
Kifach Spring ghay3ref achmen algorithme yst3mel bach yverifi kol password ?\
Hna kayji ``DelegatingPasswordEncoder``

**1. Comment ça fonctionne ?**
   Il utilise un identifiant d'algorithme (ID) ajouté au début du hash.

>Exemple :
{bcrypt}$2a$10$...
{argon2}$argon2id$...
>- ``{bcrypt}`` : kay3ni belli password hashé avec BCrypt.
>- ``{argon2}`` : kay3ni belli password hashé avec Argon2.\
  Mlli user kaydir login, ``DelegatingPasswordEncoder`` kay9ra l'ID w kaykhtar l'algorithme li khaso yverifi password.

>**exemple de configuration :**\
>@Bean\
public PasswordEncoder passwordEncoder() {\
return PasswordEncoderFactories\
.createDelegatingPasswordEncoder();\
}\
``Had configuration katcréé **DelegatingPasswordEncoder**, li kayst3mel **BCrypt** par défaut pour l'encodage dans cette configuration standard, w kay9der yverifi plusieurs formats supportés.``

## [3.3.7 — Bonnes pratiques de stockage des mots de passe]()


- [Ne jamais stocker les mots de passe en clair]() :
Ma nkhznoch password123 directement f PostgreSQL.

- [Utiliser un algorithme adapté]() :
Utiliser BCrypt ou Argon2id, machi MD5 ou SHA-256 seul.

- [Utiliser un Salt unique]() :
Chaque mot de passe hashé khas ykoun 3ando Salt aléatoire.

- [Configurer correctement les paramètres]() :
Choisir un Cost Factor pour BCrypt ou les paramètres mémoire et temps pour Argon2id, selon les performances disponibles.

- [Ne jamais déchiffrer un mot de passe]() :
Le hachage n'est pas réversible. Pour vérifier le mot de passe, utiliser matches().

- [Utiliser HTTPS]() :
Protéger les identifiants pendant leur transmission entre le client et le serveur.




## 3.4 — CSRF et CORS.

## [3.4.1 — CSRF : principe de fonctionnement]()
**``CSRF (Cross-Site Request Forgery)`` est une attaque qui consiste à faire envoyer par le navigateur d'un utilisateur authentifié une requête non désirée vers un site sur lequel il possède déjà une session active.**


## [ — Le rôle de CsrfFilter]()
**``CsrfFilter`` est un filtre fourni par Spring Security qui vérifie la présence et la validité du token CSRF pour les requêtes qui nécessitent cette protection.** 
``CsrfFilter`` howa filter kay7mi application dyalna men CSRF.
Mlli request katwsel, kaychof wach khas token CSRF, w ila khaso kayverifi wach token li ja m3a request valide.
- ``Token valide`` : request katkemel traitement.
- ``Token absent ou invalide`` : Spring Security refuse la request, généralement avec 403 Forbidden.

## [— CSRF Token]()
**Un **CSRF Token** est une valeur secrète, imprévisible et associée à une session ou à un contexte utilisateur, utilisée pour vérifier qu'une requête provient d'une source autorisée.**
Server kaygeneri wa7d token, w kaykhelli client y3awdo m3a les requêtes li khas-ha protection.
Ila attacker bgha yseft request men site akhor, normalement ma kay3refch had token, donc request dyalo katrfd.

## [— Synchronizer Token Pattern]()
**Le Synchronizer Token Pattern est une stratégie de protection CSRF dans laquelle le serveur génère un token associé à la session de l'utilisateur, puis vérifie ce token lors des requêtes sensibles.**

Hadi tariqa bach ntb9o protection CSRF :
- Server kaygeneri token w kayrbto b session.
- Client kayakhod token.
- Client kayseft token m3a POST, PUT, PATCH ou DELETE.
- Server kay9aren token li ja m3a request m3a token li 3ando.
- Ila kaytwaf9o, request katdoz.

## [— Quand désactiver CSRF ?]()
Hadi wa7da men aham les parties f Spring Security, surtout pour notre API EventPro.

**Règle générale :** CSRF doit être activé lorsqu'on utilise une authentification basée sur des cookies envoyés automatiquement par le navigateur.

Mais pour une ``API REST`` ``stateless`` utilisant un ``Bearer Token`` explicitement envoyé dans le header ``Authorization``, on peut généralement désactiver CSRF.

**Cas 1 — Application avec session HTTP **[CSRF activé]()****
>>http\
.csrf(Customizer.withDefaults())\
.sessionManagement(session -> session\
.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)\
);

>Parce que le navigateur envoie automatiquement le cookie JSESSIONID.

**[Cas 2 — API REST avec JWT dans Authorization Header]()**Désactivation généralement appropriée****
>>http\
.csrf(csrf -> csrf.disable())\
.sessionManagement(session -> session\
.sessionCreationPolicy(SessionCreationPolicy.STATELESS)\
);


## [3.4 — CORS : Same-Origin Policy]()
**La Same-Origin Policy (SOP) est une règle de sécurité appliquée par les navigateurs qui 
limite les interactions entre des ressources provenant d'origines différentes.**
Browser kafrd wa7d règle: site ma y9derch automatiquement y9ra2 les réponses dyal site 
akhor ila kano men origins différents, sauf ila serveur autorise had communication avec CORS.

**Fonctionnement de CORS**
CORS (Cross-Origin Resource Sharing) est un mécanisme de sécurité qui permet au serveur d'autoriser certaines origines à accéder à ses ressources.

>**en darija :** navigateur kay7mi l'utilisateur b Same-Origin Policy. Ila Angular bgha y9ra réponse jay mn Spring Boot, khas Spring Boot y3tih l'autorisation via les headers CORS.

**[Preflight Request (OPTIONS)]()**
>9bel ma Angular yseft chi requête particulière l Spring Boot, navigateur kaysewel backend: « Wach had origin, method w headers masmou7 bihom ? »

**Exemple EventPro :**

>>Angular veut envoyer :\
>POST /api/events\
>Origin: http://localhost:4200\
>Authorization: Bearer <token>\
>Content-Type: application/json

Comme cette requête utilise ``Authorization`` et ``application/json``, le navigateur peut envoyer d'abord une requête Preflight :
>OPTIONS /api/events\
>Origin: http://localhost:4200\
>Access-Control-Request-Method: POST\
>Access-Control-Request-Headers: authorization,content-type\
**Le serveur répond avec les autorisations CORS. Si elles sont suffisantes, le navigateur envoie ensuite le vrai POST.**



**[Headers CORS importants]()**
On va retenir les plus importants :
>>Header	Rôle\
``Origin``	Indique l'origine du frontend.\
``Access-Control-Allow-Origin``	Indique les origines autorisées par le serveur.\
``Access-Control-Allow-Methods``	Indique les méthodes HTTP autorisées.\
``Access-Control-Allow-Headers``	Indique les headers que le client peut envoyer.\
``Access-Control-Allow-Credentials``	Indique si les credentials comme les cookies sont autorisés.



>**Exemple :**
>>Spring Boot répond au navigateur :
>>>``Access-Control-Allow-Origin``: http://localhost:4200\
``Access-Control-Allow-Methods``: GET, POST, PUT, DELETE\
``Access-Control-Allow-Headers``: Authorization, Content-Type

**[CorsConfigurationSource]()** 
**``CorsConfigurationSource`` (Interface) permet de fournir à Spring Security la 
configuration CORS à appliquer aux requêtes HTTP.**
>hiya li kat3ti Spring Security les règles dyal CORS, b7al chkon msmoh lih yconnecta, achmen méthodes w headers msmohin.

**exemple config**
>@Bean
>>public CorsConfigurationSource corsConfigurationSource() {
>>>    CorsConfiguration config = new CorsConfiguration();\
    config.setAllowedOrigins(\
        List.of("http://localhost:4200")\
    );\
    config.setAllowedMethods(\
        List.of("GET", "POST", "PUT", "DELETE")\
    );\
    config.setAllowedHeaders(\
        List.of("Authorization", "Content-Type")\
    );\
    UrlBasedCorsConfigurationSource source =
        new UrlBasedCorsConfigurationSource();\
    source.registerCorsConfiguration("/**", config);\
    return source;\
}

**Et dans SecurityFilterChain :**
>http.cors(Customizer.withDefaults());

## 3.5. Gestion des sessions
[3.5.1. HttpSession et cookie JSESSIONID]()

**1.HttpSession**
(Objet de l'API Servlet (Jakarta Servlet)) permet au serveur de conserver des 
informations concernant un utilisateur entre plusieurs requêtes HTTP.
>HTTP normalement stateless, ya3ni kol request bohdha. 
HttpSession katkhalli serveur y7fed chi informations 3la utilisateur, 
bach y3rf belli plusieurs requêtes jayine mn nafs session.


**Cookie JSESSIONID**
(Cookie HTTP de session) est un identifiant généré par le serveur pour 
retrouver la session HTTP d'un utilisateur.
>Le serveur utilise cet identifiant pour retrouver la session correspondante.
>>navigateur ma kay7fedch les données dyal session, kay7fed ghir ID li kaykhelli serveur y3ref achmen session khaso yjib.

[3.5.2. Attributs de sécurité des cookies]()

**1. HttpOnly :** (Attribut de sécurité d'un cookie HTTP)
Empêche JavaScript côté navigateur d'accéder directement au cookie.
>ila cookie fih HttpOnly, JavaScript ma y9derch y9rah b document.cookie. Hada kay9ellal risque dyal vol de cookie via XSS.

**2. Secure :** (Attribut de sécurité d'un cookie HTTP)
Indique au navigateur d'envoyer le cookie uniquement via une connexion HTTPS.
>cookie ma kaytseftch illa f connexion HTTPS, machi HTTP classique



**3. SameSite :** (Attribut de sécurité d'un cookie HTTP)
 Contrôle si le navigateur peut envoyer le cookie dans des requêtes provenant d'un autre site.

>Les trois valeurs principales :
>>Valeur ===============> Signification\
``Strict``==============> Cookie envoyé uniquement dans un contexte same-site.\
``Lax``================> Cookie envoyé dans certains contextes cross-site, notamment les navigations principales sûres.\
``None``===============> Cookie autorisé dans les contextes cross-site ; nécessite Secure.\


**Session Fixation :** l'attaquant kay7awel ykhelli l'utilisateur yconnecta b nafs session ID li l'attaquant 3aref. Ila serveur ma bdelch had ID mn ba3d login, l'attaquant y9der ysta3mel nafs session.
>Protection Spring Security :
>>Spring Security protège contre cette attaque en changeant l'identifiant de session après l'authentification.\
Par exemple, avec le mécanisme ``changeSessionId()``.

**Les mécanismes de protection contre Session Fixation :**
>Spring Security propose plusieurs stratégies :
>>- ``changeSessionId()``	Change l'identifiant de session sans créer une nouvelle session.
>>- ``newSession()``	Crée une nouvelle session sans conserver les anciens attributs de session.
>>- ``migrateSession()``	Crée une nouvelle session et copie les anciens attributs.
>>- ``none()``	Ne prend aucune mesure de protection spécifique.

[La stratégie par défaut dans les configurations modernes de Spring Security avec Servlet 3.1+ est généralement ``changeSessionId()``.]()

## [3.5.5. Remember-Me]()

[Remember-Me (Mécanisme d'authentification persistante)](): permet de maintenir l'authentification d'un utilisateur même après la fermeture du navigateur, généralement grâce à un cookie persistant.
>ila utilisateur coche « Se souvenir de moi », Spring Security kay9der ykhelli l'utilisateur connecté même ila sd navigateur, b cookie persistant.
>>- Remember-Me permet de retrouver une authentification après expiration ou disparition de la session.

[3.5.6. Logout et invalidation des sessions]()

**Logout :** (Mécanisme de déconnexion) 
Le logout permet à un utilisateur de terminer sa session d'authentification.

**Invalidation de session :** (Opération sur HttpSession)
L'invalidation détruit la session HTTP côté serveur et supprime les informations qu'elle contient.
>mlli utilisateur kaydir logout, serveur kay9der yinvalidi session dyalo, ya3ni kaymse7 session mn serveur w ma tb9ach salha.
>>http.logout(logout -> logout\
.logoutUrl("/logout")\
.invalidateHttpSession(true)\
.clearAuthentication(true)\
.deleteCookies("JSESSIONID")\
);
>>- logoutUrl() : définit l'URL de déconnexion.
>>- invalidateHttpSession(true) : invalide la session HTTP.
>>- clearAuthentication(true) : efface l'authentification.
>>- deleteCookies("JSESSIONID") : demande au navigateur de supprimer le cookie.


## [3.5.7. STATEFUL vs STATELESS]()

**1. STATEFUL :**(Architecture de gestion de l'authentification avec état).
Le serveur conserve l'état d'authentification de l'utilisateur entre plusieurs requêtes, généralement dans une HttpSession.
>serveur kay7fed session dyal utilisateur. F chaque requête, navigateur kayseft JSESSIONID bach serveur y3ref utilisateur.

>**Exemple**
>>- Utilisateur se connecte.
>>- Serveur crée une session.
>>- Navigateur reçoit JSESSIONID.
>>- Les prochaines requêtes utilisent ce cookie.

**2. STATELESS** (Architecture de gestion de l'authentification sans session HTTP persistante).
Le serveur ne conserve pas le contexte d'authentification dans une session HTTP entre les requêtes. Chaque requête apporte ses propres informations d'authentification.
>serveur ma kay3tamedch 3la session bach y3ref utilisateur. Kol request khas-ha tjib token dyalha, b7al JWT.

>Configuration Spring Security :
>>.sessionManagement(session ->\
session.sessionCreationPolicy(\
SessionCreationPolicy.STATELESS\
)\
)

>>**Attention :** STATELESS ne signifie pas que ton application ne conserve aucune donnée côté serveur. Elle peut toujours utiliser une base de données, un cache ou d'autres mécanismes.


## 3.6. Form Login.

## [ 3.6.1. Principe de Form Login]()
Form Login (Mécanisme d'authentification basé sur un formulaire HTML) permet à un utilisateur de s'authentifier en saisissant son username et son password dans une page de connexion.

>utilisateur kaydkhol l'application, kayl9a formulaire fih username w password. Kay3merhom w kaydir Login. Spring Security kayt2aked wach les identifiants s7a7.

``DefaultLoginPageGeneratingFilter :`` Filtre Spring Security.Générer et afficher la page de connexion par défaut.

> ila ma 3titinach page login dyalk, Spring Security kaycréé wa7da automatiquement.

## [3.6.2. UsernamePasswordAuthenticationFilter]()
intercepte les requêtes HTTP de connexion contenant le username et le password afin de lancer le processus d'authentification.

>Par défaut, il intercepte :\
``POST /login``\
mlli utilisateur kay3mer formulaire w kaydir Login, navigateur kayseft POST /login. Had filter kaychd had request, kayakhod username w password, w kaybda processus d'authentification

## [3.6.3. AuthenticationManager et DaoAuthenticationProvider]()

**Après avoir récupéré le username et le password, ``UsernamePasswordAuthenticationFilter`` délègue l'authentification à ``AuthenticationManager``.**

>Filter kay3ti les informations l ``AuthenticationManager``, hada kay3ayet l ``DaoAuthenticationProvider``, li kayjib utilisateur mn database w kayverifi password.

- ``AuthenticationManager`` : coordonne le processus.
- ``DaoAuthenticationProvider`` : réalise l'authentification avec les données utilisateur.
- ``UserDetailsService`` : récupère l'utilisateur.
- ``PasswordEncoder`` : vérifie le mot de passe.


## [3.6.4. Création et stockage du SecurityContext]()
**Après une authentification réussie, Spring Security doit conserver l'état d'authentification de l'utilisateur.**

[SecurityContext]() (Objet Spring Security) : Il contient l'objet ``Authentication``, qui représente l'utilisateur authentifié et ses autorités.

[HttpSessionSecurityContextRepository]()
(Implémentation de SecurityContextRepository) : Elle permet de sauvegarder le ``SecurityContext`` dans la ``HttpSession`` et de le récupérer lors des requêtes suivantes.

>mlli utilisateur kayconnecta b succès, Spring Security kay7fed ``SecurityContext`` f session dyalo. F request jaya, kayrje3 yjib had context mn session.

>>[Attention]() : ``SecurityContextHolder`` permet d'accéder au contexte pendant le traitement de la requête. Le repository permet de le sauvegarder et de le retrouver entre les requêtes.


[3.6.5. Génération du cookie JSESSIONID]()
Après l'authentification réussie, si aucune session n'existe, le serveur peut créer une HttpSession.

Le serveur génère alors un identifiant de session et l'envoie au navigateur dans un cookie :
>serveur kaycréé session, kay3tiha ID JSESSIONID l navigateur. F kol request jaya, navigateur kayseft had ID bach serveur y3ref session dyal utilisateur.

[Gestion des erreurs de connexion]()

**Si l'utilisateur saisit un mauvais username ou password :**
- DaoAuthenticationProvider échoue à authentifier l'utilisateur. 
- Une exception d'authentification est déclenchée.
- Spring Security lance le mécanisme d'échec.
- L'utilisateur peut être redirigé vers une page d'erreur de connexion.

[3.6.6. Gestion des redirections]()

Après une tentative de connexion, Spring Security peut rediriger l'utilisateur selon le résultat.

**Il existe quatre mécanismes importants :**

- defaultSuccessUrl() :
Définit l'URL vers laquelle rediriger l'utilisateur après une authentification réussie, par défaut ou systématiquement selon le paramètre alwaysUse.

- failureUrl() :
Définit l'URL vers laquelle rediriger l'utilisateur après un échec d'authentification.

- successHandler() :
Permet de définir un traitement personnalisé après une authentification réussie.

- failureHandler() :
Permet de définir un traitement personnalisé après un échec d'authentification.


>>- ``defaultSuccessUrl()`` → fin login b succès, fin ghadi.
>>- ``failureUrl()`` → login échoué, fin ghadi.
>>- ``successHandler()`` → nta kat7edded chno ytra après succès.
>>- ``failureHandler()`` → nta kat7edded chno ytra après échec.

## [3.6.7. Personnalisation avec loginPage()]()
``loginPage()`` (Méthode de configuration de FormLoginConfigurer) : permet de définir une page de connexion personnalisée au lieu de la page générée automatiquement par Spring Security.

>b default Spring Security kaycréé page login dyalo. Ila bghiti page dyalk, kat3ti lih URL dyalha b loginPage().

**Relation entre Form Login et CSRF**
Form Login utilise généralement une authentification basée sur une session et un cookie.

C'est pourquoi CSRF doit rester activé dans une configuration classique de Form Login.

Le formulaire de connexion doit inclure un token CSRF valide. Spring Security vérifie ce token avant de traiter la requête POST /login.

>hit navigateur kayseft cookie session automatiquement, un site malveillant y9der y7awel yseft request bla ma utilisateur y3ref. CSRF token kay7mi had l'opération.

[3.6.8. Fonctionnement de LogoutFilter]()

**``LogoutFilter`` intercepte les requêtes de déconnexion et déclenche les opérations nécessaires pour terminer l'authentification de l'utilisateur.**

Lors du logout, Spring Security peut :
1. Invalider la HttpSession.
2. Supprimer le SecurityContext.
3. Effacer les informations d'authentification.
4. Supprimer le cookie de session côté navigateur.
5. Rediriger l'utilisateur vers une page de confirmation.
   >LogoutFilter kaychd request dyal logout, kaynahi l'authentification, kaymse7 session w kaynadem les cookies.

## [— 3.6. Form Login]()


## 3.7. Comparaison HTTP Basic et Form Login
**Les deux sont des mécanismes d'authentification, mais leur fonctionnement est différent.**



