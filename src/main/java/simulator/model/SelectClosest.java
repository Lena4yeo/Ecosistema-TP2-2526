package simulator.model;

import java.util.List;

import simulator.misc.Vector2D;


// enunciado: devuelve el animal más cercano al animal a de la lista as.
//recorre la lista y se queda con el de menor distancia a a (usando posiciones Vector2D).
public class SelectClosest implements SelectionStrategy{

    @Override
    public Animal select(Animal a, List<Animal> as){
        if(as.isEmpty()){
            return null;
        }
        Animal elegido = as.get(0);
        Vector2D pos = a.getPosition();
        Vector2D mejor = as.get(0).getPosition();
        
        for(int i = 0; i < as.size(); i++){
            Vector2D candidato = as.get(i).getPosition();
            if(pos.distanceTo(candidato) <= pos.distanceTo(mejor)){
                mejor = candidato;
                elegido = as.get(i);
            }
        }

        return elegido;
    }
}
