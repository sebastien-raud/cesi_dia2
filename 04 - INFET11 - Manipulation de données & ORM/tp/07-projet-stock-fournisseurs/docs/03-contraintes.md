# Étape 3 : les contraintes

[← Retour au projet](../README.md) · [← Étape précédente](02-entites.md) · [Étape suivante : enregistrer et relire →](04-enregistrer-relire.md)

Poser les contraintes de chaque attribut des deux façons vues au TP3 : `@Column` (côté base) et Bean Validation (côté Java : `@NotBlank`, `@Size`, `@Email`, `@NotNull`, `@DecimalMin`). Les contraintes à porter sont dans le [dictionnaire de données](conception.md#dictionnaire-de-données).

<details>
<summary>💡 Vérifier que les contraintes jouent leur rôle</summary>

Une contrainte non testée ne prouve rien. Essaie d'enregistrer un produit au prix négatif, puis un fournisseur sans e-mail valide, et observe l'erreur. Si tu n'obtiens pas de `ConstraintViolationException` (Bean Validation, côté Java), c'est que l'annotation est absente ou mal placée.

</details>

<details>
<summary>🆘 Deux erreurs différentes pour deux couches</summary>

| Erreur | Qui l'a levée | Quand |
| --- | --- | --- |
| `ConstraintViolationException` (Hibernate Validator) | Bean Validation, côté Java | avant l'envoi du SQL |
| `SQLITE_CONSTRAINT_UNIQUE` ou `SQLITE_CONSTRAINT_NOTNULL` | la base, via le script `V1__` | à l'exécution du SQL |

Les deux se complètent : Bean Validation donne un message clair, la base reste le dernier garde-fou. Une règle posée seulement en Java laisse passer tout ce qui écrit sans passer par ton programme.

</details>
