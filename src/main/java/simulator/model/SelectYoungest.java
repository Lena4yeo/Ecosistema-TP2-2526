package simulator.model;

import java.util.List;

// enunciado: devuelve el animal más joven de la lista as.
// recorre la lista y se queda con el de menor edad.
public class SelectYoungest implements SelectionStrategy{
    @Override
    public Animal select(Animal a, List<Animal> as){
        // si la lista no está vacía, vamos comparando la edad del primero con el resto de animales
        if(as.isEmpty() || as == null){
            return null;
        }
        Animal elegido = as.get(0);
        for(int i = 1; i < as.size(); i++){
            if(as.get(i).getAge() < elegido.getAge()){
                elegido = as.get(i);
            }
        }
        return elegido;
    }
}
