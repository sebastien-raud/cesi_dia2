<?php

// Point de départ de chaque page : session, fichiers communs et connexion à la base

session_start();

require __DIR__ . '/db.php';
require __DIR__ . '/functions.php';
require __DIR__ . '/../src/User.php';
require __DIR__ . '/../src/Product.php';

// Injection de dépendance : la connexion est créée ici, une seule fois, puis donnée aux classes
$pdo = connectDb();
User::setConnection($pdo);
Product::setConnection($pdo);
