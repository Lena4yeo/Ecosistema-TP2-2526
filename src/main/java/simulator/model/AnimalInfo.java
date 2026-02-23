package simulator.model;

import simulator.misc.Vector2D;
    
/*
Cuando queramos pasar una instancia de la clase Animal a una parte del programa que no puede alterar el estado, 
la vamos a pasar como AnimalInfo. 
Se pueden añadir más métodos si es necesario, siempre que no alteren el estado del animal.
*/

public interface AnimalInfo extends JSONable { // Note that it extends JSONable
	public State getState();
	public Vector2D getPosition();
	public String getGeneticCode();
	public Diet getDiet();
	public double getSpeed();
	public double getSightRange();
	public double getEnergy();
	public double getAge();
	public Vector2D getDestination();
	public boolean isPregnant();
}