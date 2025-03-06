import processing.core.PImage;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class SuperFairy extends Period implements Image_Animation, Behavior_Tasks, MoveTo {
    public static final String SUPER_FAIRY_KEY = "superfairy";
    public static final int SUPER_FAIRY_PARSE_PROPERTY_ANIMATION_PERIOD_INDEX = 4;
    public static final int SUPER_FAIRY_PARSE_PROPERTY_BEHAVIOR_PERIOD_INDEX = 8;
    public static final int SUPER_FAIRY_PARSE_PROPERTY_COUNT = 4;

    public SuperFairy(String id, Point position, List<PImage> images, double animationPeriod, double behaviorPeriod) {
        super(id, position, images, animationPeriod, behaviorPeriod);
    }

    // schedule tasks
    @Override
    public void scheduleTasks(EventScheduler scheduler, World world, ImageLibrary imageLibrary) {
        scheduleAnimation(scheduler, world, imageLibrary);
        scheduleBehavior(scheduler, world, imageLibrary);
    }

    // schedule behavior
    @Override
    public void scheduleBehavior(EventScheduler scheduler, World world, ImageLibrary imageLibrary) {
        scheduler.scheduleEvent(this, new Behavior(this, world, imageLibrary), getBehaviorPeriod()); //TODO: FIX ONCE DONE WITH OTHER PART
    }


    // execute behavior
    @Override
    public void executeBehavior(World world, ImageLibrary imageLibrary, EventScheduler scheduler) {
        Optional<Entity> superfairyTarget = world.findNearest(getPosition(), new ArrayList<>(List.of(Stump.class)));

        if (superfairyTarget.isPresent()) {
            Point tgtPos = superfairyTarget.get().getPosition();

            if (moveTo(world, superfairyTarget.get(), scheduler)) {
                SuperSapling superSapling = new SuperSapling(SuperSapling.SAPLING_KEY + "_" + superfairyTarget.get().getId(), tgtPos, imageLibrary.get(SuperSapling.SAPLING_KEY));

                world.addEntity(superSapling);
                superSapling.scheduleTasks(scheduler, world, imageLibrary);
            }
        }

        scheduleBehavior(scheduler, world, imageLibrary);
    } // TODO: FIX THE GET PART

    // update image
    @Override
    public void updateImage() {
        setImageIndex(getImageIndex() + 1);
    }

    // schedule animation
    @Override
    public void scheduleAnimation(EventScheduler scheduler, World world, ImageLibrary imageLibrary) {
        scheduler.scheduleEvent(this, new Animation(this, 0), getAnimationPeriod());
    }

    // Move to for fairy
    @Override
    public boolean moveTo(World world, Entity target, EventScheduler scheduler) {
        if (getPosition().adjacentTo(target.getPosition())) {
            world.removeEntity(scheduler, target);
            return true;
        } else {
            Point nextPos = nextPosition(world, target.getPosition());
            if (!getPosition().equals(nextPos)) {
                world.moveEntity(scheduler, this, nextPos);
            }
            return false;
        }
    }

    //next Position for fairy
    @Override
    public Point nextPosition(World world, Point destination) {
        PathingStrategy pathingStrategy = new AStarPathingStrategy();

        Predicate<Point> canPassThrough = p -> world.inBounds(p) && (!world.isOccupied(p));

        BiPredicate<Point, Point> withinReach = (p1, p2) ->
                (Math.abs(p1.x - p2.x) == 1 && p1.y == p2.y) ||
                        (Math.abs(p1.y - p2.y) == 1 && p1.x == p2.x);

        Function<Point, Stream<Point>> potentialNeighbors = PathingStrategy.CARDINAL_NEIGHBORS;

        List<Point> searchedPath = pathingStrategy.computePath(getPosition(), destination, canPassThrough, withinReach, potentialNeighbors);

        return searchedPath.isEmpty() ? getPosition() : searchedPath.get(0);
    }
}
