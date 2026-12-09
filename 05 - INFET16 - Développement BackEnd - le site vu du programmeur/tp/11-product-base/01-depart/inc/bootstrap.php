<?php

// Point de départ de chaque page : session, fichiers communs et connexion à la base

session_start();

require __DIR__ . '/db.php';
require __DIR__ . '/functions.php';
require __DIR__ . '/../src/User.php';

// Injection de dépendance : la connexion est créée ici, une seule fois, puis donnée à la classe User
User::setConnection(connectDb());

// Étape 1 : faire de même pour Product (garder la connexion dans une variable pour la partager)
