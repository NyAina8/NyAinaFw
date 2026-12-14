# Application Sante - Sprint 1

Cette application WAR utilise NyAinaFw. Elle contient une base H2 avec les tables `role`, `utilisateur` et `patient`.

## Demarrage

1. Construire le framework : `cd NyAinaFw && mvn clean install` (JDK 25).
2. Definir `SANTE_ADMIN_EMAIL` et `SANTE_ADMIN_PASSWORD` (12 caracteres minimum recommande) dans l'environnement de Tomcat. Le medecin est cree au premier demarrage si son e-mail n'existe pas deja.
3. Construire l'application : `cd SanteApp && mvn clean package`.
4. Deployer `SanteApp/target/sante.war` dans Tomcat et ouvrir `/sante/login`.

La base est stockee par defaut dans `~/.nyainafw-sante/sante.mv.db`. `SANTE_DB_URL` permet de changer l'URL JDBC H2. Le mot de passe du medecin existant n'est pas remplace automatiquement au redemarrage.

`web.xml` active `sante.demo-data=true` pour remplir automatiquement la base avec un medecin (`medecin@demo.local` / `DemoMedecin2026!`) et deux patients (`patient@demo.local` et `alice@demo.local`, mot de passe `DemoPatient2026!`). L'initialisation ne remplace pas les comptes deja presents et ne cree pas de doublons. Pour une installation avec de vraies donnees, mettre `sante.demo-data=false` avant le deploiement ; ces identifiants publics ne doivent jamais rester actifs en production.

Un medecin peut ajouter, afficher, modifier et supprimer des patients. Un patient peut se connecter et consulter uniquement son nom et son e-mail sur `/home`. Les mots de passe sont hashes avec PBKDF2 et un sel aleatoire.

Les chemins de detail et modification utilisent `?id=...`, car le framework ne gere pas encore les segments dynamiques comme `/patients/123`.

Cette application est une demonstration pedagogique. Avant un usage reel avec des donnees de sante, il faut notamment ajouter HTTPS, une protection CSRF, une journalisation d'audit, une politique de secrets et des controles de securite et de confidentialite adaptes.

## Sprint 2 : API et QR

Le programme autonome appelle `GET /sante/api/patients` et recoit une liste JSON. `GET /sante/api/patients/detail?id=1` renvoie un patient JSON. Ces deux routes exigent `Authorization: Bearer <SANTE_API_TOKEN>`. Le jeton doit etre defini dans l'environnement de Tomcat et du programme QR ; ne pas le mettre dans le depot. Sans jeton configure, l'API renvoie `503`.

Construire le programme : `cd QrGenerator && mvn clean package` (JDK 25). Exemple pour un seul passage :

```sh
export SANTE_API_TOKEN='un-jeton-long-et-aleatoire'
java -jar QrGenerator/target/qr-generator-1.0-SNAPSHOT.jar \
  --api-url http://localhost:8080/sante/api/patients \
  --output /var/www/sante-cdn \
  --php-base http://localhost:77 --once
```

Sans `--once`, le programme relance l'appel toutes les 60 secondes. `--interval 120` change cette duree. Il ne regenere pas un JPEG deja present et non vide. Une modification de patient ne change pas le QR : il contient seulement son URL et son ID.

Le VirtualHost d'exemple est dans `SanteApp/apache/sante-cdn.conf` et ecoute sur le port 77. Installer ce fichier dans `sites-available`, copier `SanteApp/php/index.php` dans `/var/www/sante-cdn/index.php`, activer les modules Apache `rewrite`, `headers` et PHP, puis activer le site. Le repertoire `/var/www/sante-cdn` doit etre lisible par Apache et accessible en ecriture au programme QR. Le QR du programme autonome contient une URL comme `http://localhost:77/patients/1` ; PHP redirige vers `/sante/patients/detail?id=1`, qui exige une session medecin. Changer `localhost` pour un nom ou une IP joignable depuis le telephone, et utiliser HTTPS lors d'un vrai deploiement.

La fiche patient affiche aussi un QR directement, sans attendre le programme autonome. L'image est servie par `/sante/patients/qrcode?id={id}` uniquement aux medecins connectes. Par defaut, ce QR contient `http://localhost:77/patients/{id}`. Pour le scanner depuis un telephone, definir `SANTE_PHP_BASE_URL` sur une adresse joignable par ce telephone (par exemple `http://192.168.1.10:77`) avant de demarrer Tomcat ; `localhost` sur un telephone designe le telephone lui-meme. Le telephone devra aussi etre connecte comme medecin pour voir la fiche Java apres redirection.


Table	Contenu
role	medecin, patient
utilisateur	Nom, e-mail, mot de passe haché et rôle de chaque personne
patient	Une référence vers l’utilisateur correspondant au patient


Rôle	Login	Mot de passe
Médecin	medecin@demo.local	DemoMedecin2026!
Patient	patient@demo.local	DemoPatient2026!
Patient	alice@demo.local	DemoPatient2026!