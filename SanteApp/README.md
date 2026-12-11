# Application Sante - Sprint 1

Cette application WAR utilise NyAinaFw. Elle contient une base H2 avec les tables `role`, `utilisateur` et `patient`.

## Demarrage

1. Construire le framework : `cd NyAinaFw && mvn clean install` (JDK 25).
2. Definir `SANTE_ADMIN_EMAIL` et `SANTE_ADMIN_PASSWORD` (12 caracteres minimum recommande) dans l'environnement de Tomcat. Le medecin est cree au premier demarrage si son e-mail n'existe pas deja.
3. Construire l'application : `cd SanteApp && mvn clean package`.
4. Deployer `SanteApp/target/sante.war` dans Tomcat et ouvrir `/sante/login`.

La base est stockee par defaut dans `~/.nyainafw-sante/sante.mv.db`. `SANTE_DB_URL` permet de changer l'URL JDBC H2. Le mot de passe du medecin existant n'est pas remplace automatiquement au redemarrage.

Un medecin peut ajouter, afficher, modifier et supprimer des patients. Un patient peut se connecter et consulter uniquement son nom et son e-mail sur `/home`. Les mots de passe sont hashes avec PBKDF2 et un sel aleatoire.

Les chemins de detail et modification utilisent `?id=...`, car le framework ne gere pas encore les segments dynamiques comme `/patients/123`.

Cette application est une demonstration pedagogique. Avant un usage reel avec des donnees de sante, il faut notamment ajouter HTTPS, une protection CSRF, une journalisation d'audit, une politique de secrets et des controles de securite et de confidentialite adaptes.
