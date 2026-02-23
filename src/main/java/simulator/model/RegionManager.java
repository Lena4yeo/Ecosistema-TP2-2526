package simulator.model;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import javax.xml.crypto.dsig.keyinfo.RetrievalMethod;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.misc.Vector2D;

public class RegionManager implements AnimalMapView{

    private int cols;
    private int rows;
    private int width;
    private int height;
    private int regionWidth;
    private int regionHeight;
    private Region[][] regions;
    private Map<Animal, Region> animalRegion;

    // ---- CONSTRUCTORA -----
    /*
        Tiene que almacenar los parámetros en los atributos correspondientes, 
        y calcular la anchura y altura de una celda 
        ( dividir anchura/altura total por el número de columnas/filas) 
        y almacenarlo en los atributos correspondientes. 
        Además, debe inicializar la matriz regions con regiones de tipo DefaultRegion 
        (usando la constructora por defecto) e inicializar animalRegion con una estructura de datos adecuada.
    */
    public RegionManager(int cols, int rows, int width, int height){
        this.cols = cols;
        this.rows = rows;
        this.width = width;
        this.height = height;
        this.regionWidth = width / cols;
        this.regionHeight = height / rows;
        this.regions = new Region[rows][cols];
        this.animalRegion = new HashMap<>();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                regions[i][j] = new DefaultRegion();
            }
        }
    }


    // ---- METODOS NECESARIOS --------

    //modifica la región localizada en la columna row y fila col a r. 
    // Además añade todos los animales que estaban en la región anterior a r y 
    // actualiza sus entradas en animalRegion.
    void setRegion(int row, int col, Region r){
        Region oldRegion = regions[row][col];
        regions[row][col] = r;
        for(Animal a : oldRegion.getAnimals()){
            r.addAnimal(a);
            animalRegion.put(a, r);
        }
    }

    public void registerAnimal(Animal a) {
        a.init(this);
        Region region = getRegionForPosition(a.getPosition());
        region.addAnimal(a);
        animalRegion.put(a, region);
    }
        
    public void unregisterAnimal(Animal a) {
        Region region = animalRegion.get(a);
        if (region != null) {
            region.removeAnimal(a);
            animalRegion.remove(a);
        }
    }
    
    public void updateAnimalRegion(Animal a) {
        Region currentRegion = animalRegion.get(a);
        Region newRegion = getRegionForPosition(a.getPosition());
        if (currentRegion != newRegion) {
            currentRegion.removeAnimal(a);
            newRegion.addAnimal(a);
            animalRegion.put(a, newRegion);
        }
    }

    void updateAllRegions(double dt){
        for(int i = 0; i < rows; i++){
            for (int j = 0; j < cols; j++) {
                regions[i][j].update(dt);
            }
        }

    }

    // metodo auxiliar para encontrar la region de una posicion
    private Region getRegionForPosition(Vector2D pos) {
        int col = (int) (pos.getX() / regionWidth);
        int row = (int) (pos.getY() / regionHeight);
        col = Math.max(0, Math.min(col, cols - 1));
        row = Math.max(0, Math.min(row, rows - 1));
        return regions[row][col];
    }

    // ---- METODOS GETTERS POR IMPLEMENTAR -------
    @Override
    public int getCols() {
        return cols;
    }

    @Override
    public int getRows() {
        return rows;
    }

    @Override
    public int getWidth() {
       return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public int getRegionWidth() {
        return regionWidth;
    }

    @Override
    public int getRegionHeight() {
       return regionHeight;
    }

    @Override
    public double getFood(AnimalInfo a, double dt) {
        Region region = animalRegion.get(a);
        if (region != null) {
            return region.getFood(a, dt);
        }
        return 0.0;
    }

    @Override
    public List<Animal> getAnimalsInRange(Animal a, Predicate<Animal> filter) {
        List<Animal> result = new ArrayList<>();
        double x = a.getPosition().getX();
        double y = a.getPosition().getY();
        double range = a.getSightRange();
        int minCol = Math.max(0, (int) ((x - range) / regionWidth));
        int maxCol = Math.min(cols - 1, (int) ((x + range) / regionWidth));
        int minRow = Math.max(0, (int) ((y - range) / regionHeight));
        int maxRow = Math.min(rows - 1, (int) ((y + range) / regionHeight));
        for (int i = minRow; i <= maxRow; i++) {
            for (int j = minCol; j <= maxCol; j++) {
                for (Animal animal : regions[i][j].getAnimals()) {
                    if (animal != a && a.getPosition().distanceTo(animal.getPosition()) <= range && filter.test(animal)) {
                    result.add(animal);
                    }
                }
            }
        }
    
        return result;
    }
    

    @Override
    public JSONObject asJSON() {
        JSONObject json = new JSONObject();
        JSONArray regionsArray = new JSONArray();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                JSONObject regionObj = new JSONObject();
                regionObj.put("row", i);
                regionObj.put("col", j);
                regionObj.put("data", regions[i][j].asJSON());
                regionsArray.put(regionObj);
            }
        }
        json.put("regions", regionsArray);
        return json;
    }
    
}
