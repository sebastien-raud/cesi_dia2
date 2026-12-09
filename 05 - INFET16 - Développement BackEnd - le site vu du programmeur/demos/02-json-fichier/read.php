<?php
// Lire un fichier JSON : à lancer avec  php read.php

// 1. Lire le contenu du fichier : une chaîne de caractères
$json = file_get_contents(__DIR__ . '/albums.json');
echo "Texte lu :" . PHP_EOL . $json . PHP_EOL;

// 2. Transformer le texte en tableau PHP
// Le second argument true donne des tableaux associatifs (sans lui, on obtient des objets)
$albums = json_decode($json, true);
var_dump(is_array($albums));

// 3. Utiliser les données comme n'importe quel tableau
foreach ($albums as $album) {
    echo $album['year'] . ' : ' . $album['title'] . PHP_EOL;
}

// Un JSON invalide ne lève pas d'erreur : json_decode renvoie null
$broken = json_decode('[{"title": "Sans fin"', true);
var_dump($broken);
echo 'Erreur : ' . json_last_error_msg() . PHP_EOL;
