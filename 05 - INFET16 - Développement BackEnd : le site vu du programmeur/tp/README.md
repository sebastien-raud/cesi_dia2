# 🔗 L'Atelier du Meuble : le back-office des TP

![PHP](https://img.shields.io/badge/PHP-777BB4?logo=php&logoColor=white)
![Apache](https://img.shields.io/badge/Apache-D22128?logo=apache&logoColor=white)
![Composer](https://img.shields.io/badge/Composer-885630?logo=composer&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-003B57?logo=sqlite&logoColor=white)
![Laravel](https://img.shields.io/badge/Laravel-FF2D20?logo=laravel&logoColor=white)

L'agence i'click réalise le back-office du site de L'Atelier du Meuble : la page d'administration qui gère les produits du site vitrine. Pendant quatre jours, vous en êtes l'équipe de développement : d'une page en PHP pur à une application organisée, puis refaite avec Laravel.

# 📑 Sommaire

- 🔗 L'équipe [↗](#equipe)
- 🔄 Comment on travaille [↗](#fonctionnement)
- ✅ Prérequis [↗](#prerequis)

---

<a id="equipe"></a>
# 🔗 L'équipe

| Qui | Rôle | Ce qu'elle ou il attend de vous |
| --- | --- | --- |
| **Lola Zerty** | lead développeuse, i'click | un code propre, testé, qu'elle peut relire sans peine |
| **Philippe Parrot** | développeur, assiste Lola | des fonctionnalités qui marchent, et de la bonne humeur |

Ils vous écrivent (en vous tutoyant) au début de chaque TP.

---

<a id="fonctionnement"></a>
# 🔄 Comment on travaille

* Un TP = une étape du back-office, dans un dossier `NN-nom/` :
  * `README.md` : l'énoncé (le mail du jour, le travail demandé, les pièges à éviter) ;
  * `01-depart/` : le code de départ, complet et autonome ; un TP non terminé ne bloque pas le suivant ;
  * `02-corrige/` : une solution possible, à ouvrir **après** avoir essayé.
* Le départ d'un TP reprend le corrigé du précédent : le back-office grandit TP après TP.
* Un TP se lance depuis son dossier `01-depart/` avec le serveur intégré de PHP :

  ```bash
  php -S localhost:8000
  ```

  puis ouvrir <http://localhost:8000> dans le navigateur. Après chaque modification, recharger la page.
* Dans les énoncés, des aides se déplient au besoin, du plus léger au plus détaillé : 💡 un indice, 📖 la documentation, puis 🆘 la solution de l'étape. Cherchez d'abord, dépliez ensuite.

---

<a id="prerequis"></a>
# ✅ Prérequis

* PHP en ligne de commande (`php -v`) ;
* un éditeur de code ;
* un navigateur : Firefox ou Chrome ;
* à partir du jour 3 : Apache, Composer et un client d'API (voir le guide d'installation remis au jour 1).
