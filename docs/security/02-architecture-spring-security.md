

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