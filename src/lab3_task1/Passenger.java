package lab3_task1;

/**
 * An objects of class Passenger represents an elevator passenger.
 * @author Maria Khismatullova
 */
public class Passenger {
    /** Floor, where the passenger is currently waiting at, in [1..n]. */
    private int currentFloor;
    /** Floor, where the passenger is going to, if up - in [currentFloor+1..n], if down - in [1..currentFloor-1]. */
    private int destinationFloor;
    
    /** 
     * Constructor: an instance with current floor and destination.
     * Precondition: currentFloor != destinationFloor
     */
    public Passenger(int currentFloor, int destinationFloor) {
	this.currentFloor = currentFloor;
	this.destinationFloor = destinationFloor;
    }
    
    /** Return current floor. */
    public int getCurrentFloor() {
	return currentFloor;
    }
    
    /** Return destination floor. */
    public int getDestinationFloor() {
	return destinationFloor;
    }
    
    /** Return direction of the passenger, true for up, false for down. */
    public boolean isUp() {
	return destinationFloor > currentFloor;
    }
}
