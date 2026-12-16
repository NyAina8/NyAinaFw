# Sprint 1:

- Table patient : simple
- Table utilisateur : la ou il y a des medecins et patients
- Table role : medecin, patient

Dans la table utilisateur on va mettre informations comme mail, nom, password (hashed), etc

Flow:
Medecin:
Login -> Page info -> crud patient (Nom, Mail, password)
Patient:
Login -> Page information personnel (just mail et nom);

- [x] module : authentification
  - [x] creation du service auth
  - [x] creation de fonction auth()
    - [x] check l'email
    - [x] check mdp
    - [x] return true if all of them are true
  - [x] creation AuthController()
    - [x] appel de auth()
    - [x] if true
      - [x] we find via findByEmail and get the role
      - [x] insert into session email and role
      - [x] redirect with ModAndView
  - [x] fonction pour redirect vers la page de login
  - [x] creation du dto
  - [x] creation de la page de login

- [x] Page Home
  - [x] Creation UtilisateurService
    - [x] fonction qui charge l'utilisateur
  - [x] Creation du controller
    - [x] fonction qui charge les informations a chaque visite
      - [x] get l'email depuis la session
      - [x] charge l'utilisateur
      - [x] envoyer l'user vers la page home.jsp
  - [x] creation de la page home

- [x] Patients
  - [x] helper
    - [x] validation de formulaire
    - [x] remplir objet depuis dto
  - [x] Liste
    - [x] creation listePatient.jsp
    - [x] creation du service
    - [x] fonction getAllPatients
    - [x] creation controller
    - [x] fonction listerPatient
    - [x] boucler dans la page la liste
    - [x] ajouter un bouton ajouter, supprimer et modifier sous la colonne action
  - [x] CRUD
    - [x] creation de chaque fonction
      - [x] Create
        - [x] creation du dto pour
        - [x] creation de la page
        - [x] insert dans la base
      - [x] Update
        - [x] utiliser le dto de create
        - [x] update dans la base
      - [x] Delete
        - [x] Simple delete pour l'instant
      - [x] Read
        - [x] details dans la table patient

# Sprint 2

Ajout d'une fonction getAll et findById pour les patients
Creation d'un programme autonome pour fetch depuis l'endpoint de getAll (api)
Pour chaque patient on genere et save un code qr de format {id}-qrcode.jpeg.
Les qr seront stockés dans un repertoire ${repertoire}/patient/id/qrcode/
L'information stocké dans le qrcode est l'url php visant l'endpoint du findById dans le PatientController (ex: http://localhost/7777/patient/{id}). Ensuite on doit prendre le qrcode pour l'afficher dans la fiche du patient.
Avec VirtualHost de Apache pour le cdn.

- [x] Dans PatientController
  - [x] getAll() api pour le p-auto
  - [x] findById() api pour le php
- [x] Programme autonome
  - [x] construction d'un struct
  - [x] appel de getAll() pour avoir les donnees
  - [x] choix du repertoire
  - [x] choix de l'url php
  - [x] Pour chaque element
    - [x] check si il y a deja un qrcode pour cet id, continue if true
    - [x] generer qrcode
    - [x] save dans le repertoire
  - [x] refetch toutes les x secondes (?)
- [x] CDN
  - [x] configurer les attributs (ServerName, DocumentRoot)
  - [x] ajouter le repertoire des qrcode dans un virtualhost de apache
- [x] fiche patient (java)
  - [x] get l'image par rapport a l'id du patient depuis le server apache (?)
    - http://{cdnBaseUrl}/patient/{id}/qrcode/{id}-qrcode.jpeg
  - [x] afficher avec img l'image
  - [x] construire une classe util pour construire le string url

# Sprint 2 bis

Le programme autonome synchronise le CDN avec l'API : il génère les QR manquants et supprime ceux des patients qui n'existent plus.

- [x] suppression qrcode
  - [x] un seul appel getAll() par cycle, partagé entre génération et suppression
  - [x] si l'appel API échoue, ne rien supprimer
  - [x] si l'API renvoie une liste vide, ne rien supprimer (protection)
  - [x] lister les dossiers ${repertoire}/patient/ (seulement les noms numériques)
  - [x] supprimer les dossiers dont l'id n'est plus dans la liste de l'API
        scanner les ids des qrcodes existant
  - [x] comparer avec les ids de getAll
  - [x] supprimer les qrcodes orphelins

# Sprint 3
Ajout de middleware message broker (RabbitMQ?).
le consumer est un programme standalone avec le qrcode generator et le producer sera dans le controller? java de l'ajout de patient.

- [x] setup
  - [x] installation de RabbitMQ
  - [x] configuration
  - [x] dependance spring-rabbit (3.2.6) dans le pom
  - [x] proprietes rabbitmq.\* dans application.properties
- [x] the producer
  - [x] creer une classe utilitaire (MessageHandler, @Component)
    - [x] creer le CachingConnectionFactory (host, port, user, password)
    - [x] creer le RabbitTemplate et le RabbitAdmin
    - [x] fermer la connexion a l'arret (DisposableBean)
    - [x] fonction send(String queue, Object message)
      - [x] declarer la file (durable, creee si absente)
      - [x] add the message to the queue (convertAndSend)
  - [x] appeler send() dans le controller de l'ajout de patient
  - [x] tester l'envoi avec un vrai serveur RabbitMQ (interface web :15672)
- [x] standalone program (the consumer)
  - [x] set le nom de la file
  - [x] set le nom de l'url
  - [x] se connecter avec l'url
  - [x] ouvrir un chanel avec le queue-name depuis la connexion
  - [x] recuperer le message
  - [x] print it
- [x] qrgen devient un consumer
  - [x] ecouter la file "patients" (ack manuel)
  - [x] lire l'id du patient dans le message
    - [x] message invalide : ack et ignorer (sinon il reste bloque dans la file)
  - [x] generer et sauvegarder le qrcode du patient recu
  - [x] arret propre (Ctrl+C / SIGTERM)
  - [x] logger l'erreur si la generation du qrcode echoue
- [x] programme de rattrapage (standalone/synchro)
  - [x] deplacer la synchronisation API -> CDN hors de qrgen
  - [x] generer les qrcodes manquants
  - [x] supprimer les qrcodes orphelins
  - [x] mettre en commun le code QR avec qrgen (module standalone/qrcommun)

# Sprint 4

A propos de :
Parametre et ordonnance
Etablissement medical

Parametre
pulse
temperature
tension
poids

on fait une consultation et on doit savoir qui et ou on l'a fait

Consultation
Qui patient
Qui docteur
Ou etablissement
Date heure

Entite Medicament aussi
libelle

Une consultation donne un parametre et un ordonnance

Ordonnance:
posologie
medicament
nbr jours de consommation

Workflow : en tant que medecin
page consultation -> choisit le patient, l'etablissement -> saisie les parametres -> saisie lignes d'ordonnances.

Livraison : page pour faire une consultation et une fiche patient (qui get l'api de findById (n'importe quel techno)) avec la liste de consultation et ses details.

- [x] etablir les tables a utiliser
  - [x] parametre
  - [x] medicament
  - [x] etablissement
  - [x] consultationMere
  - [x] consultationFille
  - [x] ordonnanceMere
  - [x] ordonnanceFille
- [x] Creation table medecin pour les informations du medecin
- [x] changement de logique pour la recuperation d'information du patient 
- [x] creation des entities et repositories
  - [x] parametre
  - [x] medicament
  - [x] etablissement
  - [x] consultationMere
  - [x] consultationFille
  - [x] ordonnanceMere
  - [x] ordonnanceFille
- [x] Consultation
  - [x] backend
    - [x] showConsultationForm
      - [x] ListParametre
      - [x] ListPatient
      - [x] ListEtablissement
      - [x] ListMedicament
    - [x] creation de ConsultationFormDto
    - [x] lier les donnees de chaque variable dans le formulaire
      - [x] fonction de validation de donnees
      - [x] validate consultationFille et consultationMere
    - [x] fonction d'insertion
      - [x] valider donneer avant d'inserer
    - [x] utiliser findById pour la fiche de patient
    - [x] fonction pour lister les consultations du patient
    - [x] getConsultationDetails pour une consultation precise (new endpoint)
  - [x] frontend
    - [x] creation le formulaire pour la consultation
- [x] CRUD pour les medicaments
  - [x] faire les pages
    - [x] liste
      - [x] detail
    - [x] form (avec dto)
- [ ] extra
  - [ ] fonction d'update
  - [ ] fonction delete
- [x] Front
  - [x] etablir le contrat et le format de donnees
  - [x] creation page vue pour la fiche du patient
  - [x] creation component pour lister les consultations
  - [x] fetch depuis l'endpoint de findById de java
  - [x] mettre VITE_USE_MOCK to false
  - [x] configurer l'env pour pointer vers l'api java
