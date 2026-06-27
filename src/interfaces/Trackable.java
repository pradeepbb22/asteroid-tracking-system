package interfaces;

/**
 * Trackable interface - defines contract for all trackable space objects.
 * Implements abstraction via interface.
 */
public interface Trackable {

    /**
     * Begin tracking this object.
     */
    void track();

    /**
     * Update the position of this object.
     * @param newDistance Updated distance from Earth in km.
     */
    void updatePosition(double newDistance);
}
