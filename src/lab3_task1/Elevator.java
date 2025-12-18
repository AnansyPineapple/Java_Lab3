package lab3_task1;

import java.util.*;

/**
 * An objects of class Elevator represents a single elevator operating as an independent thread.
 * @author Maria Khismatullova
 */
public class Elevator implements Runnable {   
    /** Delay to move between the floors. */
    private static final int MOVE_DELAY = 1000;
    /** Delay to open or close the doors. */
    private static final int DOOR_DELAY = 500;
  
    /** Unique identifier of the elevator, in [1..m] */
    private int id;
    /** Maximum number of passengers the elevator can fit in. */
    private int capacity;
    
    /** Enumeration of evelator movement directions. */
    public enum Direction {
	IDLE,
	UP, 
	DOWN
    }
    
    /** Number of the floor, where the elevator is currently at, in [1..n] */
    private int currentFloor = 1;
    /** Current number of passengers inside the cabin, in [0..capacity] */
    private int load = 0;

    /** Current direction, start from idle condition. */
    private Direction direction = Direction.IDLE;

    /** Queue of passengers to pickup. */
    private List<Passenger> pickupQueue = new ArrayList<>();
    /** Movement queue. */
    private List<Integer> jobQueue = new ArrayList<>();

    /**
     * Constructor: an instance with id and capacity.
     * Precondition: id > 0, capacity > 0.
     */
    public Elevator(int id, int capacity) {
	this.id = id;
	this.capacity = capacity;
    }
    
    /** Return elevator identifier. */
    public int getId() {
	return id;
    }
    
    /** Return current direction. */
    public synchronized Direction getDirection() {
	return direction;
    }

    /** Return true if elevator is idle, false otherwise. */
    public synchronized boolean isIdle() {
	return direction == Direction.IDLE;
    }

    /** Return true if elevator has not reached its capacity limit, false otherwise. */
    public synchronized boolean canTakePassenger() {
	return load < capacity;
    }

    /**
     * Return distance between current and given floor.
     * Precondition: floor in [1..n].
     */
    public synchronized int distanceTo(int floor) {
	return Math.abs(currentFloor - floor);
    }

    /** Return the number of tasks, both for pickup and current ones. */
    public synchronized int taskCount() {
	return pickupQueue.size() + jobQueue.size();
    }

    /** Assign pickup to the elevator.
     * Precondition: p is not null.    
     */
    public synchronized void assignPickup(Passenger p) {
	pickupQueue.add(p);
	notifyAll();
    }

    /** Return next target floor or null if none exist. */
    private synchronized Integer nextTarget() {
	if (!pickupQueue.isEmpty()) {
	    return pickupQueue.get(0).getCurrentFloor();
	}
	if (!jobQueue.isEmpty()) {
	    return jobQueue.get(0);
	}
	return null;
    }

    
    /** Handle arrival to the floor. */
    private synchronized void handleArrival() {
	
	// Pick up all possible passengers at this floor
        for (int i = 0; i < pickupQueue.size(); ) {
            Passenger p = pickupQueue.get(i);

            if (p.getCurrentFloor() == currentFloor && load < capacity) {
        		pickupQueue.remove(i);
                addInternalTarget(p);
                load++;

                System.out.println("Elevator " + id + " picked passenger at floor " + currentFloor);
            }
            else {
                i++;
            }
        }

        // Drop off passengers whose destination is this floor
        if (!jobQueue.isEmpty() && jobQueue.get(0) == currentFloor) {
            jobQueue.remove(0);
            load--;

            System.out.println("Elevator " + id + " dropped passenger at floor " + currentFloor);
        }

        // Set idle direction if there are no tasks left
        if (pickupQueue.isEmpty() && jobQueue.isEmpty()) {
            direction = Direction.IDLE;
        }

        System.out.println("Elevator " + id + " doors closed");
    }

    /** Add passenger to the internal tasks queue. */
    private synchronized void addInternalTarget(Passenger p) {
	int dest = p.getDestinationFloor();

	if (direction == Direction.IDLE) {
	    direction = p.isUp() ? Direction.UP : Direction.DOWN;
	}

	jobQueue.add(dest);
	sortInternalTargets();
    }

    /** Sort internal tasks. */
    private void sortInternalTargets() {
	for (int i = 0; i < jobQueue.size(); i++) {
	    for (int j = i + 1; j < jobQueue.size(); j++) {
		int a = jobQueue.get(i);
		int b = jobQueue.get(j);
		
		if (direction == Direction.UP && a > b || direction == Direction.DOWN && a < b) {
		    jobQueue.set(i, b);
		    jobQueue.set(j, a);
		}
	    }
	}
    }

    /** Start work cycle. */
    @Override
    public void run() {
	try {
	    while (true) {
		Integer target;
		
		// Wait until the target is available
		synchronized (this) {
		    target = nextTarget();
		    while (target == null) {
			wait();
			target = nextTarget();
		    }
		}

		// Move elevator towards target floor
		synchronized (this) { 
		    while (currentFloor != target) {
			currentFloor += currentFloor < target ? 1 : -1;
            		System.out.println("Elevator " + id + " at floor " + currentFloor);
            		Thread.sleep(MOVE_DELAY);
		    }
		}

		System.out.println("Elevator " + id + " doors open at floor " + currentFloor);
		handleArrival();

		Thread.sleep(DOOR_DELAY);
	    }
	} catch (InterruptedException e) {
	    return;
	}
    }

}
