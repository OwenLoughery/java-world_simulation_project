import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class AStarPathingStrategy implements PathingStrategy {

    /**
     * Return a list containing a single point representing the next step toward a goal
     * If the start is within reach of the goal, the returned list is empty.
     *
     * @param start the point to begin the search from
     * @param end the point to search for a point within reach of
     * @param canPassThrough a function that returns true if the given point is traversable
     * @param withinReach a function that returns true if both points are within reach of each other
     * @param potentialNeighbors a function that returns the neighbors of a given point, as a stream
     */
    public List<Point> computePath(
            Point start,
            Point end,
            Predicate<Point> canPassThrough,
            BiPredicate<Point, Point> withinReach,
            Function<Point, Stream<Point>> potentialNeighbors
    ) {
        List<Point> openSet = new ArrayList<>();
        List<Point> closedSet = new ArrayList<>();
        Map<Point, Integer> G = new HashMap<>();
        Map<Point, Point> Prev = new HashMap<>();

        openSet.add(start);
        G.put(start, 0);

        while (!openSet.isEmpty()) {
            openSet.sort(Comparator.comparingInt(p ->
                    G.getOrDefault(p, Integer.MAX_VALUE) + Hscore(p, end)));
            Point current = openSet.removeFirst();

            if (withinReach.test(current, end)) {
                List<Point> path = new ArrayList<>();
                Point p = current;

                while (Prev.containsKey(p)){
                    if(!p.equals(start)){
                        path.addFirst(p);
                    }
                    p = Prev.get(p);
                }
                return path;
            }

            openSet.remove(current);
            closedSet.add(current);

            potentialNeighbors.apply(current)
                    .filter(canPassThrough)
                    .forEach(neighbor -> {
                        int tempG = G.get(current) + 1;

                        if (tempG < G.getOrDefault(neighbor, Integer.MAX_VALUE)) {

                            G.put(neighbor, tempG);
                            Prev.put(neighbor, current);
                            openSet.add(neighbor);
                        }
                    });

        }
        return List.of();
    }

    private int Hscore(Point p1, Point p2) {
        return Math.abs(p1.x - p2.x) + Math.abs(p1.y - p2.y);
    }

}
