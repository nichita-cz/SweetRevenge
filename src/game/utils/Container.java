package game.utils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * A generic container class that can store items of any type.
 * @param <T> The type of items this container will hold
 */
public class Container<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private List<T> items;
    private int maxCapacity;
    
    /**
     * Creates a container with a specific maximum capacity
     * @param maxCapacity Maximum number of items this container can hold
     */
    public Container(int maxCapacity) {
        this.maxCapacity = maxCapacity;
        this.items = new ArrayList<>();
    }
    
    /**
     * Adds an item to the container
     * @param item The item to add
     * @return true if item was added, false if container is full
     */
    public boolean add(T item) {
        if (items.size() >= maxCapacity) {
            return false;
        }
        return items.add(item);
    }
    
    /**
     * Removes an item from the container
     * @param item The item to remove
     * @return true if item was removed
     */
    public boolean remove(T item) {
        return items.remove(item);
    }
    
    /**
     * Gets all items in the container
     * @return A copy of the items list
     */
    public List<T> getItems() {
        return new ArrayList<>(items);
    }
    
    /**
     * Gets the current number of items
     * @return The number of items in the container
     */
    public int size() {
        return items.size();
    }
    
    /**
     * Checks if the container is full
     * @return true if container has reached max capacity
     */
    public boolean isFull() {
        return items.size() >= maxCapacity;
    }
    
    /**
     * Gets the maximum capacity
     * @return The maximum number of items this container can hold
     */
    public int getMaxCapacity() {
        return maxCapacity;
    }
}
