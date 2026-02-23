package simulator.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

public abstract class Region implements FoodSupplier, Entity, RegionInfo{

    // ---- CONSTRUCTORA -----
    protected List<Animal> animals;

    public Region() {
        animals = new ArrayList<>();
    }

    
    // ----- METODOS NECESARIOS ------

    // añade el animal a la lista de animales.
    final void addAnimal(Animal a){
        animals.add(a);
    }

    // quita el animal de la lista de animales.
    final void removeAnimal(Animal a){
        animals.remove(a);
    }

    // devuelve una versión inmodificable de la lista de animales.
    final List<Animal> getAnimals(){
        return Collections.unmodifiableList(animals);
    }

    // devuelve una estructura JSON 
    @Override
    public JSONObject asJSON() {
        JSONObject json = new JSONObject();
        JSONArray animalsArray = new JSONArray();
        for (Animal a : animals) {
        animalsArray.put(a.asJSON());
        }
        json.put("animals", animalsArray);
        return json;
    }
    
}
