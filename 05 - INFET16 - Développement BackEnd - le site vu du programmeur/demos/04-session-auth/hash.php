<?php
// Hacher et vérifier un mot de passe : php hash.php [mot de passe]

$password = $argv[1] ?? 'mistral';

// password_hash : algorithme (bcrypt), coût et sel sont inclus dans le résultat
$hash = password_hash($password, PASSWORD_DEFAULT);
echo "Hash : $hash" . PHP_EOL;

// Deux hachages du même mot de passe sont différents (le sel est aléatoire)...
echo 'Second hash : ' . password_hash($password, PASSWORD_DEFAULT) . PHP_EOL;

// ... mais password_verify retrouve le sel dans le hash et compare
var_dump(password_verify($password, $hash));      // true
var_dump(password_verify('autre chose', $hash));  // false

// Ne jamais comparer avec == : on ne peut pas retrouver le mot de passe à partir du hash.
// Ne jamais stocker le mot de passe en clair.
