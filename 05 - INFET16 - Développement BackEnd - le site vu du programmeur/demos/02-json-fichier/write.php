<?php
// Écrire un fichier JSON : à lancer avec  php write.php
// Le résultat est écrit dans copie.json : albums.json reste intact (copie.json est ignoré par git).

// 1. Lire les données existantes
$albums = json_decode(file_get_contents(__DIR__ . '/albums.json'), true);

// 2. Modifier le tableau en mémoire
$albums[] = ['title' => 'Mistral gagnant', 'year' => 1985];

// 3. Le retransformer en texte JSON
// JSON_PRETTY_PRINT : lisible (indenté) ; JSON_UNESCAPED_UNICODE : garde les accents au lieu de é
$json = json_encode($albums, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
echo $json . PHP_EOL;

// 4. Écrire le texte dans le fichier (le remplace entièrement)
// LOCK_EX : verrou pendant l'écriture, pour limiter les accès simultanés
$bytes = file_put_contents(__DIR__ . '/copie.json', $json, LOCK_EX);
echo "$bytes octets écrits" . PHP_EOL;

// Point de vigilance : le fichier est réécrit en entier à chaque fois.
// Deux scripts qui lisent puis écrivent en même temps : le dernier écrase le travail de l'autre.
// C'est une des raisons de passer à une base de données.
