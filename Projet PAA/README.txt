Pour lancer le programme, lancer la classe Main.


Concernant l'algorithme de résolution automatique, nous avons implémenté un moyen
plus efficace de trouver une affectation au coût réduit.
Il part de l'algorithme pseudo-code suggéré dans l'énoncé légèrement modifié.
Avec cet algorithme, la solution finale n'est pas toujours optimale
car la recherche finit par se bloquer dans un minima local qui n'est pas
forcément le minima global.
Pour palier à ce problème, on répète cet algorithme un certain nombre de fois
en mémorisant la meilleure affectation, pour garantir plus de chances de trouver
une affectation de coût minimal, tout en gardant une durée de résolution rapide
(moins d'une seconde pour n=26).