import processing.core.PImage;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class Dude extends Period implements MoveTo, Transform, Behavior_Tasks, Image_Animation{
    // Constant string identifiers for the corresponding type of entity.
    // Used to identify entities in the save file and retrieve image information.
    public static final String DUDE_KEY = "dude";
    // Constant save file column positions for properties corresponding to speicific entity types.
    // Do not use these values directly in any constructors or 'create' methods.
    public static final int DUDE_PARSE_PROPERTY_ANIMATION_PERIOD_INDEX = 0;
    public static final int DUDE_PARSE_PROPERTY_BEHAVIOR_PERIOD_INDEX = 1;
    public static final int DUDE_PARSE_PROPERTY_RESOURCE_LIMIT_INDEX = 2;
    public static final int DUDE_PARSE_PROPERTY_COUNT = 3;
    /** Number of resources collected by the entity. */
    private int resourceCount;

    /** Total number of resources the entity may hold. */
    private int resourceLimit;


    public Dude(String id, Point position, List<PImage> images, double animationPeriod, double behaviorPeriod, int resourceCount, int resourceLimit) {
        super(id, position, images, animationPeriod, behaviorPeriod);
        this.resourceCount = resourceCount;
        this.resourceLimit = resourceLimit;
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
        Optional<Entity> dudeTarget = findDudeTarget(world);
        if (dudeTarget.isEmpty() || !moveTo(world, dudeTarget.get(), scheduler) || !transform(world, scheduler, imageLibrary)) {
            scheduleBehavior(scheduler, world, imageLibrary);
        }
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

    // transform
    @Override
    public boolean transform(World world, EventScheduler scheduler, ImageLibrary imageLibrary) {
        if (getResourceCount() < getResourceLimit()) {
            setResourceCount(getResourceCount() + 1);
            if (getResourceCount() == getResourceLimit()) {
                Dude dude = new Dude(getId(), getPosition(), imageLibrary.get(Dude.DUDE_KEY + "_carry"), getAnimationPeriod(), getBehaviorPeriod(), resourceCount, resourceLimit);

                world.removeEntity(scheduler, this);

                world.addEntity(dude);
                dude.scheduleTasks(scheduler, world, imageLibrary);

                return true;
            }
        } else {
            Dude dude = new Dude(getId(), getPosition(), imageLibrary.get(Dude.DUDE_KEY), getAnimationPeriod(), getBehaviorPeriod(), 0, resourceLimit);

            world.removeEntity(scheduler, this);

            world.addEntity(dude);
            dude.scheduleTasks(scheduler, world, imageLibrary);

            return true;
        }

        return false;
    }

    // MoveTo
    @Override
    public boolean moveTo(World world, Entity target, EventScheduler scheduler) {
        if (getPosition().adjacentTo(target.getPosition())) {
            if (target instanceof Tree) {
                Tree tree = (Tree) target; //TODO: CORRECT DOWN CASTING?
                tree.setHealth(tree.getHealth() - 1);
            }
            if (target instanceof Sapling) {
                Sapling sapling = (Sapling) target; //TODO: CORRECT DOWN CASTING?
                sapling.setHealth(sapling.getHealth() - 1);
            }
            return true;
        } else {
            Point nextPos = nextPosition(world, target.getPosition());

            if (!getPosition().equals(nextPos)) {
                world.moveEntity(scheduler, this, nextPos);
            }

            return false;
        }
    }

    // Next Position
    @Override
    public Point nextPosition(World world, Point destination) {
        PathingStrategy pathingStrategy = new AStarPathingStrategy();

        Predicate<Point> canPassThrough = p -> world.inBounds(p) && (!world.isOccupied(p) || (world.getOccupant(p).get() instanceof Stump));

        BiPredicate<Point, Point> withinReach = (p1, p2) ->
                (Math.abs(p1.x - p2.x) == 1 && p1.y == p2.y) ||
                        (Math.abs(p1.y - p2.y) == 1 && p1.x == p2.x);

        Function<Point, Stream<Point>> potentialNeighbors = p -> PathingStrategy.CARDINAL_NEIGHBORS.apply(p);

        List<Point> searchedPath = pathingStrategy.computePath(getPosition(), destination, canPassThrough, withinReach, potentialNeighbors);

        return searchedPath.isEmpty() ? getPosition() : searchedPath.get(0);
    }


    public Optional<Entity> findDudeTarget(World world) {
        List<Class<?>> potentialTargets;

        if (resourceCount == resourceLimit) {
            potentialTargets = List.of(House.class);
        } else {
            potentialTargets = List.of(Tree.class, Sapling.class); //TODO: correct?
        }

        return world.findNearest(getPosition(), potentialTargets);
    }



    public int getResourceCount() {
        return resourceCount;
    } //TODO: ADD TO UML

    public int getResourceLimit() {
        return resourceLimit;
    } //TODO: ADD TO UML

    public void setResourceCount(int resourceCount) {
        this.resourceCount = resourceCount;
    } //TODO: ADD TO UML

    public void setResourceLimit(int resourceLimit) {
        this.resourceLimit = resourceLimit;
    } //TODO: ADD TO UML
}
