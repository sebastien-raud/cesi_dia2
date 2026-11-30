# 🔗 L'Atelier du Meuble : le projet des TP

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-7-59666C?logo=hibernate&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4-6DB33F?logo=springboot&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-003B57?logo=sqlite&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)

L'Atelier du Meuble fabrique et vend des meubles sur mesure. Sa facturation tient dans un vieux programme en JDBC que plus personne n'ose toucher. Pendant trois jours, vous la reconstruisez avec un ORM, en console.

# 📑 Sommaire

- 🔗 Le client [↗](#client)
- 🔄 Comment on travaille [↗](#fonctionnement)
- ✅ Prérequis [↗](#prerequis)

---

<a id="client"></a>
# 🔗 Le client

| Qui | Rôle | Ce qu'elle ou il attend de vous |
| --- | --- | --- |
| **Guy Mauve** | stagiaire | un code de persistance qu'il comprend et peut maintenir |
| **Ella Lavisse** | comptable | des factures complètes (lignes, statut), des chiffres fiables |
| **Paul Hissage** | secrétaire | ne plus ressaisir le même client sous trois orthographes |

Ils vous écriront au début de chaque TP.

---

<a id="fonctionnement"></a>
# 🔄 Comment on travaille

* Un TP = une étape du projet, dans un dossier `NN-nom/` :
  * `README.md` : l'énoncé (le mail du jour, le travail demandé, les pièges à éviter) ;
  * `01-depart/` : le code de départ, complet et autonome ; un TP non terminé ne bloque pas le suivant ;
  * `02-corrige/` : une solution possible, à ouvrir **après** avoir essayé.
* Chaque TP se lance depuis son dossier `01-depart/` : `mvn -q compile exec:java`.
* Le départ d'un TP reprend le corrigé du précédent : le projet grandit TP après TP.
* La base est un fichier SQLite (`invoicing.db`) créé dans le dossier du TP : rien à installer.
* Dans les énoncés, des aides se déplient au besoin, du plus léger au plus détaillé : 💡 un indice, 📖 la documentation, puis 🆘 la solution de l'étape. Cherchez d'abord, dépliez ensuite.

---

<a id="prerequis"></a>
# ✅ Prérequis

* Java 21 et Maven (`java -version`, `mvn -version`) ;
* VS Code, avec l'extension Extension Pack for Java ;
* connexion Internet au premier lancement (téléchargement des dépendances Maven).
