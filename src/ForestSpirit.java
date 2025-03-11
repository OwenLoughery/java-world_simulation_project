import processing.core.PImage;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class ForestSpirit extends Period implements Image_Animation, Behavior_Tasks, MoveTo {
    public static final String SPIRIT_KEY = "forestspirit";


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
                 // making spirit dude and removing dude entity
                //TODO: FIGURE OUT HOW TO STOP MOVING DUDES WHEN THEY CHANGE TO USE LOG
                SpiritDude spiritdude = new SpiritDude(SpiritDude.SPIRITDUDE_KEY, tgtPos, imageLibrary.get(SpiritDude.SPIRITDUDE_KEY)); //TODO: ADD SPIRIT DUDE ANIMATION
                world.removeEntity(scheduler, spiritTarget.get());
                world.addEntity(spiritdude);
//                Function<Point, Stream<Point>> potentialNeighbors = PathingStrategy.CARDINAL_NEIGHBORS;
//                Predicate<Point> canPassThrough = p -> world.inBounds(p) && (!world.isOccupied(p));
//                List<Point> trapPositions = potentialNeighbors.apply(tgtPos)
//                        .filter(canPassThrough)
//                        .toList();
//                for (Point trapPos : trapPositions) { // creating traps at available neighbors of dude
//                    Trap trap = new Trap(Trap.TRAP_KEY + "_" + spiritTarget.get().getId(), trapPos, imageLibrary.get(Trap.TRAP_KEY));
//                    world.addEntity(trap);
//                }
            }
        }
        scheduleBehavior(scheduler, world, imageLibrary);
        //TODO: SCHEDULE FOREST SPIRIT TRAPPING ANIMATION
//        ForestSpirit spirit = new ForestSpirit(getId(), getPosition(), imageLibrary.get(ForestSpirit.SPIRIT_KEY + "_trap"), getAnimationPeriod(), getBehaviorPeriod());
//        world.removeEntity(scheduler, this);
//        world.addEntity(spirit);
//        scheduleTasks(scheduler, world, imageLibrary);
    }

    // update image
    @Override
    public void updateImage() {
        setImageIndex(getImageIndex() + 1);
    }
//push
    // schedule animation
    @Override
    public void scheduleAnimation(EventScheduler scheduler, World world, ImageLibrary imageLibrary) {
        scheduler.scheduleEvent(this, new Animation(this, 0), getAnimationPeriod());
    }

    // Move to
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

    //next Position
    @Override
    public Point nextPosition(World world, Point destination) {

        PathingStrategy pathingStrategy = new AStarPathingStrategy();

        Predicate<Point> canPassThrough = p -> world.inBounds(p) &&
                (!world.isOccupied(p) || world.getOccupant(p).filter(e -> e instanceof Water).isPresent());

        BiPredicate<Point, Point> withinReach = (p1, p2) ->
                (Math.abs(p1.x - p2.x) == 1 && p1.y == p2.y) ||
                        (Math.abs(p1.y - p2.y) == 1 && p1.x == p2.x);

        Function<Point, Stream<Point>> potentialNeighbors = PathingStrategy.CARDINAL_NEIGHBORS;

        List<Point> searchedPath = pathingStrategy.computePath(getPosition(), destination, canPassThrough, withinReach, potentialNeighbors);

        return searchedPath.isEmpty() ? getPosition() : searchedPath.get(0);
    }
}
