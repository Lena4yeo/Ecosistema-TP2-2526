package simulator.model;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class Wolf extends Animal{
    private Animal huntTarget;
    private SelectionStrategy huntingStrategy;


/*
    recibe las estrategias y la posición y simplemente 
    le almacena en los atributos correspondientes (llamando a la constructora de la superclase). 
    El campo de vista inicial es 50.0 y la velocidad inicial es 60.0.
*/
    public Wolf(SelectionStrategy mateStrategy, SelectionStrategy huntingStrategy,  Vector2D pos){
        super("Wolf", Diet.CARNIVORE, 50.0, 60.0, mateStrategy, pos);
        this.huntingStrategy = huntingStrategy;
        this.mateStrategy = mateStrategy;

    }

    /*
    Aparte de llamar a la constructora correspondiente de la superclase, 
    tiene que heredar huntingStrategy de p1 y poner su huntTarget a null.
    */

    protected Wolf(Wolf p1, Animal p2){
        super(p1,p2);
        this.huntingStrategy = p1.huntingStrategy;
        this.huntTarget = null;
    }


    // --------- METODOS NECESARIOS: ---------------

    public void update(double dt){
        if(this.state == State.DEAD){
            return;
        }
    

        switch(this.state){
            case NORMAL:
                advanceNormally(dt);
                break;
            case HUNGER:
                updateHunger(dt);
                break;
            case MATE:
                updateMate(dt);
                break;
            case DANGER:

                break;
        }

        if(isOutOfMap()){
            adjustPosition();
            setState(State.NORMAL);
        }

        if(energy == 0.0 || age > 14.0){
            setState(State.DEAD);
        }
                if(state != State.DEAD){
            double food = regionMngr.getFood(this,dt);
            energy = Utils.constrainValueInRange(energy+food, 0.0, 100.0);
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
        this.energy =  Utils.constrainValueInRange(energy-18.0*dt, 0.0, 100.0);
        this.desire =  Utils.constrainValueInRange(desire+30.0*dt, 0.0, 100.0);

        if(this.energy < 50.0){
            setState(State.HUNGER);
        } else if(this.desire > 65.0){
            setState(State.MATE);
        }
    }

    private void updateHunger(double dt){
        if(huntTarget == null ||  huntTarget != null && this.state == State.DEAD || isOutOfMap()){
            findHuntTarget();
        }

        if(huntTarget == null){
            advanceNormally(dt);
        }else {
            dest = huntTarget.getPosition();
            move(speed*dt*Math.exp((energy-100.0)*0.007));
            this.age += dt;
            this.energy =  Utils.constrainValueInRange(energy-18.0*dt, 0.0, 100.0);
            this.desire =  Utils.constrainValueInRange(desire+30.0*dt, 0.0, 100.0);
            // a.distanceTo(b)
            if(this.distanceTo(this.huntTarget) < 8.0){
                this.huntTarget.state = State.DEAD;
                this.huntTarget = null;
                this.energy =  Utils.constrainValueInRange(energy+50.0*dt, 0.0, 100.0);
            }
        }

        if( this.energy > 50.0 || this.desire < 65.0){
            setState(State.NORMAL);
        } else {
            setState(State.MATE);
        }
    }

    private void updateMate(double dt){
        if(mateTarget == null ||  mateTarget != null && this.state == State.DEAD || isOutOfMap()){
            findHuntTarget();
        }

        if(huntTarget == null){
            advanceNormally(dt);
        }else {
            dest = huntTarget.getPosition();
            move(speed*dt*Math.exp((energy-100.0)*0.007));
            this.age += dt;
            this.energy =  Utils.constrainValueInRange(energy-18.0*dt, 0.0, 100.0);
            this.desire =  Utils.constrainValueInRange(desire+30.0*dt, 0.0, 100.0);
            // a.distanceTo(b)
            if(this.distanceTo(this.mateTarget) < 8.0){
                this.desire = 0.0;
                mateTarget.desire = 0.0;
                if(this.baby < 0.9){
                    this.baby = new Wolf(this, mateTarget);
                    this.energy =  Utils.constrainValueInRange(energy-10.0, 0.0, 100.0);
                }
            }
        }

        if(this.energy < 50.0){
            setState(State.HUNGER);
        } else if( this.desire < 65.0){
            setState(State.NORMAL);
        }

    }


    // COSAS POR IMPLEMENTAR: 

    @Override
    protected void setNormalStateAction() {
        huntTarget = null;
        mateTarget = null;

    }

    @Override
    protected void setMateStateAction() {
        huntTarget = null;
    }

    @Override
    protected void setHungerStateAction() {
        mateTarget = null;
    }

    @Override
    protected void setDangerStateAction() {
        // nunca puede estar en danger
    }

    @Override
    protected void setDeadStateAction() {
        huntTarget = null;
        mateTarget = null;
    }
    
}
