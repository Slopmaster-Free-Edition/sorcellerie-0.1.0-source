# Sorcellerie 0.2.0 : chapitre 2 et début du chapitre 3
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

## Nouveau en 0.2.0 (à tester ; jamais compilé par moi)
- 7 cultures : belladone, mandragore, artichaut d’eau, perce-neige, aconit, absinthe, coton vaporeux. Elles comptent dans la puissance de l’autel (20 max par type, 4 points).
- Mutandis : sur du blé planté, le transforme en culture du mod ; ailleurs, agit comme la poudre d’os.
- Herbes hautes : graines de mandragore, et de belladone si cassées à la houe (chance 5 %).

Valeurs non précisées, choisies par moi : chance 5 %, 1 produit et 1 à 3 graines par récolte, mutation au hasard parmi les cultures pouvant vivre à cet endroit, 1 Mutandis par fabrication.

## Manque encore au chapitre 3
- Mob mandragore (récolte de jour), Spanish Moss, Ember Moss, Glintweed, Critter Snare, arbres sorbier, aulne et aubépine.
- La Cendre de bois vient du four de sorcière (chapitre 4) : en créatif pour l’instant.

## Tes précisions (à appliquer)
1. Poupée : suivre la fiche n°108.
2. Ember Moss : obtenue d’abord par Mutandis, puis se propage une fois plantée.
3. Brew of Wolfsbane : dégâts accrus aux chiens, loups et loups-garous. Brew of Wolf Aconite : transforme en loup-garou.
4. Mutandis : belladone, cendre de bois, racine de mandragore, œuf.
