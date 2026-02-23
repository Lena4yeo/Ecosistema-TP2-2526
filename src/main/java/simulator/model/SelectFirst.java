package simulator.model;

import java.util.List;

// enunciado: devuelvo el primer animal de la lista as.
// si as está vacía -> devuelve null; si no -> devuelve el primer elemento.
public class SelectFirst implements SelectionStrategy{
    @Override
    public Animal select(Animal a, List<Animal> as){
        if(as.isEmpty() || as == null){ 
            return null;
        } else{
            return as.get(0);
        }
    }
}
