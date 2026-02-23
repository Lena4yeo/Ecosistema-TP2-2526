package simulator.model;

import java.util.List;

/* enunciado: 
El método select selecciona para el animal a un animal de la lista as según los criterios de la estrategia concreta 
(se supone que el objeto que corresponde al animal a invocará a select). 
Si la lista está vacía, siempre devuelve null. Se supone que a no aparece en la lista as.
*/
public interface SelectionStrategy {
	Animal select(Animal a, List<Animal> as);
}
