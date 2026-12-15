package src.project;

/**
 * A tab that can be refreshed when the user switches to it, so a change made in
 * one tab (a new order, a stock change) is visible in the others straight away.
 */
public interface Reloadable {

    void reload();
}
