package simulator.model;

public class DefaultRegion extends Region{

    public DefaultRegion() {
        super();
    }

   /*
    La clase DefaultRegion representa una región que da comida sólo a animales herbívoros.
    No tiene constructoras (solo la constructora por defecto, que está definida automáticamente),
    Su método getfood(a,dt) devuelve 0.0 si el animal que pide comida es carnívoro, 
    y lo siguiente si es herbívoro donde n es el número de animales herbívoros en la región:
    */



   @Override
   public void update(double dt) {
       // el update no hace nada
       
   }

   // recorre la lista de animales y mira si es hervíboro
   // si no lo es, devuelve 
   @Override
   public double getfood(AnimalInfo a, double dt) {
        if(a.getDiet() == Diet.CARNIVORE){
            return 0.0;
        } 

        int n = countHervibores();
        double herviboro = 60.0*Math.exp(-Math.max(0, n-5.0)*2.0)*dt;
        return herviboro;
   }

   public int countHervibores(){
        int herviboros = 0;
        for(Animal a : animals){
            if(a.diet == Diet.HERVIBORE){
                herviboros++;
            }
        }
        return herviboros;
   }
    
}
