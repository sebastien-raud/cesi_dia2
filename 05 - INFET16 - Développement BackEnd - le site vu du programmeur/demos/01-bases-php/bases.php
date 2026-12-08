<?php
// Les bases de PHP, sur un exemple concret : le chanteur Renaud et sa discographie.
// À lancer dans un terminal : php bases.php
// Chaque section affiche son résultat : lire le code, puis la sortie, section par section.

/* ---------------------------------------------------------------------------
   1. COMMENTAIRES, AFFICHAGE
   --------------------------------------------------------------------------- */
echo PHP_EOL . '=== 1. Commentaires et affichage ===' . PHP_EOL;

// Un commentaire sur une ligne : // ou #
/* Un commentaire
   sur plusieurs lignes */

echo 'Bonjour' . PHP_EOL; // echo affiche du texte ; PHP_EOL est un retour à la ligne

/* ---------------------------------------------------------------------------
   2. VARIABLES ET TYPES
   --------------------------------------------------------------------------- */
echo PHP_EOL . '=== 2. Variables et types ===' . PHP_EOL;

// Une variable : un nom (précédé de $) associé à une valeur, que l'on peut changer.
// Nom : $ puis une lettre ou _ puis des lettres, chiffres, _ ; sensible à la casse ($age et $Age sont deux variables).
$firstName = 'Renaud';     // string : une chaîne de caractères
$lastName = 'Séchan';
$age = 74;                 // int : un entier
$height = 1.78;            // float : un nombre à virgule
$isSinger = true;          // bool : true ou false

var_dump($firstName, $age, $height, $isSinger); // var_dump affiche le type et la valeur

// Guillemets doubles : les variables sont remplacées. Guillemets simples : texte brut.
echo "$firstName $lastName a $age ans et mesure $height m." . PHP_EOL;
echo '$firstName $lastName a $age ans' . PHP_EOL;

// {$variable} évite toute ambiguïté (utile avec un tableau ou une propriété)
echo "{$firstName}_{$lastName}" . PHP_EOL;

// L'apostrophe dans une chaîne à guillemets simples s'échappe avec un antislash
$song = 'C\'est pas l\'homme qui prend la mer';
$sentence = "$firstName a chanté \"$song\".";
echo $sentence . PHP_EOL;

/* ---------------------------------------------------------------------------
   3. OPÉRATEURS
   --------------------------------------------------------------------------- */
echo PHP_EOL . '=== 3. Opérateurs ===' . PHP_EOL;

// Concaténation : le point colle des chaînes
echo $firstName . ' ' . $lastName . PHP_EOL;
$fullName = $firstName;
$fullName .= ' ' . $lastName; // .= ajoute à la fin de la variable
echo $fullName . PHP_EOL;

// Arithmétique
$year = 2026;
$born = 1952;
echo 'Né il y a ' . ($year - $born) . ' ans (en ' . $born . ')' . PHP_EOL;
echo '5 + 2 = ' . (5 + 2) . ', 5 - 2 = ' . (5 - 2) . ', 5 * 2 = ' . (5 * 2) . PHP_EOL;
echo '5 / 2 = ' . (5 / 2) . ' (division décimale)' . PHP_EOL;
echo '5 % 2 = ' . (5 % 2) . ' (reste de la division)' . PHP_EOL;
echo '5 ** 2 = ' . (5 ** 2) . ' (puissance)' . PHP_EOL;

// Incrémentation
$albumCount = 18;
$albumCount++;      // +1
$albumCount += 2;   // +2
$albumCount--;      // -1 (décrémentation)
$albumCount -= 3;   // -3
echo "Compteur : $albumCount" . PHP_EOL; // 18 + 1 + 2 - 1 - 3 = 17

// Comparaison : donne un booléen
// == compare la valeur ; === compare la valeur ET le type (à préférer)
$ageText = '74';
var_dump($age == $ageText);   // true : même valeur
var_dump($age === $ageText);  // false : int contre string
var_dump($age != 70, $age !== $ageText, $age < 80, $age >= 74);

// Logique : && (et), || (ou), ! (non)
var_dump($isSinger && $age > 80);   // false
var_dump($isSinger || $age > 80);   // true
var_dump(!$isSinger);               // false

/* ---------------------------------------------------------------------------
   4. CONDITIONS : if
   --------------------------------------------------------------------------- */
echo PHP_EOL . '=== 4. Conditions : if ===' . PHP_EOL;

// SI (condition) ALORS ... SINON SI ... SINON ...
if ($age < 18) {
    echo 'Mineur' . PHP_EOL;
} elseif ($age < 65) {
    echo 'Actif' . PHP_EOL;
} else {
    echo 'Retraité' . PHP_EOL;
}

// Plusieurs conditions
if ($isSinger && $age >= 74) {
    echo "$firstName est chanteur et a au moins 74 ans." . PHP_EOL;
}

// Opérateur ternaire : une condition en une ligne
echo ($isSinger ? "$firstName chante." : "$firstName ne chante pas.") . PHP_EOL;

// Opérateur ?? : une valeur par défaut si la variable n'existe pas ou vaut null
$nickname = null;
echo 'Surnom : ' . ($nickname ?? 'aucun') . PHP_EOL;

/* ---------------------------------------------------------------------------
   5. CONDITIONS : switch
   --------------------------------------------------------------------------- */
echo PHP_EOL . '=== 5. Conditions : switch ===' . PHP_EOL;

// switch compare une valeur à plusieurs cas.
// Sans break, PHP continue dans le cas suivant : oubli classique.
$year = 1980;
switch ($year) {
    case 1975:
        echo 'Premier album' . PHP_EOL;
        break;
    case 1980:
        echo 'Marche à l\'ombre' . PHP_EOL;
        break;
    case 2016:
        echo 'Le grand retour' . PHP_EOL;
        break;
    default:
        echo 'Autre année' . PHP_EOL;
}

// Plusieurs cas peuvent partager le même traitement
switch ($year) {
    case 1975:
    case 1977:
    case 1979:
        echo 'Les années 70' . PHP_EOL;
        break;
    case 1980:
    case 1981:
    case 1983:
        echo 'Début des années 80' . PHP_EOL;
        break;
}

// switch compare avec == (souple) : '1980' et 1980 correspondent.

/* ---------------------------------------------------------------------------
   6. CONDITIONS : match
   --------------------------------------------------------------------------- */
echo PHP_EOL . '=== 6. Conditions : match ===' . PHP_EOL;

// match fait le même travail, en expression : il renvoie une valeur.
// Pas de break, comparaison stricte (===), erreur si aucun cas ne correspond (sauf default).
$year = 1980;
$label = match ($year) {
    1975 => 'Premier album',
    1980 => 'Marche à l\'ombre',
    2016 => 'Le grand retour',
    default => 'Autre année',
};
echo $label . PHP_EOL;

// Plusieurs valeurs par cas, et match(true) pour des comparaisons
$decade = match (true) {
    $year < 1980 => 'Années 70',
    $year < 1990 => 'Années 80',
    $year < 2000 => 'Années 90',
    default => 'Après 2000',
};
echo $decade . PHP_EOL;

/* ---------------------------------------------------------------------------
   7. TABLEAUX
   --------------------------------------------------------------------------- */
echo PHP_EOL . '=== 7. Tableaux ===' . PHP_EOL;

// Tableau indexé : une liste, les cases sont numérotées à partir de 0
$albums = ['Amoureux de Paname', 'Laisse Béton', 'Marche à l\'ombre'];
echo $albums[0] . PHP_EOL;
echo 'Nombre d\'albums : ' . count($albums) . PHP_EOL;
$albums[] = 'Le Retour de Gérard Lambert'; // ajoute à la fin
echo 'Dernier : ' . end($albums) . PHP_EOL;

// Tableau associatif : des cases nommées (clé => valeur)
$album = [
    'title' => 'Marche à l\'ombre',
    'year' => 1980,
    'live' => false,
];
echo $album['title'] . ' (' . $album['year'] . ')' . PHP_EOL;
$album['label'] = 'Polydor'; // ajoute une clé
var_dump(isset($album['label']), isset($album['producer'])); // la clé existe-t-elle ?

// Tableau de tableaux : la discographie (extrait)
$discography = [
    ['title' => 'Amoureux de Paname', 'year' => 1975],
    ['title' => 'Laisse Béton (Place de ma Mob)', 'year' => 1977],
    ['title' => 'Ma gonzesse', 'year' => 1979],
    ['title' => 'Marche à l\'ombre', 'year' => 1980],
    ['title' => 'Le Retour de Gérard Lambert', 'year' => 1981],
    ['title' => 'Morgane de toi', 'year' => 1983],
    ['title' => 'Mistral gagnant', 'year' => 1985],
    ['title' => 'Putain de camion', 'year' => 1988],
    ['title' => 'Marchand de cailloux', 'year' => 1991],
    ['title' => 'Renaud cante el\' Nord', 'year' => 1993],
    ['title' => 'À la Belle de Mai', 'year' => 1994],
    ['title' => 'Les Introuvables', 'year' => 1995],
    ['title' => 'Renaud chante Brassens', 'year' => 1996],
    ['title' => 'Boucan d\'enfer', 'year' => 2002],
    ['title' => 'Rouge Sang', 'year' => 2006],
    ['title' => 'Molly Malone : Balade irlandaise', 'year' => 2009],
    ['title' => 'Renaud', 'year' => 2016],
    ['title' => 'Les Mômes et les Enfants d\'abord !', 'year' => 2019],
    ['title' => 'Métèque', 'year' => 2022],
];
echo $discography[3]['title'] . PHP_EOL;     // première clé : la ligne, seconde : la colonne
echo count($discography) . ' albums' . PHP_EOL;

// Une famille de fonctions utiles
var_dump(in_array('Rouge Sang', array_column($discography, 'title'))); // la valeur est-elle dans la liste ?
echo implode(' | ', array_slice(array_column($discography, 'year'), 0, 5)) . PHP_EOL; // 5 premières années

/* ---------------------------------------------------------------------------
   8. BOUCLES
   --------------------------------------------------------------------------- */
echo PHP_EOL . '=== 8. Boucles ===' . PHP_EOL;

// foreach : parcourir un tableau (la boucle la plus utilisée en PHP)
// D'abord un tableau simple : $title prend successivement chaque valeur
foreach ($albums as $title) {
    echo $title . PHP_EOL;
}

// Avec la position (la clé) de chaque valeur
foreach ($albums as $index => $title) {
    echo ($index + 1) . '. ' . $title . PHP_EOL;
}

// Puis un tableau de tableaux : chaque $item est un album complet
foreach (array_slice($discography, 0, 3) as $item) {
    echo $item['year'] . ' : ' . $item['title'] . PHP_EOL;
}

// Sur un tableau associatif, la clé est le nom de la case
foreach (array_slice($album, 0, 2) as $key => $value) {
    echo "$key = $value" . PHP_EOL;
}

// for : un compteur
for ($i = 0; $i < 3; $i++) {
    echo 'Tour ' . $i . PHP_EOL;
}

// while : tant qu'une condition est vraie
$i = 0;
while ($discography[$i]['year'] < 1980) {
    echo 'Avant 1980 : ' . $discography[$i]['title'] . PHP_EOL;
    $i++;
}

// continue passe au tour suivant ; break sort de la boucle
foreach ($discography as $item) {
    if ($item['year'] < 2000) {
        continue;
    }
    if ($item['year'] > 2010) {
        break;
    }
    echo 'Années 2000 : ' . $item['title'] . PHP_EOL;
}

// Un total : on cumule dans une variable
$total = 0;
foreach ($discography as $item) {
    $total += $item['year'] >= 1990 ? 1 : 0;
}
echo "$total albums depuis 1990" . PHP_EOL;

/* ---------------------------------------------------------------------------
   9. FONCTIONS
   --------------------------------------------------------------------------- */
echo PHP_EOL . '=== 9. Fonctions ===' . PHP_EOL;

// Une fonction : un bloc de code nommé, réutilisable.
// Paramètres typés, type de retour, valeur par défaut.
function ageAtRelease(int $releaseYear, int $birthYear = 1952): int
{
    return $releaseYear - $birthYear;
}

echo 'Âge en 1975 : ' . ageAtRelease(1975) . PHP_EOL;
echo 'Âge en 2022 : ' . ageAtRelease(2022) . PHP_EOL;

// Une fonction ne voit pas les variables du dehors : on les passe en paramètre
function decade(int $year): string
{
    return match (true) {
        $year < 1980 => 'Années 70',
        $year < 1990 => 'Années 80',
        $year < 2000 => 'Années 90',
        default => 'Après 2000',
    };
}
echo decade(1985) . PHP_EOL;

// Fonctions fournies par PHP (chaînes, tableaux) : on ne les écrit pas, on les cherche dans la doc
echo strtoupper('renaud') . ' ' . strlen('renaud') . PHP_EOL;
var_dump(str_contains('Mistral gagnant', 'gagnant'));

// array_filter et array_map avec une fonction fléchée (fn) : filtrer, transformer
$recent = array_filter($discography, fn(array $a) => $a['year'] >= 2016);
$titles = array_map(fn(array $a) => $a['title'], $recent);
echo implode(', ', $titles) . PHP_EOL;

// Une fonction ne fait qu'une chose : on peut les composer
function describe(array $album): string
{
    return $album['title'] . ' (' . $album['year'] . ', ' . decade($album['year']) . ')';
}
echo describe($discography[6]) . PHP_EOL;
