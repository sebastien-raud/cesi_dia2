<?php $title = 'Contact'; include 'header.php' ?>

<h1>Nous contacter</h1>

<h2>Contact</h2>
<address>
    L'Atelier du Meuble<br>
    12 rue des Artisans, 44000 Nantes<br>
    <a href="tel:+33240000000">02 40 00 00 00</a> ·
    <a href="mailto:contact@atelier-du-meuble.fr">contact@atelier-du-meuble.fr</a>
</address>

<h2>Nous écrire</h2>
<form>
    <div>
        <label for="name">Votre nom* :</label>
        <input type="text" id="name" name="name" placeholder="Martine Dupont" required>
    </div>
    <div>
        <label for="email">Votre email* :</label>
        <input type="email" id="email" name="email" placeholder="martine.dupont@gmail.com" required>
    </div>
    <div>
        <label for="message">Votre message* :</label>
        <textarea id="message" name="message" placeholder="Bonjour,..." required></textarea>
    </div>
    <div>
        <button type="submit">Envoyer</button>
        <button type="reset">Annuler</button>
    </div>
</form>

<?php include 'footer.php' ?>
