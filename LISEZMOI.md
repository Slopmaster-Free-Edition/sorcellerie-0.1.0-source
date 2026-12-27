# Sorcellerie 0.8.0

Minecraft 26.3, NeoForge. JEI facultatif.
Pas encore compilée : ton dépôt est en 0.6.1, cette version contient aussi toutes les 0.7.

## Mes questions
1. **Entonnoir filtré :** un seul doit-il donner 100 % ? (Aujourd'hui : il en faut deux, comme au chapitre 4.)
2. **Soft Clay (n°57) :** combien de Soft Clay pour une jarre en argile molle ? (Recette absente.)
3. **Goutte de chance au four (§4) :** quand le four doit-il en produire ?
4. **Raté à la marmite (« useless Ash ») :** cendre de bois normale (actuel) ou nouvelle cendre inutile ?
5. **Taglock de joueur en solo :** le clic sur un lit doit-il te prendre comme cible ?
6. **Wispy Cotton :** recette provisoire en survie, ou attendre le monde des esprits ?
7. **Brindille d'Ent, cœur de démon, poudre de diamant, dépôt solaire :** recettes provisoires, ou attendre les créatures ?
8. **Chaux vive :** la calcite comme « calcaire » te convient ?
9. **Cercles :** glyphes alignés au milieu de chaque côté, cela te convient ?

## Mes demandes
- Faire Commit puis Push, et m'écrire « vérifie » pour que je lise la compilation.
- M'envoyer une capture de ce qui est laid ou décalé (textures, écrans).

## Tests à faire
Objets dans l'onglet créatif « Sorcellerie ». Butins et cassage : en survie, hors mode paisible.

### Nouveau en 0.8
- **Textures :** toutes dessinées pour le mod. Regarder l'onglet créatif, poser des blocs, faire pousser une culture.
- **Four :** mettre du charbon, des planches, un bâton puis un seau de lave comme combustible. Il ne sort que de la cendre.
  La flamme doit baisser, et le seau vide rester. 1 charbon brûle 8 bûches.
- **Distillateur sans autel :** fumée fétide + cendre de bois + 1 jarre vide. Résultat en 10 s, rien à côté n'est requis.
- **Distillateur avec autel** (6 blocs avec tapis à 14 blocs ou moins) : la même recette prend 5 s (attendre 2 s après avoir posé l'autel).

### 0.7 (jamais compilée)
- **3e emplacement :** odeur de pureté + glintweed + lapis-lazuli = larme de la déesse.
- **JEI :** touche R ou U sur une jarre. Recettes du four, distillateur, rouet et marmite.
- **Craies :** calcite cuite = chaux vive ; chaux vive + cendre de bois = craie rituelle (50 usages).
  Clic droit sur de la pierre ou de la terre ; accroupi = glyphe du cœur.
- **Cercles :** petit = à 3 blocs du cœur, 3 glyphes au milieu de chaque côté. Moyen = à 5 blocs, 5 par côté. Grand = à 7 blocs, 7 par côté.
- **Liaison :** petit cercle blanc. Jeter dedans un kit de lien rempli (clic droit sur une créature) et une poupée, puis main vide sur le cœur.
- **Éclipse :** petit cercle blanc + moyen rouge, autel à 3000 de puissance, dépôt solaire + goutte de chance.
- **Volonté concentrée :** esprits distillés + verrue du Nether + taglock de joueur. En solo :
  `/give @s sorcellerie:bound_taglock_kit[custom_data={player:"true"}]`
- **Autel :** aconit, absinthe et coton ne comptent plus. **Marmite :** les feux de camp ne chauffent plus.

## Pas encore fait
- Autel : stock et recharge de puissance, chat familier, tête de Binky.
- Plantes : Grassper avec redstone et objet visible, crapauds et hiboux.
- Blocs : chaudron, étagère à poupées, bol sacrificiel, brasero, autel du loup.
- Rituels : invocation, infusion, malédiction, Chasseur cornu, Lilith. Kit de lien sur un lit.
- Chapitres 6 à 12 : brassage, poupées, vampires, loups-garous, miroirs, équipement, livres.

## Provisoire
La mandragore a l'apparence d'un poisson d'argent. « Gold Nodule » = pépite d'or (validé).
