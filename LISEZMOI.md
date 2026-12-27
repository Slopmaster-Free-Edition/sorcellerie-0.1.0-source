# Sorcellerie 0.7.1
Jamais compilé par moi. Minecraft 26.3 / NeoForge.

## Comment tester
Les objets sont dans l'onglet créatif « Sorcellerie ». Pour les butins (mandragore, cisailles, herbes, piège),
passer en survie (`/gamemode survival`) : casser un bloc en créatif ne déclenche rien. Hors mode paisible.

Positions dans les machines : L = ligne (1 à 3), C = colonne (1 à 9).

### 0.4.0
- Boiseries : fabriquer escaliers, dalles, barrières, portillons, portes avec des planches de sorbier, aulne, aubépine ; les poser, les casser.
- Mandragore : planter les graines sur terre labourée, poudre d'os jusqu'à maturité, casser DE JOUR en survie. Créature, cri, nausée, lenteur, cécité.
- Critter Snare : Mutandis sur une pousse vanilla (1 chance sur 4). `/summon frog` ou `/summon bat` sur le piège, puis le casser en survie.

### 0.5.0
- Grassper : Mutandis sur une herbe courte. Clic droit avec un objet pour le poser, à main vide pour le reprendre (l'objet n'est pas affiché).
- Jarre : 3 boules d'argile = jarre molle, cuite au four vanilla = jarre en argile.
- Four de sorcière (8 barreaux de fer autour d'un four) : bûche ou pousse en L1C1, charbon en L3C1, jarres en L3C9.
  Après 10 s : cendre en L2C5, fumée en L2C8. Sorbier = fumée fétide, aulne = souffle magique, aubépine = odeur de pureté.
  Fumée : 25 % seul, 50 % avec 1 entonnoir, 80 % avec 2, 100 % avec 2 filtrés (collés sur les côtés ou le dessus).
- Distillateur : autel complet (6 blocs avec tapis) à 14 blocs ou moins. Ingrédients en L1C2 à L1C4, jarres vides en L3C1.
  Sorties en L1C8, L1C9, L2C8, L2C9 après 10 s. Essai : fumée fétide + cendre de bois = impureté puante.
  Autres : odeur de pureté + impureté = esprit de l'au-delà + goutte de chance ; souffle magique + racine de mandragore = esprits distillés ;
  fumée fétide seule = huile de vitriol ; fumée fétide + pierre accordée = pierre fondue ; souffle magique + impureté = tormentum ;
  odeur de pureté + glintweed + lapis = larme de la déesse ; diamant + vitriol = vapeur de diamant ;
  cœur de démon + vitriol = sang de démon ; impureté + cœur de démon = mal raffiné.
- Rouet (planches de sorbier, bâtons, fer) : entrées en L1C2, L2C1, L2C3, L3C2 ; sortie en L2C2 après 5 s.
  3 spanish moss + brindille d'Ent = armature ; armature + laine blanche + ficelle = poupée ;
  pépite d'or + ficelle = fil d'or ; 3 ficelles + fil d'or = tissu imprégné ; 4 cotons vaporeux = fil d'attrape-rêves.
- Vérifier aussi : fermer puis rouvrir le monde, le contenu des machines doit rester ; casser une machine doit lâcher son contenu.

### 0.6.0
- Four, distillateur, rouet : nouveaux écrans (tes images). Les positions « L/C » ci-dessus ne servent plus.
  Distillateur : 3 emplacements d'ingrédients, jarre en argile cuite dans le slot du dessous.
- Marmite (7 lingots de fer en forme de seau) : la poser sur feu, lave, magma ou feu de camp, autel à 14 blocs, clic droit avec un seau d'eau.
  Jeter les ingrédients UN PAR UN dans l'ordre : seau de lave, redstone, poudre lumineuse, quartz, pierre = pierre accordée.
  3 lingots d'or = calice. Récupérer à main vide ou avec une fiole. Mauvais ordre = cendres.

### 0.7.0
- Chaux vive : cuire de la calcite. Craie rituelle : cendre de bois + chaux vive (50 usages).
- Dessiner : clic droit sur le dessus d'un bloc ; accroupi = glyphe du coeur (au centre).
- Petit cercle : 3 glyphes au milieu de chaque côté, à 3 blocs du coeur (12). Moyen : 5 par côté à 5 blocs (20). Grand : 7 par côté à 7 blocs (28).
- Jeter les objets dans le cercle puis clic droit à main vide sur le coeur.
  Liaison : petit cercle blanc, kit de lien rempli + poupée.
  Éclipse : petit cercle blanc + moyen cercle rouge, dépôt solaire + goutte de chance, autel à 3000.
- Kit de lien (fiole + ficelle + papier ou porte) : clic droit sur une créature.
- Marmite : craies violette, rouge et dorée.

### 0.7.1
- Distillateur : 3e emplacement à gauche. Larme de la déesse possible ; volonté concentrée = esprits distillés + verrue du Nether + kit de lien vide.
- JEI (installer JEI pour 26.3) : recettes du four, du distillateur, du rouet et de la marmite (ordre de lancer de gauche à droite).

## Choix provisoires, à valider
- Le distillateur exige un autel mais ne consomme pas encore de puissance.
- « Charbon ou cendre » : le four ne produit que de la cendre.
- « Gold Nodule » remplacé par la pépite d'or ; « Wool » = laine blanche.
- 1 charbon = 8 bûches. Textures empruntées à Minecraft.

## Pas encore fait
- En survie : poudre de diamant, brindille d'Ent, cœur de démon (créatif seulement).
- Volonté concentrée (il faut le Taglock), chaudron, autres recettes de la marmite, étagère à poupées, bol sacrificiel, brasero, autel du loup.
- Chapitres 5 à 12.
