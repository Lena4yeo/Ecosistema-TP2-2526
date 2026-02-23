package simulator.model;

import simulator.misc.Utils;

public class DynamicSupplyRegion extends Region{
    /*
    La clase DynamicSupplyRegion representa una región que da comida sólo a animales herbívoros, 
    pero la cantidad de comida puede decrecer/crecer. 
    Su constructora recibe la cantidad inicial de la comida (número positivo de tipo double) 
    y un factor de crecimiento (número no negativo de tipo double).
    */

    
    private double food;
    private double factor;
    public DynamicSupplyRegion(double initialFood, double factor) {
        super();
        if (initialFood <= 0) {
            throw new IllegalArgumentException("La comida inicial tiene que ser positiva");
        }
        if (factor < 0) {
            throw new IllegalArgumentException("Factor tiene que no ser negativo");
        }
        this.food = initialFood;
        this.factor = factor;
    }

    /*
        quita el valor devuelto a la cantidad de comida food que tiene la región actualmente. 
        Su método update incrementa, con probabilidad 0.5, 
        la cantidad de comida por dt*factor donde factor es el factor de crecimiento.
    */
    @Override
    public double getfood(AnimalInfo a, double dt) {
        if(a.getDiet() == Diet.CARNIVORE){
            return 0.0;
        } 

        int n = countHervibores();
        double amount = Math.min(food, 60.0 * Math.exp(-Math.max(0, n - 5.0) * 2.0) * dt);
        food -= amount;
        return amount;
   }

   public int countHervibores(){
        int count = 0;
        for(Animal a : animals){
            if(a.diet == Diet.HERVIBORE){
                count++;
            }
        }
        return count;
   }

    @Override
    public void update(double dt) {
        if (Utils.RAND.nextDouble() < 0.5) {
            food += dt * factor;
        }
    }
    


    
}
