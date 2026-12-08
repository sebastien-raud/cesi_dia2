# Installation de l'environnement PHP

Versions visées : **PHP 8.3 ou plus récent** (Laravel au jour 4 l'exige), Apache 2.4, Composer 2.

| Outil | Rôle | Vérification |
| --- | --- | --- |
| PHP et extensions | Exécuter les scripts | `php -v` |
| Apache | Servir le site (jour 3) | `http://localhost` dans le navigateur |
| Composer | Autoload et Laravel (jours 3 et 4) | `composer -V` |
| `curl` ou Bruno | Tester une API (jour 3) | `curl --version` |

Extensions PHP nécessaires : `pdo_sqlite`, `mbstring`, `curl`, `xml`, `zip`.

## Windows : Laragon

[Laragon](https://laragon.org/) regroupe PHP, Apache, Composer, `curl` et Git, et règle le `PATH` tout seul. L'usage non commercial est gratuit (un message de rappel s'affiche de temps en temps).

1. Télécharger **Laragon Full** sur <https://laragon.org/download> et l'installer avec les options par défaut (`C:\laragon`).
2. Lancer Laragon, cliquer sur **Démarrer tout** : Apache démarre.
3. Ouvrir `http://localhost` dans le navigateur : la page d'accueil de Laragon s'affiche.
4. Pour utiliser `php` et `composer` dans n'importe quel terminal Windows : clic droit sur Laragon (zone de notification), **Outils > Path > Ajouter Laragon au Path**, puis rouvrir le terminal. Le bouton **Terminal** de Laragon fonctionne sans cette étape.
5. Vérifier les versions (voir plus bas). Si PHP est plus ancien que 8.3 : menu **PHP > Version**, choisir une version récente ; si aucune n'est proposée, télécharger le zip « Thread Safe » sur <https://windows.php.net/download/> et le décompresser dans `C:\laragon\bin\php\`.
6. Les extensions se cochent dans le menu **PHP > Extensions** (`pdo_sqlite`, `mbstring`, `curl`, `zip`, `xml`...). Apache redémarre alors.

Le dossier des sites est `C:\laragon\www`. Les projets du module peuvent rester ailleurs : au TP 13, le virtual host désigne le dossier voulu.

## Linux : Debian, Ubuntu et dérivés (APT)

Ubuntu 24.04 ou Debian 13 minimum (versions plus anciennes : PHP 8.2 seulement, trop vieux pour Laravel).

```bash
sudo apt update
sudo apt install apache2 php libapache2-mod-php php-sqlite3 php-mbstring php-xml php-curl php-zip composer curl unzip
sudo a2enmod rewrite
sudo systemctl restart apache2
```

Apache démarre seul et se relance au démarrage de la machine. Ouvrir `http://localhost` : la page « Apache2 Default Page » s'affiche.

## Linux : Arch, Manjaro, EndeavourOS (pacman)

```bash
sudo pacman -S apache php php-apache php-sqlite composer curl unzip
```

Sur Arch, Apache et PHP ne sont pas reliés par défaut : il y a quatre réglages à faire.

1. **Activer `pdo_sqlite`** : dans `/etc/php/php.ini`, retirer le `;` devant `extension=pdo_sqlite` et `extension=sqlite3`.
2. **Changer de module de traitement** : dans `/etc/httpd/conf/httpd.conf`, commenter la ligne `LoadModule mpm_event_module modules/mod_mpm_event.so` et décommenter `LoadModule mpm_prefork_module modules/mod_mpm_prefork.so` (le module PHP ne fonctionne qu'avec `prefork`).
3. **Activer la réécriture d'URL** : dans le même fichier, décommenter `LoadModule rewrite_module modules/mod_rewrite.so`.
4. **Charger PHP** : ajouter à la fin du même fichier :

```apache
LoadModule php_module modules/libphp.so
AddHandler php-script .php
Include conf/extra/php_module.conf
```

Puis démarrer Apache :

```bash
sudo systemctl enable --now httpd
```

Ouvrir `http://localhost` : la page « It works! » s'affiche. Pour tester PHP, déposer dans `/srv/http/` un fichier `index.php` contenant `<?php phpinfo();` (et supprimer `index.html` s'il gêne).

## Vérifier l'installation

Dans un terminal (le bouton **Terminal** de Laragon sous Windows) :

```bash
php -v
php -m
composer -V
curl --version
```

* `php -v` affiche **8.3 ou plus** ;
* `php -m` liste les extensions : on doit y trouver `pdo_sqlite`, `mbstring`, `curl`, `xml` et `zip` (sous Linux, filtrer avec `php -m | grep -E "pdo_sqlite|mbstring|curl|xml|zip"`) ;
* `composer -V` affiche `Composer version 2.x` ;
* `http://localhost` affiche une page d'Apache ou de Laragon.

Le jour 2 au matin, chacun annonce le résultat de ces quatre commandes.

## Client d'API (facultatif)

`curl` suffit pour le jour 3 (il est livré avec Windows 10 et 11, Laragon et Linux). Pour une interface graphique, [Bruno](https://www.usebruno.com/downloads) s'installe comme n'importe quelle application.

## En cas de problème

| Symptôme | Piste |
| --- | --- |
| `php` ou `composer` introuvable (Windows) | `PATH` non réglé : étape 4 de Laragon, puis rouvrir le terminal |
| Port 80 déjà utilisé, Apache ne démarre pas | Un autre serveur (IIS, Skype, autre Apache) occupe le port : l'arrêter, ou changer le port d'Apache (menu Laragon **Préférences**, ou `Listen 8080` dans la configuration) |
| Extension absente de `php -m` | Cocher l'extension dans Laragon, ou installer le paquet `php-...` (APT), ou décommenter la ligne dans `php.ini` (Arch) ; redémarrer Apache |
| Apache affiche le code PHP au lieu de l'exécuter (Linux) | Module PHP non chargé : relire les réglages Arch, ou `sudo a2enmod php*` puis redémarrer (APT) |
| `403 Forbidden` avec un projet dans le dossier personnel (Linux) | Apache n'a pas le droit de traverser `/home/<nom>` : `chmod o+x /home/<nom>`, ainsi que sur chaque dossier du chemin du projet |
| `.htaccess` sans effet (Linux) | `a2enmod rewrite` fait (APT) ou `rewrite_module` décommenté (Arch), et `AllowOverride All` dans le `<Directory>` du site (voir TP 13) |
| `php.ini` introuvable | `php --ini` indique le fichier chargé |
