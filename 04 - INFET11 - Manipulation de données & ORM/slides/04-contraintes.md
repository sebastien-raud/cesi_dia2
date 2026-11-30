---
title: Contraintes sur les attributs
---

# Contraintes sur les attributs

Refuser une donnée invalide, côté Java et côté base

---

## Deux niveaux de contrainte

<v-switch>
  <template #0><img class="schema" src="./public/contraintes-1.svg" alt="Bean Validation refuse la donnée avant le SQL"></template>
  <template #1><img class="schema" src="./public/contraintes-2.svg" alt="La base reste la dernière barrière"></template>
</v-switch>

<!--
- Clic 1 : Bean Validation vérifie l'objet Java avant l'envoi du SQL : message lisible.
- Clic 2 : la base garde ses propres contraintes (`NOT NULL`, `UNIQUE`) : dernière barrière, même si une autre application écrit dans la base.
-->

---

## Côté base : l'annotation Column

```java
@Column(nullable = false, length = 100, unique = true)
private String name;
```

- `nullable`, `length`, `unique` décrivent le **schéma**
- Utile quand Hibernate **crée** les tables
- Sans effet sur une base **déjà existante** : ses tables ont leurs propres contraintes

<!-- Sur une base existante, `@Column` ne modifie rien : elle documente le mapping, la vraie contrainte est celle de la table. -->

---

## Côté Java : Bean Validation

```java
@NotBlank(message = "Le titre est obligatoire")
@Size(max = 200)
private String title;

@Email
private String email;

@Positive
private BigDecimal price;
```

---

## Les annotations courantes (1/2)

| Annotation | Contrainte |
| --- | --- |
| `@NotNull` | pas `null` |
| `@NotEmpty` | ni `null` ni vide (texte ou collection) |
| `@NotBlank` | texte non vide, pas seulement des espaces |
| `@Size(min, max)` | longueur d'un texte ou d'une collection |
| `@Email` | forme d'une adresse e-mail |
| `@Pattern(regexp)` | texte conforme à une expression régulière |

<!-- `@NotBlank` pour un texte obligatoire : c'est le plus strict. `@NotEmpty` accepte « ␣␣ ». `@Pattern` : par exemple une référence `T-001` avec `[A-Z]-[0-9]{3}`. -->

---

## Les annotations courantes (2/2)

| Annotation | Contrainte |
| --- | --- |
| `@Positive`, `@PositiveOrZero` | nombre supérieur à 0, ou supérieur ou égal à 0 |
| `@Min`, `@Max` | bornes d'un entier |
| `@DecimalMin`, `@DecimalMax` | bornes d'un `BigDecimal` : `@DecimalMin("0.00")` |
| `@Digits(integer, fraction)` | nombre de chiffres avant et après la virgule |
| `@Past`, `@Future` | date dans le passé, dans le futur |

<!--
`@PositiveOrZero` : un stock ou une quantité qui peut valoir 0. `@Positive` l'exclut.

`@DecimalMin` pour un prix : pas de problème d'arrondi, on borne un `BigDecimal` avec une chaîne.

`@Valid` (hors tableau) : valider aussi l'objet référencé, en cascade.
-->

---

## Quand la validation se déclenche

- Hibernate valide **automatiquement** au `persist` et au `merge`, si Hibernate Validator est présent
- Avant l'envoi du SQL : rien n'est écrit si l'objet est invalide
- Une violation lève une `ConstraintViolationException`, qui liste **chaque champ en erreur** et son message

<!-- Sans Bean Validation, l'erreur vient de la base au commit (`SQLITE_CONSTRAINT_NOTNULL`) : technique et peu parlante pour l'utilisateur. -->

---

## Les deux se complètent

| Niveau | Qui vérifie | Quand | Erreur |
| --- | --- | --- | --- |
| Base | le moteur de base | au `commit` | erreur SQL |
| Java | Hibernate Validator | avant le SQL | message lisible |

- Java : une saisie **claire** pour l'utilisateur
- Base : la **dernière barrière**, quel que soit le programme qui écrit

---

## Des questions ?

---

## Sources

- [Jakarta Validation](https://jakarta.ee/specifications/bean-validation/) : la norme Bean Validation
- [Hibernate Validator](https://hibernate.org/validator/documentation/) : documentation
