<?php

// Les pages du site : fichier => libellé du lien. Pour ajouter une page, une ligne ici
$links = [
    'index.php' => 'Accueil',
    'contact.php' => 'Contact',
    'cgv.php' => 'CGV',
    'legals.php' => 'Mentions légales',
    'faq.php' => 'FAQ',
];

// Le fichier de la page demandée par le navigateur
$current = basename($_SERVER['SCRIPT_NAME']);

?>
<nav>
    <?php foreach ($links as $file => $label) : ?>
        <?php if ($file === $current) : ?>
            <strong><?= $label ?></strong>
        <?php else : ?>
            <a href="<?= $file ?>"><?= $label ?></a>
        <?php endif ?>
    <?php endforeach ?>
</nav>
