---
title: Code first, database first et migrations
---

# Code first, database first et migrations

Faire évoluer le schéma sans rien perdre

---

## Qui crée le schéma ?

<v-switch>
  <template #0><img class="schema" src="./public/migrations-code-first-1.svg" alt="Code first : Hibernate crée les tables à partir des entités"></template>
  <template #1><img class="schema" src="./public/migrations-code-first-2.svg" alt="Database first : du MCD aux entités, Hibernate vérifie"></template>
</v-switch>

<!--
- Clic 1 : code first. On écrit les entités, Hibernate crée le schéma.
- Clic 2 : database first. On part du MCD, on écrit le script SQL, puis les entités qui s'y conforment ; Hibernate vérifie seulement.

Cas fréquent en entreprise : la base existe avant l'application.
-->

---

## Le réglage hbm2ddl.auto

| Valeur | Effet | Usage |
| --- | --- | --- |
| `create` | Supprime et recrée les tables à chaque démarrage | Démo, tests |
| `update` | Ajoute ce qui manque, ne supprime rien | Développement, avec prudence |
| `validate` | Vérifie que le schéma correspond aux entités, sinon refuse de démarrer | Production |
| `none` | Ne touche à rien | Production |

---

## Les limites du mode update

- Ne **renomme** pas une colonne : il en crée une autre
- Ne **supprime** rien
- Ne **migre pas les données**
- On ne sait pas ce qui a été fait sur quelle base

<!-- Entre le poste du développeur, le test et la production, les schémas finissent par diverger sans que personne ne sache pourquoi. -->

---

## Database first

- Les annotations s'adaptent aux noms existants : `@Table`, `@Column(name = ...)`, `@JoinColumn`
- Certains IDE génèrent les entités depuis la base : pratique, mais le code produit est à relire

---

## Flyway : le principe

<v-switch>
  <template #0><img class="schema" src="./public/migrations-flyway-1.svg" alt="Flyway joue les scripts versionnés sur la base"></template>
  <template #1><img class="schema" src="./public/migrations-flyway-2.svg" alt="Hibernate vérifie le schéma en validate"></template>
</v-switch>

<!--
- Clic 1 : chaque évolution du schéma est un script SQL versionné, rangé avec le code. Au démarrage, Flyway compare les scripts à la table `flyway_schema_history` et joue ceux qui manquent.
- Clic 2 : Hibernate ne touche plus au schéma, il vérifie seulement (`validate`).
-->

---

## Les scripts

```text
src/main/resources/db/migration/
  V1__create_books.sql
  V2__add_isbn_to_books.sql
```

- `V` + numéro + `__` (deux soulignés) + description
- Joués **dans l'ordre**, une seule fois par base
- Un script déjà joué **ne se modifie plus** : on en écrit un nouveau

---

## Flyway et Hibernate ensemble

- **Flyway** crée et fait évoluer le schéma
- **Hibernate** vérifie : `hbm2ddl.auto = validate`
- Une entité modifiée sans script de migration fait **échouer le démarrage** : c'est voulu

---

## Des questions ?

---

## Sources

- [Flyway](https://documentation.red-gate.com/flyway) : documentation
- [Migrations Flyway](https://documentation.red-gate.com/flyway/flyway-concepts/migrations) : conventions de nommage
