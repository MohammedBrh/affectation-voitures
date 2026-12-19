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
| **Chauffeurs** | Ajouter, modifier, marquer inactif, supprimer. Leur numéro reçoit la notification automatique. |
| **Personnel** | Employés de la société et personnes **externes** (visiteurs, clients...). |
| **Back-office** | Notification automatique du chauffeur (SMS ou WhatsApp), fournisseur, modèles de message, test d'envoi. |

Une affectation peut viser une personne enregistrée **ou** un nom saisi librement pour une personne
hors société (avec option pour l'ajouter à la liste du personnel). L'appli signale quand un chauffeur
ou une voiture est déjà pris le même jour.

### WhatsApp, SMS, appel depuis l'écran d'accueil

Les boutons utilisent des liens standard (`https://wa.me/...`, `sms:`, `tel:`). Ils ouvrent WhatsApp,
l'appli SMS ou le téléphone **de l'appareil qui consulte l'appli**, avec le message déjà rédigé.
Aucun compte ni API payante n'est nécessaire. Sur un PC, WhatsApp s'ouvre dans WhatsApp Web ou Desktop.

Les numéros saisis en local (`06...`, `07...`) sont convertis avec l'indicatif du back-office (212 par défaut).

### Notification automatique du chauffeur

Dans **Back-office**, coche « Envoyer un message au chauffeur quand une personne lui est affectée »
et choisis le canal (SMS ou WhatsApp) et le fournisseur :

| Fournisseur | Usage |
|---|---|
| **Journal seulement** (par défaut) | Rien n'est envoyé : le message est écrit dans les logs. Pour tester. |
| **Twilio** | Account SID, auth token et numéro expéditeur. SMS ou WhatsApp. |
| **Passerelle HTTP** | N'importe quelle API d'opérateur SMS ou WhatsApp appelable par URL (GET ou POST). Variables `{to}`, `{to_digits}`, `{message}`, `{channel}`. |

Exemples de passerelle HTTP :

```
GET  https://passerelle.exemple/api/send?to={to_digits}&text={message}
POST https://passerelle.exemple/api/messages   corps : {"to":"{to}","message":"{message}"}
```

Le résultat de chaque envoi (envoyé, simulé, échec avec la raison) s'affiche sur l'affectation.
Un échec d'envoi n'empêche jamais d'enregistrer l'affectation.

Pour WhatsApp Business (Twilio ou Meta), un message libre n'est accepté que si le chauffeur a écrit
au numéro dans les dernières 24 h ; sinon il faut un modèle de message approuvé chez le fournisseur.

Les secrets (jeton Twilio, en-tête d'autorisation) ne sont jamais renvoyés au navigateur. Tu peux
aussi les passer en variables d'environnement (`TWILIO_AUTH_TOKEN`, `SMS_GATEWAY_AUTH_HEADER`),
qui passent avant le back-office.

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

**Option 2 : Docker** (aucun Java ni Node à installer sur le serveur) :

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
| `SERVER_PORT` | `8080` | Port HTTP |
| `APP_USERNAME` / `APP_PASSWORD` | `admin` / aléatoire | Compte de connexion |
| `APP_DATA_DIR` | `./data` | Dossier de la base H2 |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | H2 fichier | Autre base (voir ci-dessous) |
| `TWILIO_AUTH_TOKEN` | vide | Jeton Twilio (remplace celui du back-office) |
| `SMS_GATEWAY_AUTH_HEADER` | vide | En-tête Authorization de la passerelle HTTP |
| `TZ` | `Africa/Casablanca` | Fuseau horaire |

### Utiliser MySQL ou MariaDB

Le pilote MySQL est inclus. Crée une base vide, puis :

```bash
DB_URL="jdbc:mysql://localhost:3306/affectation?serverTimezone=Africa/Casablanca" \
DB_USER=affectation DB_PASSWORD=... APP_PASSWORD=... \
java -jar affectation-voitures.jar
```

Les tables sont créées automatiquement au premier démarrage.

### Sauvegarde

Avec H2, arrête l'appli et copie le dossier `data`. C'est toute la base.

## API

| Méthode | Chemin |
|---|---|
| GET / POST / PUT / DELETE | `/api/vehicles`, `/api/drivers`, `/api/persons` |
| GET | `/api/assignments?from=AAAA-MM-JJ&to=AAAA-MM-JJ` |
| POST / PUT / DELETE | `/api/assignments`, `/api/assignments/{id}` |
| PATCH | `/api/assignments/{id}/status` |
| POST | `/api/assignments/{id}/notify-driver` |
| GET / PUT | `/api/settings` |
| POST | `/api/settings/test` |

## Tests

```bash
cd backend && mvn test
```

Les tests couvrent l'API complète, la conversion des numéros et les fournisseurs Twilio et HTTP
contre un faux serveur local : aucun vrai message n'est envoyé.
