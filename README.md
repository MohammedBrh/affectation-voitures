# Affectation des voitures

Petite application web pour affecter une voiture et un chauffeur au personnel de la société
(ou à une personne externe), envoyer les détails par WhatsApp, SMS ou appel, et prévenir
automatiquement le chauffeur.

- **Backend :** Spring Boot 2.7 (tourne sur Java 8, 11, 17 ou 21)
- **Frontend :** Angular 22, embarqué dans le jar
- **Base :** H2 embarquée dans un fichier (`./data`), aucune base à installer. MySQL possible.
- **Un seul processus, un seul port (8080)**, tient avec 256 Mo de mémoire (`-Xmx256m`).

## Fonctionnalités

| Écran | Ce qu'on y fait |
|---|---|
| **Affectations** (accueil) | Toutes les affectations (aujourd'hui, à venir, 7 jours, toutes), recherche, statut. Pour chaque affectation : envoyer les détails à la personne ou au chauffeur par **WhatsApp**, **SMS** ou **appel**, copier le message, renvoyer la notification au chauffeur. |
| **Voitures** | Ajouter, modifier, mettre hors service, supprimer. |
| **Chauffeurs** | Ajouter, modifier, marquer inactif, supprimer, choisir comment le prévenir (SMS, WhatsApp, les deux, jamais). |
| **Personnel** | Employés de la société et personnes **externes** (visiteurs, clients...). |
| **Configuration** | Quand prévenir le chauffeur, SMS et WhatsApp réglés séparément (fournisseur, identifiants), texte de tous les messages avec aperçu, test d'envoi. |

Une affectation peut viser une personne enregistrée **ou** un nom saisi librement pour une personne
hors société (avec option pour l'ajouter à la liste du personnel). L'appli signale quand un chauffeur
ou une voiture est déjà pris le même jour.

L'interface s'adapte au téléphone : menu en bas, listes en cartes, fenêtres de saisie en plein écran.

Le **guide d'utilisation** en PDF est dans `docs/Guide-utilisation.pdf`.

### WhatsApp, SMS, appel depuis l'écran d'accueil

Les boutons utilisent des liens standard (`https://wa.me/...`, `sms:`, `tel:`). Ils ouvrent WhatsApp,
l'appli SMS ou le téléphone **de l'appareil qui consulte l'appli**, avec le message déjà rédigé.
Aucun compte ni API payante n'est nécessaire. Sur un PC, WhatsApp s'ouvre dans WhatsApp Web ou Desktop.

Les numéros saisis en local (`06...`, `07...`) sont convertis avec l'indicatif de la Configuration (212 par défaut).

### Notification automatique du chauffeur (page Configuration)

- **Quand :** à l'affectation, à la modification, à l'annulation (trois cases).
- **Par où :** SMS et WhatsApp ont chacun un interrupteur et leur propre fournisseur. Sur la fiche d'un
  chauffeur, on peut limiter à SMS, à WhatsApp, ou ne jamais le prévenir.

| Fournisseur | SMS | WhatsApp | Usage |
|---|---|---|---|
| **Journal seulement** (par défaut) | oui | oui | Rien n'est envoyé : le message est écrit dans les logs. Pour tester. |
| **Twilio** | oui | oui | Account SID, auth token, numéro expéditeur par canal. |
| **WhatsApp Cloud API (Meta)** | - | oui | Phone number ID, jeton d'accès, modèle approuvé optionnel avec ses variables. |
| **Passerelle HTTP** | oui | oui | N'importe quelle API appelable par URL (GET ou POST). Variables `{to}`, `{to_digits}`, `{message}`, `{channel}`. |

Exemples de passerelle HTTP :

```
GET  https://passerelle.exemple/api/send?to={to_digits}&text={message}
POST https://passerelle.exemple/api/messages   corps : {"to":"{to}","message":"{message}"}
```

Le résultat de chaque envoi (envoyé, simulé, en partie, échec avec la raison) s'affiche sur l'affectation.
Un échec d'envoi n'empêche jamais d'enregistrer l'affectation.

WhatsApp n'accepte un message libre que si le chauffeur a écrit au numéro dans les dernières 24 h ;
sinon il faut un modèle de message approuvé chez Meta (ou Twilio).

### Messages

Six textes sont modifiables dans la Configuration, avec aperçu et nombre de SMS : chauffeur (nouvelle
affectation, modification, annulation), personne transportée (détails, annulation) et message de test.
Variables : `{personne}` `{telephone_personne}` `{chauffeur}` `{telephone_chauffeur}` `{vehicule}`
`{immatriculation}` `{date}` `{heure}` `{depart}` `{destination}` `{note}` `{societe}`.

Les secrets (jetons, en-têtes d'autorisation) ne sont jamais renvoyés au navigateur. Ils peuvent aussi
être passés en variables d'environnement, qui passent avant la Configuration.

## Connexion

Un compte administrateur unique :

- `APP_USERNAME` (par défaut `admin`)
- `APP_PASSWORD` : **à définir**. Sans lui, un mot de passe aléatoire est généré à chaque démarrage
  et affiché dans les logs.

## Lancer en local

Prérequis : Java 8 ou plus, Maven, Node 20+.

```bash
./build.sh            # Windows : build.cmd
APP_PASSWORD=monMotDePasse java -jar backend/target/affectation-voitures.jar
```

Puis http://localhost:8080. Les données sont dans le dossier `./data` à côté de l'endroit où tu lances le jar.

### Développement (rechargement à chaud)

```bash
cd backend  && APP_PASSWORD=dev mvn spring-boot:run      # API sur 8080
cd frontend && npm install && npm start                   # http://localhost:4200
```

Le proxy Angular renvoie `/api` vers 8080 ; le navigateur demande l'identifiant au premier appel.

## Déployer sur un serveur

**Option 1 : le jar seul** (le plus léger). Copie `affectation-voitures.jar` sur le serveur :

```bash
APP_PASSWORD=monMotDePasse APP_DATA_DIR=/opt/affectation/data \
  java -Xmx256m -jar affectation-voitures.jar
```

Exemple de service systemd :

```ini
[Unit]
Description=Affectation voitures
After=network.target

[Service]
User=affectation
Environment=APP_PASSWORD=monMotDePasse
Environment=APP_DATA_DIR=/opt/affectation/data
ExecStart=/usr/bin/java -Xmx256m -jar /opt/affectation/affectation-voitures.jar
Restart=always

[Install]
WantedBy=multi-user.target
```

**Option 2 : Docker** (aucun Java ni Node à installer sur le serveur). `Dockerfile` utilise le jar déjà
compilé de `dist/` (une seule étape, idéal pour les hébergeurs gratuits) ; `Dockerfile.build` recompile tout.
Après une modification du code, lancer `./build.sh` puis copier le jar dans `dist/`.



```bash
cp .env.example .env      # puis choisis APP_PASSWORD
docker compose up -d --build
```

Les données sont dans le volume Docker `affectation-data`.

Sur Internet, place l'appli derrière HTTPS (Nginx, Caddy, Traefik...) : la connexion utilise
l'authentification HTTP Basic, qui doit passer en HTTPS.

## Variables de configuration

| Variable | Par défaut | Rôle |
|---|---|---|
| `PORT` ou `SERVER_PORT` | `8080` | Port HTTP (`PORT` est celui que donnent Render et d'autres hébergeurs) |
| `APP_USERNAME` / `APP_PASSWORD` | `admin` / aléatoire | Compte de connexion |
| `APP_DATA_DIR` | `./data` | Dossier de la base H2 |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | H2 fichier | Autre base (voir ci-dessous) |
| `TWILIO_AUTH_TOKEN` | vide | Jeton Twilio (remplace celui de la Configuration) |
| `META_ACCESS_TOKEN` | vide | Jeton WhatsApp Cloud API de Meta |
| `SMS_GATEWAY_AUTH_HEADER` | vide | En-tête Authorization de la passerelle HTTP des SMS |
| `WHATSAPP_GATEWAY_AUTH_HEADER` | vide | En-tête Authorization de la passerelle HTTP WhatsApp |
| `TZ` | `Africa/Casablanca` | Fuseau horaire |
| `APP_DEMO_DATA` | `false` | `true` : charge des voitures, chauffeurs et affectations d'exemple si la base est vide (démo) |

### Utiliser PostgreSQL, MySQL ou MariaDB

Les pilotes PostgreSQL et MySQL sont inclus. Exemple PostgreSQL :

```bash
DB_URL="jdbc:postgresql://localhost:5432/affectation" DB_USER=affectation DB_PASSWORD=... \
  APP_PASSWORD=... java -jar affectation-voitures.jar
```

Exemple MySQL : Crée une base vide, puis :

```bash
DB_URL="jdbc:mysql://localhost:3306/affectation?serverTimezone=Africa/Casablanca" \
DB_USER=affectation DB_PASSWORD=... APP_PASSWORD=... \
java -jar affectation-voitures.jar
```

Les tables sont créées automatiquement au premier démarrage.

### Sauvegarde

Avec H2, arrête l'appli et copie le dossier `data`. C'est toute la base.

Le fichier `render.yaml` prépare un déploiement sur Render avec une base PostgreSQL externe.
L'adresse `/health` répond « ok » sans connexion, pour les contrôles de l'hébergeur.

## API

| Méthode | Chemin |
|---|---|
| GET / POST / PUT / DELETE | `/api/vehicles`, `/api/drivers`, `/api/persons` |
| GET | `/api/assignments?from=AAAA-MM-JJ&to=AAAA-MM-JJ` |
| POST / PUT / DELETE | `/api/assignments`, `/api/assignments/{id}` |
| PATCH | `/api/assignments/{id}/status` |
| POST | `/api/assignments/{id}/notify-driver` |
| GET / PUT | `/api/settings` |
| POST | `/api/settings/test` (`{"channel":"SMS"|"WHATSAPP","phone":"06..."}`) |

## Tests

```bash
cd backend && mvn test
```

Les tests couvrent l'API complète, la conversion des numéros et les fournisseurs Twilio, Meta et HTTP
contre un faux serveur local : aucun vrai message n'est envoyé.
