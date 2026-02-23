package simulator.model;

import java.util.List;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

/*
    Es una clase que representa una oveja. 
    Es un animal herbívoro con código genético "Sheep". 
    Es un animal que no caza a otros animales,
     sólo come lo que proporciona la región en la que está,
      y puede emparejarse con otros animales con el mismo código genético.
*/

public class Sheep extends Animal{
    private Animal dangerSource;
    private SelectionStrategy dangerStrategy;

    // -------- CONSTRUCTORAS ----------
    public Sheep(SelectionStrategy mateStrategy, SelectionStrategy dangerStrategy,  Vector2D pos){
        // primero llamar a la superclase constructora de animal
        super("Sheep", Diet.HERVIBORE, 40.0, 35.0, mateStrategy, pos);
        this.dangerStrategy = dangerStrategy;
        this.dangerSource = null;
    }

    protected Sheep(Sheep p1, Animal p2){
        super(p1, p2); // llamando a la superclase constructora de animal 
        this.dangerStrategy = p1.dangerStrategy;
        this.dangerSource = null;

    }

    // -------- METODOS NECESARIOS -------------
    public void update(double dt){
        // 1. Si el estado es DEAD no hacer nada (volver inmediatamente).
        if(this.state == State.DEAD){
            return;
        }

        // 2. Actualizar el objeto según el estado del animal (ver la descripción abajo).
        switch(this.state){
            case NORMAL:
                updateNormal(dt);
                break;
            case DANGER:
                updateDanger(dt);
                break;
            case MATE:
                updateMate(dt);
                break;
        }

        // 3. Si la posición está fuera del mapa, ajustarla y cambiar su estado a NORMAL.
        if(isOutOfMap()){
            adjustPosition();
            setState(State.NORMAL);
        }

        // 4. Si energy es 0.0 o age es mayor de 8.0, cambiar su estado a DEAD.
        if(energy == 0.0 || age > 8.0){
            setState(State.DEAD);
        }
        // 5. Si su estado no es DEAD, pide comida al gestor de regiones usando getFood(this, dt) 
        // y se añade a su energy ( manteniéndolo siempre entre 0.0 y 100.0)
        if(state != State.DEAD){
            double food = regionMngr.getFood(this,dt);
            energy = Utils.constrainValueInRange(energy+food, 0.0, 100.0);
        }
    }

    private void updateNormal(double dt){
        advanceNormally(dt);
        if(dangerSource == null){
            // buscar otro animal peligroso
            findDangerSource(dt);

        } if(dangerSource != null){
            setState(State.MATE);
        }else if(desire > 65.0){
            setState(State.DANGER);
        }
    }

    private void advanceNormally(double dt){
        if( this.pos.distanceTo(this.dest) < 8.0){
            double destX = Utils.RAND.nextDouble(regionMngr.getWidth());
            double destY = Utils.RAND.nextDouble(regionMngr.getHeight());
            dest = new Vector2D(destX, destY);
            
        } 
        move(speed*dt*Math.exp((energy-100.0)*0.007));
        this.age += dt;
        this.energy -= 20.0*dt;
        this.desire += 40.0*dt;
    }

    private Animal findDangerSource(double dt){
        List<Animal> carnivoros = regionMngr.getAnimalsInRange(this, a->a.getDiet() == Diet.CARNIVORE);
        return dangerStrategy.select(this, carnivoros);
    }

    private Animal findMateTarget(double dt){
        List<Animal> sameSpecies = regionMngr.getAnimalsInRange(this, a->a.getGeneticCode().equals(this.getGeneticCode()));
        return mateStrategy.select(this, sameSpecies);
    }

    private void updateDanger(double dt){
        if(dangerSource != null && state == state.DEAD){
            dangerSource = null;
        }  
        
        if(dangerSource == null){
            advanceNormally(dt);
        } else {
            dest = pos.plus(pos.minus(dangerSource.getPosition()).direction());
            move(2.0*speed*dt*Math.exp((energy-100.0)*0.007));
            age += dt;
            energy = Utils.constrainValueInRange(energy - 20.0*1.2*dt, 0.0, 100.0);
            desire = Utils.constrainValueInRange(desire + 40.0*dt, 0.0, 100.0);
        }

        if(dangerSource == null && !isInSightRange(dangerSource)){
            findDangerSource(dt);
        } else if(dangerSource == null && desire < 65.0){
            setState(State.NORMAL);
        } else{
            setState(State.MATE);
        }

    }

    private boolean isInSightRange(Animal other){
        return pos.distanceTo(other.getPosition()) <= sightRange;
    }

    private void updateMate(double dt) {
        // 1. Si mateTarget ha muerto o salio del campo visual, ponerlo a null
        if (mateTarget != null && (mateTarget.getState() == State.DEAD || !isInSightRange(mateTarget))) {
            mateTarget = null;
        }
        // 2. Buscar pareja o avanzar
        if (mateTarget == null) {
            mateTarget = findMateTarget();
        if (mateTarget == null) {
            advanceNormally(dt);
        }
        }
        // 3. Perseguir a la pareja
        if (mateTarget != null) {
            dest = mateTarget.getPosition();
            move(2.0 * speed * dt * Math.exp((energy - 100.0) * 0.007));
            age += dt;
            energy = Utils.constrainValueInRange(energy - 20.0 * 1.2 * dt, 0.0, 100.0);
            desire = Utils.constrainValueInRange(desire + 40.0 * dt, 0.0, 100.0);
            // Si estan lo suficientemente cerca, emparejarse
        if (pos.distanceTo(mateTarget.getPosition()) < 8.0) {
        desire = 0.0;
        mateTarget.desire = 0.0;
        if (baby == null && Utils.RAND.nextDouble() < 0.9) {
        baby = new Sheep(this, mateTarget);
        }
        mateTarget = null;
        }
        }
        // 4. Buscar peligro
        if (dangerSource == null) {
        dangerSource = findDangerSource();
        }
        if (dangerSource != null) {
        setState(State.DANGER);
        } else if (desire < 65.0) {
        setState(State.NORMAL);
        }
        }
    // -------- METODOS HEREDADOS -----------
    @Override
    protected void setNormalStateAction() {
        mateTarget = null;
        dangerSource = null;
    }

    @Override
    protected void setMateStateAction() {
        dangerSource = null;
    }

    @Override
    protected void setHungerStateAction() {
        // sheep never enters hunger state
    }

    @Override
    protected void setDangerStateAction() {
        mateTarget = null;
    }

    @Override
    protected void setDeadStateAction() {
        mateTarget = null;
        dangerSource = null;
    }
    
}
