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

Le programme de rattrapage appelle `GET /sante/api/patients` et recoit une liste JSON. `GET /sante/api/patients/detail?id=1` renvoie un patient JSON. Ces deux routes exigent `Authorization: Bearer <SANTE_API_TOKEN>`. Le jeton doit etre defini dans l'environnement de Tomcat et du programme de rattrapage ; ne pas le mettre dans le depot. Sans jeton configure, l'API renvoie `503`.

Construire `QrCommon` avec `cd QrCommon && mvn install`, puis `QrSync` avec `cd QrSync && mvn package` (JDK 25). Exemple pour un seul passage :

```sh
export SANTE_API_TOKEN='un-jeton-long-et-aleatoire'
java -jar QrSync/target/qr-sync-1.0-SNAPSHOT.jar \
  --api-url http://localhost:8080/sante/api/patients \
  --output /var/www/sante-cdn \
  --php-base http://localhost:77 --once
```

Sans `--once`, le programme relance l'appel toutes les 60 secondes. `--interval 120` change cette duree. Il cree les QR manquants et supprime les dossiers numeriques des patients absents de l'API. Une liste vide ou une erreur API ne provoque aucune suppression. Il ne regenere pas un JPEG deja present et non vide. Une modification de patient ne change pas le QR : il contient seulement son URL et son ID.

Le VirtualHost d'exemple est dans `SanteApp/apache/sante-cdn.conf` et ecoute sur le port 77. Installer ce fichier dans `sites-available`, copier `SanteApp/php/index.php` dans `/var/www/sante-cdn/index.php`, activer les modules Apache `rewrite`, `headers` et PHP, puis activer le site. Le repertoire `/var/www/sante-cdn` doit etre lisible par Apache et accessible en ecriture au programme QR. Configurer `SANTE_QR_DIR=/var/www/sante-cdn` et `SANTE_CDN_BASE_URL=http://localhost:77` dans l'environnement de Tomcat et `SANTE_QR_DIR=/var/www/sante-cdn` dans celui du consumer. La fiche charge alors l'image depuis le CDN. Le QR contient une URL comme `http://localhost:77/patients/1` ; PHP appelle l'API Java `findById` pour verifier que le patient existe, puis redirige vers la fiche Java protegee. PHP doit recevoir `SANTE_API_TOKEN` dans son environnement, avec la meme valeur que Tomcat ; `SANTE_APP_BASE_URL` peut modifier l'adresse Java par defaut `http://localhost:8080/sante`. Ne pas mettre ce jeton dans le depot. Changer `localhost` pour un nom ou une IP joignable depuis le telephone, et utiliser HTTPS lors d'un vrai deploiement.

La fiche patient affiche le QR uniquement apres generation du fichier par le consumer. Si `SANTE_CDN_BASE_URL` est configure, l'image vient du CDN ; sinon elle est servie localement par `/sante/patients/qrcode?id={id}` aux medecins connectes. Par defaut, ce QR contient `http://localhost:77/patients/{id}`. Pour le scanner depuis un telephone, definir `SANTE_PHP_BASE_URL` sur une adresse joignable par ce telephone (par exemple `http://192.168.1.10:77`) avant de demarrer le consumer ; `localhost` sur un telephone designe le telephone lui-meme. Le telephone devra aussi etre connecte comme medecin pour voir la fiche Java apres redirection.

## RabbitMQ : generation asynchrone

Le formulaire de creation enregistre d'abord le patient, puis publie son ID dans la file durable `patients`. La fiche affiche « en attente » jusqu'a ce que le consumer enregistre le JPEG. Si RabbitMQ etait indisponible pendant la creation, le patient reste en base et le bouton « Demander le QR » permet de republier son ID. Les patients de demonstration preexistants peuvent aussi utiliser ce bouton.

Pour un test local :

```sh
docker compose -f compose.rabbitmq.yml up -d
export SANTE_QR_DIR=/tmp/nyainafw-sante-qr
```

Demarrer Tomcat avec `SANTE_QR_DIR` dans son environnement, puis deployer `SanteApp/target/sante.war`. Les valeurs locales par defaut sont dans `SanteApp/src/main/resources/application.properties` ; `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER`, `RABBITMQ_PASSWORD` et `RABBITMQ_QUEUE` peuvent les remplacer. La gestion RabbitMQ est visible sur `http://localhost:15672` (utilisateur `guest`, mot de passe `guest`, uniquement pour ce test local). Creer un patient dans l'interface et verifier que `patients` a un message « Ready ». Construire `QrGenerator` avec `cd QrGenerator && mvn package`, puis lancer :

```sh
java -jar QrGenerator/target/qr-generator-1.0-SNAPSHOT.jar --once
```

Le consumer lit un ID, cree `${SANTE_QR_DIR}/patient/{id}/qrcode/{id}-qrcode.jpeg`, puis confirme le message. Un ID invalide est ignore et acquitte. Rafraichir RabbitMQ et la fiche patient : le message n'est plus en attente et l'image apparait. Sans `--once`, le consumer reste actif et traite les prochains messages jusqu'a Ctrl+C. Le dossier QR doit etre partage entre Tomcat et le consumer. `QrSync` sert au rattrapage si des messages n'ont pas ete envoyes ou si des QR sont devenus orphelins.

Si Tomcat execute encore l'ancien WAR, la file s'appelle `sante.patient.qr`. Pour traiter ses messages avant le redeploiement, lancer le consumer avec `RABBITMQ_QUEUE=sante.patient.qr` et le meme `SANTE_QR_DIR` que Tomcat. Le nouveau WAR utilise `patients`.

## Sprint 4 : consultations et ordonnances

Le medecin ouvre `/sante/medicaments` pour ajouter les medicaments utilises dans les ordonnances. Il peut ensuite ouvrir la fiche d'un patient et cliquer sur « Nouvelle consultation ». Le formulaire permet de choisir le patient et l'etablissement, de saisir les cinq parametres et d'ajouter plusieurs lignes d'ordonnance. Le medecin est identifie par sa session ; la date et l'heure sont enregistrees par la base. L'enregistrement est transactionnel : une ligne invalide annule toute la consultation.

La fiche patient charge sa liste de consultations depuis l'endpoint JSON protege `/sante/patients/fiche-data?id=2`. Chaque element ouvre `/sante/consultations/detail?id=1`, qui montre les parametres et l'ordonnance. L'API avec jeton `/sante/api/patients/detail?id=2` contient aussi la liste. L'endpoint `/sante/api/consultations/detail?id=1` renvoie le detail JSON. Ces endpoints API utilisent `Authorization: Bearer <SANTE_API_TOKEN>`.

Ce projet utilise ses pages JSP existantes pour le frontend. Il n'a pas de projet Vite ni de variable `VITE_USE_MOCK` ; le JavaScript de la fiche appelle directement l'endpoint Java avec la session du medecin. La base ajoute les tables `medecin`, `parametre`, `etablissement`, `medicament`, `consultation_mere`, `consultation_fille`, `ordonnance_mere` et `ordonnance_fille` au demarrage. Le catalogue de parametres et un etablissement de demonstration sont crees si absents.


Table	Contenu
role	medecin, patient
utilisateur	Nom, e-mail, mot de passe haché et rôle de chaque personne
patient	Une référence vers l’utilisateur correspondant au patient


Rôle	Login	Mot de passe
Médecin	medecin@demo.local	DemoMedecin2026!
Patient	patient@demo.local	DemoPatient2026!
Patient	alice@demo.local	DemoPatient2026!

RABBITMQ_QUEUE=sante.patient.qr SANTE_QR_DIR=/tmp/sante-cdn-check \
/usr/lib/jvm/bellsoft-java25-full-amd64/bin/java \
-jar QrGenerator/target/qr-generator-1.0-SNAPSHOT.jar --once
