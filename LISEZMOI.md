# Sorcellerie 0.9.0

Minecraft 26.3, NeoForge. JEI facultatif. Pas encore compilée.

## À confirmer
1. **« Chaudron de sorcière » :** j'ai compris la marmite (sa recette était celle du chaudron vanilla). Le « Witch's Cauldron » du chapitre 4 n'est pas codé : parlais-tu de lui ?
2. **Jarre en argile crue :** la Soft Clay est supprimée, mais la jarre avant cuisson reste (3 boules d'argile). D'accord ?
3. **Goutte de chance :** ajoutée à la marmite (racine de mandragore puis lingot d'or). Faut-il la retirer du distillateur, où elle est un sous-produit (§4) ?
4. **Taglock et porte :** ton texte dit « 1 Door/Paper » (n°79), donc les deux recettes existent. Retirer celle avec la porte ?
5. **Cercles :** ta forme donne 12, 24 et 36 glyphes (le texte disait 12, 20, 28). J'ai suivi ta forme.
6. **Rituels :** le cœur demande la craie dorée, donc même la Liaison n'est accessible qu'après la craie du Nether. Voulu ?

## Demandes
- Commit, Push, puis « vérifie ».
- Captures de ce qui ne fait pas assez « vanilla ».

## Tests de la 0.9
Butins et cassage : en survie, hors mode paisible.

- **Textures :** onglet créatif, culture de chaque plante, feuilles, portes.
- **Machines 3D :** poser four, distillateur, rouet (la façade se tourne vers toi), marmite, entonnoirs.
- **Tapis :** habiller les 6 autels ; le galon doré ne doit entourer que le contour. Casser un bloc : le contour se met à jour.
- **Spanish Moss :** la poser sur une colonne de bois ; le motif doit se répéter sans coupure.
- **Distillateur :** 3e emplacement à droite des deux premiers, flèche et sorties décalées. Vérifier la larme de la déesse.
- **Chaux vive :** calcite dans le four de sorcière (avec un combustible). Le four vanilla ne doit plus la produire.
- **Marmite :** recette avec un Mutandis au centre. Mandragore puis or = goutte de chance.
- **Craie dorée :** craie du Nether, jarre de volonté concentrée, lingot d'or. Elle seule dessine le cœur.
- **Cercles** (le cœur au centre) :
  - blanc (petit) : 3 glyphes en ligne à 2 blocs, sur les 4 côtés ;
  - rouge (moyen) : 5 en ligne à 4 blocs, plus 1 glyphe en diagonale (3, 3) à chaque coin ;
  - violet (grand) : 7 en ligne à 6 blocs, plus 2 en diagonale (4, 5) et (5, 4) à chaque coin.
- **Éclipse :** cercles blanc et rouge, jarre de souffle magique + goutte de chance au sol, autel à 3000.
- **Taglock :** accroupi + clic droit dans le vide = toi ; clic droit sur un lit = dernier joueur (connecté) qui y a dormi ;
  clic droit sur une créature = elle.

## Pas encore fait
- Autel : stock et recharge de puissance, chat familier, tête de Binky.
- Grassper avec redstone et objet visible ; crapauds, hiboux, Wispy Cotton en survie (on attend).
- Witch's Cauldron et brassage, étagère à poupées, bol sacrificiel, brasero, autel du loup.
- Autres rituels et chapitres 6 à 12.

## Créatif seulement pour l'instant
Brindille d'Ent, cœur de démon, poudre de diamant, graines de coton.
