# Sorcellerie 0.1.0 : chapitre 2 (Autel)
Cible : Minecraft 26.3, NeoForge 26.3.0.119, Java 25.
**Jamais compilé ni testé en jeu** (seulement la syntaxe Java et la validité des JSON).

## Compiler
- Sur PC avec JDK 25 et internet : `gradlew build` (Windows) ou `bash gradlew build`. Le .jar est dans `build/libs/`.
- Sans rien installer : envoyer tout le dossier (y compris `.github`) dans un dépôt GitHub, onglet Actions, télécharger `sorcellerie-jar`.

## Tester (en créatif)
1. Poser 6 autels en rectangle 2x3.
2. Clic droit sur le dessus de chaque autel avec un tapis.
3. Clic droit à main vide : puissance affichée.
4. Poser torche, bougie, candélabre, calice, crâne ou cœur de démon sur l'autel et recliquer.
5. Calice rempli : redstone en main principale + seau d'eau en main secondaire, clic droit sur le calice posé sur l'autel.

## Choix faits là où le cahier des charges ne précise pas (à valider)
- Le tapis est intégré au bloc (sinon il occuperait la place des objets posés sur l'autel).
- Un seul luminaire, un seul calice et une seule tête comptent (le meilleur de chaque).
- « Vines / Spanish Moss... » et « Dirt / Grass... » : un plafond commun par ligne.
- Bois écorcé compté avec sa bûche ; tiges de melon et citrouille comptées avec leur culture.
- Recette de l'autel sans forme, 1 bloc par fabrication.
- Textures provisoires : textures vanilla.

## Pas encore fait
- Recharge et stock de puissance (aucune valeur chiffrée dans le texte), bonus du chat familier.
- Plantes, mousses et arbres du mod dans le calcul (ils n'existent pas encore).
- Vin rouge, tête de Binky.
- En survie : sorbier (bûche), calice (marmite) et cœur de démon (démons) pas encore obtenables.
- Chapitres 3 à 12.

## Contradictions relevées dans le cahier des charges
1. Poupée : §7 dit « Poppet Frame + Spanish Moss », n°108 dit « Poppet Frame + Wool + String ».
2. Ember Moss : §3 dit qu'elle se propage naturellement, n°17 qu'elle vient d'une mutation de Spanish Moss.
3. « Brew of Wolfsbane » (n°10, n°72) contre « Brew of Wolf Aconite » (n°191).
4. Mutandis et Mutandis Extremis n'ont aucune fiche, et les ingrédients du Mutandis diffèrent (n°2 cite la Belladone, n°35 Wood Ash + Mandrake Root).
