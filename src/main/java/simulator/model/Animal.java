package simulator.model;

import  org.json.JSONObject;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public abstract class Animal implements AnimalInfo, Entity{

    // -------- METODOS MINIMOS QUE SE DEBEN IMPLEMENTAR -------

    protected String geneticCode;
    protected Diet diet;
    protected State state;
    protected Vector2D pos;
    protected Vector2D dest;
    protected double energy;
    protected double speed;
    protected double age;
    protected double desire;
    protected double sightRange;
    protected Animal mateTarget;
    protected Animal baby;
    protected AnimalMapView regionMngr;
    protected SelectionStrategy mateStrategy;


    // --------- CONSTRUCTORES ----------
    // la primera para crear los objetos iniciales y la segunda para cuando nazca un animal.

    /*
    donde geneticCode tiene que ser una cadena de caracteres no vacía, sightRange y initSpeed números positivos y mateStrategy no es null. Hay que lanzar una excepción correspondiente con un mensaje informativo si algún valor es incorrecto (p.ej., IllegalArgumentException).
    Los valores de geneticCode, diet, sightRange, pos, y mateStrategy se inicializan a los valores recibidos. Inicializa speed a Utils.getRandomizedParameter(initSpeed, 0.1) — ver este método en la clase Utils. Nótese que el valor de pos puede ser null y en ese caso se inicializa a un valor aleatorio en el método init (no en la constructora, ver la descripción del método init).
    Aparte de los valores recibidos, hay que inicializar los otros atributos de la siguiente manera: state es NORMAL, energy es 100.0, desire es 0.0, y dest, mateTarget, baby y regionMngr son null.
    
    */
    protected Animal(String geneticCode, Diet diet, double sightRange, double initSpeed, SelectionStrategy mateStrategy, Vector2D pos){
        if (geneticCode == null || geneticCode.isBlank()) {
            throw new IllegalArgumentException("geneticCode no puede estar vacio");
        }
        if (diet == null) {
            throw new IllegalArgumentException("diet no puede ser null");
        }
        if (sightRange <= 0) {
            throw new IllegalArgumentException("sightRange tiene que ser > 0");
        }
        if (initSpeed <= 0) {
            throw new IllegalArgumentException("initSpeed tiene que ser > 0");
        }
        if (mateStrategy == null) {
            throw new IllegalArgumentException("mateStrategy no puede ser null");
        }
    
        this.geneticCode = geneticCode ;
        this.diet = diet;
        this.pos = pos;
        this.mateStrategy = mateStrategy;
        this.speed = Utils.getRandomizedParameter(initSpeed, 0.1);
        this.sightRange = sightRange;
        this.state = State.NORMAL;
        this.energy = 100.0;
        this.desire = 0.0;
        this.age = 0.0;
        this.dest = null;
        this.mateTarget = null;
        this.baby = null;
        this.regionMngr = null;  
    }

    /*
    Hay que inicializar los atributos de la siguiente manera: dest, baby, mateTarget y regionMngr son null, 
    state es NORMAL, desire es 0.0, geneticCode y diet los hereda de p1, mateStrategy lo hereda de p2, 
    energy es la media de las energías de p1 y p2, pos es una posición aleatoria cerca de p1 usando por ejemplo:
    
    */

    protected Animal(Animal p1, Animal p2){

          this.dest = null;
          this.baby = null;
          this.mateTarget = null;
          this.regionMngr = null;
          this.state = State.NORMAL;
          this.desire = 0.0;
          this.geneticCode = p1.getGeneticCode();
          this.diet = p1.getDiet();
          this.mateStrategy = p2.mateStrategy;
          this.energy = (p1.getEnergy() + p2.getEnergy()) / 2.0;
          // posicion aleatoria cerca de p1 
          this.pos = p1.getPosition().plus(Vector2D.get_random_vector(-1, 1).scale(60.0 * (Utils.RAND.nextGaussian() + 1.0)));
          this.sightRange = Utils.getRandomizedParameter((p1.getSightRange() + p2.getSightRange()) / 2.0, 0.2);
          this.speed = Utils.getRandomizedParameter((p1.getSpeed() + p2.getSpeed()) / 2.0, 0.2);
          this.age = 0.0;

    }

    //---------- METODOS NECESARIOS --------------
    //el gestor de regiones invocará a este método al añadir el animal a la simulación:
    public void init(AnimalMapView regMngr) {
        this.regionMngr = regMngr;
        if(pos == null){
            double x = Utils.RAND.nextDouble(regionMngr.getWidth());
            double y = Utils.RAND.nextDouble(regionMngr.getHeight());
            pos = new Vector2D(x,y);
        } else {
            adjustPosition();
        }
        double destX = Utils.RAND.nextDouble(regionMngr.getWidth());
        double destY = Utils.RAND.nextDouble(regionMngr.getHeight());
        dest = new Vector2D(destX, destY);
    }
      
      Animal deliverBaby(){
        Animal baby = this.baby;
        this.baby = null;
        return baby;
      }

      protected void move(double speed){
        pos = pos.plus(dest.minus(pos).direction().scale(speed));
      }
      
      // NORMAL, MATE, HUNGER, DANGER, DEAD
      protected void setState(State state) {
        this.state = state;
        switch (state) {
        case NORMAL:
            setNormalStateAction();
            break;
        case HUNGER:
            setHungerStateAction();
            break;
        case MATE:
            setMateStateAction();
            break;
        case DEAD:
            setDeadStateAction();
            break;
        case DANGER:
            setDangerStateAction();
            break;
        }
    }

    // METODOS ABSTRACTOS QUE TIENEN QUE IMPLEMENTAR SHEEP,WOLF...
    protected abstract void setNormalStateAction();
    protected abstract void setMateStateAction();
    protected abstract void setHungerStateAction();
    protected abstract void setDangerStateAction();
    protected abstract void setDeadStateAction();

    // -------- METODOS DE ANIMALINFO.JAVA -----------
    @Override
    public void update(double dt) {
        if(energy == 0){
            state = State.DEAD;
        }else{
            energy--;
            age--;
        }
    }

    @Override
    public State getState() {
        return state;
    }

    @Override
    public Vector2D getPosition() {
        return pos;
    }

    @Override
    public String getGeneticCode() {
        return geneticCode;
    }

    @Override
    public Diet getDiet() {
        return diet;
    }

    @Override
    public double getSpeed() {
        return speed;
    }

    @Override
    public double getSightRange() {
        return sightRange;
    }

    @Override
    public double getEnergy() {
        return energy;
    }

    @Override
    public double getAge() {
        return age;
    }

    @Override
    public Vector2D getDestination() {
        return dest;
    }

    @Override
    public boolean isPregnant() {
        return baby != null;
    }

    @Override
    public JSONObject asJSON() {
        JSONObject json = new JSONObject();
        json.put("pos", pos.asJSONArray());
        json.put("gcode", geneticCode);
        json.put("diet", diet.name());
        json.put("state", state.name());
        return json;
    }

    protected void adjustPosition() {
        double x = pos.getX();
        double y = pos.getY();
        int width = regionMngr.getWidth();
        int height = regionMngr.getHeight();
        while (x >= width)
        x = x - width;
        while (x < 0)
        x = x + width;
        while (y >= height)
        y = y - height;
        while (y < 0)
        y = y + height;
        pos = new Vector2D(x, y);
        }
        protected boolean isOutOfMap() {
        double x = pos.getX();
        double y = pos.getY();
        return x < 0 || x >= regionMngr.getWidth() || y < 0 || y >= regionMngr.getHeight();
        }
    
}
