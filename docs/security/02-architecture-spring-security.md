  

# 2.1. Architecture des filtres
### [1. Premier composant : DelegatingFilterProxy]()
**c'est un Filter qui fait le lien entre le serveur web (comme Tomcat) et Spring Security.**
Mlli katwsel request HTTP l Tomcat, DelegatingFilterProxy kayakhod had request w kaywajjehha l Spring Security bach tbda les vérifications de sécurité.\
**=> Tomcat -> DelegatingFilterProxy -> Spring Security**

### [2. FilterChainProxy]()
**un Filter responsable de gérer les chaînes de filtres Spring Security.**
Howa li kaychouf request li wslat lih, w kaykhtar achmen SecurityFilterChain khas tkhdm 3liha.

**=> DelegatingFilterProxy -> FilterChainProxy (Kaykhtar la chaîne adaptée) -> SecurityFilterChain**

## [3. SecurityFilterChain]()
**une chaîne qui contient plusieurs filtres de sécurité et définit comment les requêtes doivent être contrôlées**
Hiya dakchi li kaykoun dakhel FilterChainProxy kaykhtarha. Katkon fiha plusieurs filters, kol wahed 3ando mission dyalo.

**Exemple :**
- Filter pour l'authentification.
- Filter pour gérer les erreurs de sécurité.
- Filter pour vérifier les autorisations.

**FilterChainProxy → choisit → SecurityFilterChain → contient → plusieurs Filters.**
**FilterChainProxy Choisit la chaîne adaptée -> SecurityFilterChain ->Filter 1 -> Filter 2 -> Filter 3 -> Controller**

## [4. BasicAuthenticationFilter]()
**C'est un Filter de Spring Security responsable de l'authentification HTTP Basic**
had filter kayqelleb f request 3la username w password f Authorization header, ila l9ahom kaybda yverifi l'identité dyal user.

## [5. UsernamePasswordAuthenticationFilter]()
**C'est un Filter responsable de l'authentification avec username et password, généralement via un formulaire Login.**
Kayst9bel les informations de connexion envoyées par l'utilisateur, puis kaylancer le processus d'authentification.

- BasicAuthenticationFilter → kayqra credentials men HTTP Basic header.
- UsernamePasswordAuthenticationFilter → kaytraiti username/password men formulaire Login.


## [6. ExceptionTranslationFilter]()
**C'est un Filter responsable de gérer les exceptions liées à la sécurité**
B Darija: ila chi filter akhor l9a mochkil f sécurité, had filter kayt3amel m3a had l'exception w kay7awelha l réponse HTTP appropriée.

**Exemple f EventPro:**
- Utilisateur non connecté kay7awel ywsal l'endpoint protégé → 401 Unauthorized.
- Utilisateur connecté walakin ma3andouch les droits → 403 Forbidden.

## [7. AuthorizationFilter]()
**C'est un Filter responsable de vérifier les autorisations d'accès aux ressources**
Kaychof wach l'utilisateur 3ando les droits nécessaires bach yaccessi endpoint demandé.

# 2.2. Architecture de l'authentification
## [1. Authentication]()
**C'est une interface de Spring Security qui représente les informations d'authentification d'un utilisateur.**
hiya wahed l'objet kaymattel l'utilisateur f processus d'authentification
Kat7mel plusieurs informations, notamment:
- **Principal** → chkon howa l'utilisateur (identité). -> un objet représentant l'identité -> comme email
- **Credentials** → les informations d'authentification, généralement password. -> un objet, souvent une chaîne de caractères -> comme password 
- **Authorities** → les rôles et permissions dyal l'utilisateur.-> une collection de GrantedAuthority -> comme role 
- **Authenticated** → wach l'utilisateur authentifié ou mazal.-> un booléen (true / false).

**GrantedAuthority : **

 **exemple**

 Utilisateur kaydkhel:
- Email: user@gmail.com
- Password: 123456

Spring Security kaycréé un objet Authentication bach yrepresenti had tentative d'authentification.
Mlli l'authentification katnaja7, l'objet kayweli kay3kes l'identité authentifiée dyal user, m3a authorities dyalo.

**Filter → Authentication (non authentifié) → Provider(DaoAuthenticationProvider) → Authentication (authentifié)**


## [2. AuthenticationManager]()
**C'est une interface de Spring Security responsable de coordonner le processus d'authentification.**
Mlli Filter kaycréé l'objet **Authentication** (non authentifié), kay3tih l **AuthenticationManager** bach ybda processus de vérification.

**AuthenticationManager** kaydelegui had l'opération l'un des **AuthenticationProvider** appropriés.

**AuthenticationManager = le coordinateur du processus d'authentification.**

## [3. ProviderManager]()
C'est l'implémentation principale de l'interface **"AuthenticationManager"**
F Spring Security, AuthenticationManager hiya interface, w ProviderManager howa une classe qui l'implémente.

**darija**
Kayst9bl l'objet Authentication, puis kayjrb les AuthenticationProvider disponibles bach yl9a Provider li y9der ytraiti had type d'authentification.

## [4. AuthenticationProvider]()
**C'est une interface de Spring Security responsable de réaliser l'authentification d'un utilisateur.**
Kayakhod l'objet **Authentication** li fih les credentials, kayverifi l'identité dyal user, 
puis kayretourni un **Authentication** authentifié si la vérification réussit.

AuthenticationManager --> ProviderManager --> AuthenticationProvider --> Vérification

## [5. DaoAuthenticationProvider]()
C'est une classe qui implémente **AuthenticationProvider**
Katkhdem avec **UserDetailsService** bach tjib les informations dyal user 
men la base de données, puis katverifi password avec **PasswordEncoder**.

**exemple**

1. User kaydkhel email/password.
2. DaoAuthenticationProvider kaytlb les donnees dyal user.
3. Kayverifi password.
4. Ila kolchi true، kayretourni **Authentication** authentifié.
5.Ila les informations incorrectes, kaylancer une exception d'authentification

**DaoAuthenticationProvider** = implémentation concrète de **AuthenticationProvider** pour l'authentification avec username/password.

## [6. UserDetailsService]()
**C'est une interface de Spring Security responsable de 
charger les informations d'un utilisateur à partir de son username.**
Mlli DaoAuthenticationProvider bgha yverifi l'identité dyal user, kay3ayet l UserDetailsService bach yjib les informations dyalo men la source de données (généralement Database).

**exemple**

Un utilisateur kaydkhel:
- Email : user@gmail.com
- Password : 123456

  Le processus:
1. **DaoAuthenticationProvider** kay3ayet l **UserDetailsService**.
2. **UserDetailsService** kay9elleb 3la user b email f database.
3. Ila l9ah, kayreturni les informations dyalo.
4. **DaoAuthenticationProvider** kaykml vérification dyal password.

## [7. UserDetails]()
**C'est une interface qui représente les informations d'un utilisateur dans Spring Security.**

chno kaydiir : 

**UserDetailsService** kayjib user men database, puis kayreturni un objet qui implémente **UserDetails**.
Had l'objet kay7mel notamment :
- **Username** → identifiant dyal user.
- **Password** → password encodé.
- **Authorities** → rôles et permissions.
- **AccountNonExpired** → wach compte mazal valide.
- **AccountNonLocked** → wach compte ma bloquéch.
- **Enabled** → wach compte activé.

## [8. PasswordEncoder]()
**C'est une interface de Spring Security responsable de l'encodage et de la vérification des mots de passe.**
F database, ma khasnach nkhazno password en clair (plain text). Khasna nkhaznoh sous forme de hash.

**PasswordEncoder** kaywfr deux opérations importantes :
- **encode()** → kaytransformi password l hash.
- **matches()** → kayverifi wach password li dkhel user kaymatchi hash li stocké f database.

**exemple**

Lors de l'inscription :

L'utilisateur kaydkhel: **123456**

Spring Security kayencode had password avant stockage: $2a$10$...

Lors de la connexion :
1. User kaydkhel 123456.
2. **DaoAuthenticationProvider** kayst3mel **PasswordEncoder.matches()**.
3. Kay9aren password li dkhel user m3a hash li f database.
4. Ila kaymatchiw → authentification réussie.
   
**Important Hashing machi encryption. Ma kan9droch nrj3o hash l password original.**

## [9. SecurityContextHolder]()
**C'est une classe de Spring Security qui permet de conserver le contexte de sécurité de l'utilisateur courant.**
Mlli authentification katnaja7, Spring Security kay7et l'objet **Authentication** authentifié f **SecurityContext**, li kayt7fed f **SecurityContextHolder**.

B had tariqa, les autres parties de l'application y9dro y3rfo chkon howa 
l'utilisateur connecté w chno les authorities dyalo.

**exemple**

Un utilisateur authentifié avec :
- **Email** : user@gmail.com
- **Role** : ROLE_USER

  Spring Security kay7et **Authentication** dyalo f **SecurityContextHolder**.

Mora, ila Controller bgha y3rf chkon howa user connecté, y9der yjib **Authentication** men **SecurityContextHolder**.

**Remarque** : par défaut, Spring Security kayst3mel **ThreadLocal** bach kol thread ykoun 3ando contexte dyal sécurité dyalo.


# 2.3 — Gestion des rôles et authorities
**Maintenant, nous allons apprendre comment Spring Security gère les droits d'accès de cet utilisateur.**

## [2.3.1 — La notion de Role]()
**Un Role est un rôle qui représente le niveau de responsabilité d'un utilisateur dans une application. 
Il permet de regrouper plusieurs droits selon le profil de l'utilisateur.**
Role howa wa7d le profil kayhdd chno l'utilisateur y9der ydir f l'application.


## [2.3.2 — GrantedAuthority]()
**GrantedAuthority est une interface Spring Security qui représente une autorité (un droit) accordée à un utilisateur.
Spring Security utilise ces autorités pour décider si un utilisateur peut accéder à une ressource.**

**GrantedAuthority** katkhli Spring Security y3rf les rôles w les permissions li 3and user, bach y9rr wach ysmh lih ydkhol l chi endpoint ola la.

## [2.3.3 — Le préfixe ROLE_]()
**ROLE_** est un préfixe conventionnel utilisé par Spring Security pour identifier les autorités qui représentent des rôles.

**ROLE_** howa wa7d prefix kanzidouh 9bel smit role bach Spring Security y3ref belli had **GrantedAuthority** katmattel un rôle.

**Remarque**

- **hasRole("ADMIN")** → Spring ajoute **ROLE_** par default.
- **hasAuthority("ROLE_ADMIN")** → tu écris l'autorité complète.

## [2.3.4 — Différence entre hasRole() et hasAuthority()]()

.requestMatchers("/api/admin/**").hasRole("ADMIN")

.requestMatchers("/api/events/**").hasAuthority("EVENT_CREATE")


- La première règle vérifie le rôle ADMIN.
- La deuxième vérifie une permission précise : créer un événement.

## [2.3.5 — Mapping des rôles dans EventPro]()
**Le mapping des rôles consiste à associer chaque rôle aux fonctionnalités et aux ressources auxquelles il peut accéder.**
Daba khasna nhddo f EventPro kol role chno y9der ydir, w chno ma y9derch ydir.

- .requestMatchers("/api/admin/**")
.hasRole("ADMIN")
- .requestMatchers("/api/organizer/**")
.hasAnyRole("ADMIN", "ORGANIZER")
- .requestMatchers("/api/events/**")
.hasAnyRole("ADMIN", "ORGANIZER", "USER")

# 2.4 — Évolution de la configuration Spring Security

## [2.4.1 — L'ancienne configuration : WebSecurityConfigurerAdapter]()
**WebSecurityConfigurerAdapter** est une classe abstraite fournie par Spring 
Security. Elle permettait aux développeurs de personnaliser la configuration 
de sécurité en utilisant l'héritage (extends).

**en darija**
Spring Security kan kay3tina wa7d class wajda smitha **WebSecurityConfigurerAdapter**.
7na kancréew class dyalna SecurityConfig, w kandiro extends bach nwertho menha.
Mn be3d, kan3awdo nktbo method configure() bach n7eddo les règles de sécurité dyal application.

**exemple**

>@Configuration\
>@EnableWebSecurity\
public class SecurityConfig extends WebSecurityConfigurerAdapter {
> 
>    @Override\
>    protected void configure(HttpSecurity http) throws Exception {
>        **http**\
>            **.authorizeRequests()**\
>            **.antMatchers("/api/public/...").permitAll()**\
>            **.antMatchers("/api/admin/...").hasRole("ADMIN")**\
>           **.anyRequest().authenticated();**\
>    }\
>}

## [2.4.2 — Dépréciation et suppression]()

**C'est quoi Deprecated ?**
: une classe ou une méthode dépréciée est toujours disponible, 
mais son utilisation est déconseillée. Le framework propose 
généralement une nouvelle approche.


> **Deprecated** \
kat3ni belli Spring ba9a katwfr  had class, walakin ma b9atch katnsa7na
nesta3mloha, 7it kayna tariqa jdida.

- Spring Security 5.7 : [**WebSecurityConfigurerAdapter** devient deprecated.]()
- Spring Security 6.0 : [la classe est supprimée.]()

>**Pourquoi ce changement ?** :
Spring Security a adopté une configuration plus flexible basée sur les Beans, sans obliger le développeur à utiliser l'héritage (extends).

## [2.4.3 — La configuration moderne avec SecurityFilterChain]()

L'idée principale : au lieu de faire **extends WebSecurityConfigurerAdapter**, 
on crée une méthode qui retourne un objet **SecurityFilterChain**.

**exemple**
>@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/public/**").permitAll()
            .requestMatchers("/api/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated()
        );

        return http.build();
    }
    }

## [2.4.4. Comparer les deux approches avec des exemples de code.]()

**Les deux approches permettent de configurer les mêmes règles d'autorisation (`permitAll()`, `hasRole()`, `authenticated()`).**

La différence réside dans la manière de configurer Spring Security :

- **Ancienne approche :** on utilisait l'héritage avec `WebSecurityConfigurerAdapter` et on redéfinissait la méthode `configure(HttpSecurity http)`.
- **Nouvelle approche :** on utilise une méthode annotée avec `@Bean` qui retourne un objet `SecurityFilterChain`, sans avoir besoin d'héritage.


# 2.5. Traitement d'une requête HTTP sécurisée (Schéma obligatoire)

**Client HTTP** [==>]() **Tomcat / Servlet Container** [==>]() `DelegatingFilterProxy` [==>]()
`FilterChainProxy` [==>]()`SecurityFilterChain` [==>]() Filtres Spring Security [==>]()
Filtre d'authentification [==>]() `AuthenticationManager` [==>]() `ProviderManager` [==>]()
`AuthenticationProvider` [==>]() `UserDetailsService` [==>]() `UserDetails` [==>]() `PasswordEncoder` [==>]()
Vérification du mot de passe [==>]() `Authentication` authentifiée [==>]() `SecurityContextHolder`
[==>]() `ExceptionTranslationFilter` [==>]() `AuthorizationFilter` [==>]() Accès autorisé ? [==>]()
 c'est oui [==>]() **DispatcherServlet** [==>]() controller 
 c'est no [==>]() 403 Forbidden



