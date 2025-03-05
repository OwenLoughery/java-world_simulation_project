import processing.core.PImage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class ForestSpirit extends Period implements Image_Animation, Behavior_Tasks, MoveTo {



    public ForestSpirit(String id, Point position, List<PImage> images, double animationPeriod, double behaviorPeriod) {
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
        scheduler.scheduleEvent(this, new Behavior(this, world, imageLibrary), getBehaviorPeriod());
    }


    // execute behavior
    @Override
    public void executeBehavior(World world, ImageLibrary imageLibrary, EventScheduler scheduler) {
        Optional<Entity> spiritTarget = world.findNearest(getPosition(), new ArrayList<>(List.of(Dude.class)));

        if (spiritTarget.isPresent()) {
            Point tgtPos = spiritTarget.get().getPosition();

            if (moveTo(world, spiritTarget.get(), scheduler)) {
                Function<Point, Stream<Point>> potentialNeighbors = PathingStrategy.CARDINAL_NEIGHBORS;
                Predicate<Point> canPassThrough = p -> world.inBounds(p) && (!world.isOccupied(p));
                List<Point> ls = potentialNeighbors
                        .filter(canPassThrough)
                        .toList();


                Trap trap = new Trap(Sapling.SAPLING_KEY + "_" + spiritTarget.get().getId(), tgtPos, imageLibrary.get(Sapling.SAPLING_KEY)); //TODO: FIX THIS PART
                Trap trap2 = new Trap(Sapling.SAPLING_KEY + "_" + spiritTarget.get().getId(), tgtPos, imageLibrary.get(Sapling.SAPLING_KEY)); //TODO: FIX THIS PART
                Trap trap3 = new Trap(Sapling.SAPLING_KEY + "_" + spiritTarget.get().getId(), tgtPos, imageLibrary.get(Sapling.SAPLING_KEY)); //TODO: FIX THIS PART
                Trap trap4 = new Trap(Sapling.SAPLING_KEY + "_" + spiritTarget.get().getId(), tgtPos, imageLibrary.get(Sapling.SAPLING_KEY)); //TODO: FIX THIS PART

                world.addEntity(trap);
                world.addEntity(trap2);
                world.addEntity(trap3);
                world.addEntity(trap4);
            }
        }

        scheduleBehavior(scheduler, world, imageLibrary);
    }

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

}
