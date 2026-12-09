<?php

class User
{
    // La connexion à la base est partagée par tous les utilisateurs : elle est injectée, pas créée ici
    private static PDO $pdo;

    public function __construct(
        public int $id,
        public string $username,
        public string $password_hash,
    ) {
    }

    // Reçoit la connexion de l'extérieur (voir bootstrap.php) : la classe ne sait pas où est la base
    public static function setConnection(PDO $pdo): void
    {
        self::$pdo = $pdo;
    }

    // Cherche un utilisateur par son identifiant ; retourne null s'il n'existe pas
    public static function findByUsername(string $username): ?User
    {
        // Requête préparée : la valeur est transmise à part, jamais collée dans le SQL
        $stmt = self::$pdo->prepare('SELECT id, username, password_hash FROM users WHERE username = :username');
        $stmt->execute(['username' => $username]);
        $row = $stmt->fetch();

        if ($row === false) {
            return null;
        }

        return new User($row['id'], $row['username'], $row['password_hash']);
    }
}
