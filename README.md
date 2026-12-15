# FFARoles — plugin Paper (v0.4)

Serveur FFA avec des rôles à pouvoirs en 3D (entités d'affichage + particules en volume).
Cette version contient le cœur du plugin et les 4 rôles **Jujutsu Kaisen** : Gojo, Sukuna, Megumi, Nobara.
v0.2 : effets 3D beaucoup plus gros (orbes, anneaux, piliers, ondes de choc, modèles détaillés).

v0.4 : chaque ultime affiche un titre à l'écran et une annonce dans le chat. Le Sanctuaire de Sukuna devient une vraie « extension du territoire » (temple rouge, lames géantes dans le ciel, taches rouges).

## Le spawn 3D

1. Va sur un sol plat et dégagé (environ 25 x 25 blocs) et tape **/setspawn** (réservé aux opérateurs).
2. Le hub se construit autour de toi : plateformes en étoile, 4 grands piliers avec orbes, grosse orbe dorée avec anneaux et rayon de lumière, couronnes de cristaux, titre flottant et **un piédestal 3D par rôle**.
3. Les joueurs cliquent (clic droit) sur un piédestal pour prendre le rôle.
4. Au spawn : aucun dégât et pouvoirs désactivés (rayon de 16 blocs, modifiable avec `spawn.safe-radius` dans `plugins/FFARoles/config.yml`).
5. Les joueurs réapparaissent au spawn après une mort et y sont téléportés à la connexion (`spawn.teleport-on-join`). **/spawn** y ramène n'importe quel joueur.

Pour déplacer le hub, refais **/setspawn** ailleurs. Il se reconstruit tout seul à chaque démarrage du serveur.

## Jouer

- `/role list` : liste des rôles
- `/role gojo` (ou `sukuna`, `megumi`, `nobara`) : choisir un rôle
- `/role off` : retirer son rôle

Tu reçois un objet de pouvoirs en **case 9** :
- **Clic droit** (objet en main) : compétence 1
- **Accroupi + clic droit** : compétence 2
- **Touche F** : ultime (jauge pleine ; elle se charge en infligeant des dégâts et en tuant)

## Compiler le plugin (sans rien installer) avec GitHub

1. Crée un compte gratuit sur github.com, puis un nouveau dépôt (New repository).
2. Envoie tous les fichiers de ce dossier dans le dépôt (Add file > Upload files). Vérifie que le dossier `.github` est bien envoyé ; sinon, crée le fichier `.github/workflows/build.yml` avec Add file > Create new file et colles-y son contenu.
3. Onglet **Actions** > **Build** > le dernier run. À la fin (≈ 2 min), télécharge l'artefact **FFARoles** : c'est un zip qui contient le fichier `.jar`.

## Installer sur Minestrator

1. Dans le panel, choisis **Paper** comme type de serveur.
2. Mets le `.jar` dans le dossier `plugins` (gestionnaire de fichiers ou FTP), puis redémarre le serveur.
3. Java : Paper 1.21.x tourne avec Java 21, Paper 26.1+ demande Java 25. Vérifie que le panel utilise la bonne version de Java pour la version de Minecraft choisie.

## Ajouter un rôle

Crée une classe qui hérite de `Role` (voir `roles/GojoRole.java`), puis enregistre-la dans `FFARolesPlugin.onEnable()`.
