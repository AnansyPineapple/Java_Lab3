package lab3_task1;

import java.util.*;

/**
 * An objects of class Dispatcher represents a system, managing the work of elevators inside one house.
 * @author Maria Khismatullova
 */
public class Dispatcher {
    /** Constant number representing a time delay between creation of passengers. */
    private static final int PASSENGER_CREATION = 700;

    /** Number of floors, in [1..n]. */
    private int floors;
    /** List of all elevators in the system. */
    private List<Elevator> elevators = new ArrayList<>();
    
    /** Random generator for passenger creation. */
    private Random random = new Random();

    /**
     * Constructor: an instance with number of elevators, floors and capacity of elevators.
     * Precondition: elevators > 0 and in [1..m], floors > 0, capacity > 0.
     */
    public Dispatcher(int elevator, int floors, int capacity) {
	this.floors = floors;
	
	// Start elevators' threads
	for (int i = 1; i <= elevator; i++) {
	    Elevator e = new Elevator(i, capacity);
	    elevators.add(e);	   
	    Thread t = new Thread(e, "Elevator-" + i);
	    t.start();
	}
    }

    /** Generate passengers and assign elevators continuosly. */
    public void start() throws InterruptedException {
	while (true) {
	    Passenger p = createPassenger();
	    Elevator e = chooseElevator(p);
	    
	    System.out.println("Passenger from " + p.getCurrentFloor() + " to " + p.getDestinationFloor() + " assigned to elevator " + e.getId());
	    
	    e.assignPickup(p);
	    Thread.sleep(PASSENGER_CREATION);
	}
    }

    /** 
     * Choose the most suitable elevator for passenger.
     * Precondition: p is not null.
     */
    private Elevator chooseElevator(Passenger p) {
	Elevator best = null;
	int bestDistance = Integer.MAX_VALUE;

	// 1. Prefer idle + closest elevators
	for (Elevator e : elevators) {
	    synchronized (e) {
            	    if (!e.canTakePassenger())
            		continue;
            	    if (e.isIdle()) {
            		int d = e.distanceTo(p.getCurrentFloor());
            		if (d < bestDistance) {
            		    bestDistance = d;
            		    best = e;
            		}
            	    }
	    }
	}

	if (best != null)
	    return best;

	// 2. Prefer elevators moving in the same direction as the passenger
	for (Elevator e : elevators) {
	    if (!e.canTakePassenger())
		continue;
	    if ((p.isUp() && e.getDirection() == Elevator.Direction.UP) || (!p.isUp() && e.getDirection() == Elevator.Direction.DOWN)) {
		int d = e.distanceTo(p.getCurrentFloor());
		if (d < bestDistance) {
		    bestDistance = d;
		    best = e;
		}
	    }
	}

	if (best != null)
	    return best;

	// 3. Choose the elevator with the least load
	Elevator leastLoaded = elevators.get(0);
	for (Elevator e : elevators) {
	    if (e.taskCount() < leastLoaded.taskCount()) {
		leastLoaded = e;
	    }
	}
	return leastLoaded;
    }

    /** 
     * Generate random passenger.
     * Postcondition: currentFloor != destinationFloor.
     */
    private Passenger createPassenger() {
	int from = random.nextInt(floors) + 1;
	int to;
	
	// Truthify the destination floor differs from the start floor
	do {
	    to = random.nextInt(floors) + 1;
	} while (to == from);
	return new Passenger(from, to);
    }

    /** Entry point. */
    public static void main(String[] args) throws Exception {
	Scanner sc = new Scanner(System.in);
	int m = sc.nextInt();
	int n = sc.nextInt();
	int k = sc.nextInt();
	new Dispatcher(m, n, k).start();
	sc.close();
    }

}
