import processing.core.PImage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class Lorax extends Period implements Image_Animation, Behavior_Tasks, MoveTo {
    public static final String LORAX_KEY = "lorax";
    public static final int LORAX_PARSE_PROPERTY_ANIMATION_PERIOD_INDEX = 0;
    public static final int LORAX_PARSE_PROPERTY_BEHAVIOR_PERIOD_INDEX = 1;
    public static final int LORAX_PARSE_PROPERTY_COUNT = 3;
    private int fairydust;

    public Lorax(String id, Point position, List<PImage> images, double animationPeriod, double behaviorPeriod, int fairydust) {
        super(id, position, images, animationPeriod, behaviorPeriod);
        this.fairydust = fairydust;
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
        if(fairydust<2) {
            Optional<Entity> loraxTarget1 = world.findNearest(getPosition(), new ArrayList<>(List.of(LoraxHouse.class)));
            if (loraxTarget1.isPresent()) {
                if (moveTo(world, loraxTarget1.get(), scheduler)) {
                    fairydust+=2;
                    scheduleBehavior(scheduler, world, imageLibrary);
                }

            }
        }
        else {
            Optional<Entity> loraxTarget = world.findNearest(getPosition(), new ArrayList<>(List.of(Egg.class)));
            if (loraxTarget.isPresent()) {
                Point tgtPos = loraxTarget.get().getPosition();
                Point tgtPosxm = new Point(tgtPos.x + 1, tgtPos.y);
                Point tgtPosxp = new Point(tgtPos.x - 1, tgtPos.y);
                Point tgtPosyp = new Point(tgtPos.x, tgtPos.y + 1);
                Point tgtPosym = new Point(tgtPos.x, tgtPos.y - 1);

                if (moveTo(world, loraxTarget.get(), scheduler)) {
                    SuperFairy superFairy = new SuperFairy(SuperFairy.SUPER_FAIRY_KEY + "_" + loraxTarget.get().getId(), tgtPos,
                            imageLibrary.get(SuperFairy.SUPER_FAIRY_KEY), SuperFairy.SUPER_FAIRY_PARSE_PROPERTY_ANIMATION_PERIOD_INDEX, SuperFairy.SUPER_FAIRY_PARSE_PROPERTY_BEHAVIOR_PERIOD_INDEX);
                    //All "hatching" egg logic. Swaps egg for super fairy then adds forest spirit at position that is in bounds and not occupied
                    world.removeEntity(scheduler, loraxTarget.get());
                    world.addEntity(superFairy);
                    superFairy.scheduleTasks(scheduler, world, imageLibrary);
                    if ((world.inBounds(tgtPosxp) && (!world.isOccupied(tgtPosxp)))) {
                        ForestSpirit forestSpirit1 = new ForestSpirit(ForestSpirit.SPIRIT_KEY, tgtPosxp, imageLibrary.get(ForestSpirit.SPIRIT_KEY), ForestSpirit.SPIRIT_PARSE_PROPERTY_ANIMATION_PERIOD_INDEX, ForestSpirit.SPIRIT_PARSE_PROPERTY_BEHAVIOR_PERIOD_INDEX);
                        world.addEntity(forestSpirit1);
                        forestSpirit1.scheduleTasks(scheduler, world, imageLibrary);
                    } else if ((world.inBounds(tgtPosxm) && (!world.isOccupied(tgtPosxm)))) {
                        ForestSpirit forestSpirit2 = new ForestSpirit(ForestSpirit.SPIRIT_KEY, tgtPosxp, imageLibrary.get(ForestSpirit.SPIRIT_KEY), ForestSpirit.SPIRIT_PARSE_PROPERTY_ANIMATION_PERIOD_INDEX, ForestSpirit.SPIRIT_PARSE_PROPERTY_BEHAVIOR_PERIOD_INDEX);
                        world.addEntity(forestSpirit2);
                        forestSpirit2.scheduleTasks(scheduler, world, imageLibrary);
                    } else if ((world.inBounds(tgtPosyp) && (!world.isOccupied(tgtPosyp)))) {
                        ForestSpirit forestSpirit3 = new ForestSpirit(ForestSpirit.SPIRIT_KEY, tgtPosxp, imageLibrary.get(ForestSpirit.SPIRIT_KEY), ForestSpirit.SPIRIT_PARSE_PROPERTY_ANIMATION_PERIOD_INDEX, ForestSpirit.SPIRIT_PARSE_PROPERTY_BEHAVIOR_PERIOD_INDEX);
                        world.addEntity(forestSpirit3);
                        forestSpirit3.scheduleTasks(scheduler, world, imageLibrary);
                    } else if ((world.inBounds(tgtPosym) && (!world.isOccupied(tgtPosym)))) {
                        ForestSpirit forestSpirit4 = new ForestSpirit(ForestSpirit.SPIRIT_KEY, tgtPosxp, imageLibrary.get(ForestSpirit.SPIRIT_KEY), ForestSpirit.SPIRIT_PARSE_PROPERTY_ANIMATION_PERIOD_INDEX, ForestSpirit.SPIRIT_PARSE_PROPERTY_BEHAVIOR_PERIOD_INDEX);
                        world.addEntity(forestSpirit4);
                        forestSpirit4.scheduleTasks(scheduler, world, imageLibrary);
                    }
                }
            }
            fairydust-=2;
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

    // Move to for lorax
    @Override
    public boolean moveTo(World world, Entity target, EventScheduler scheduler) {
        if (getPosition().adjacentTo(target.getPosition())) {
            //world.removeEntity(scheduler, target);
            return true;
        } else {
            Point nextPos = nextPosition(world, target.getPosition());
            if (!getPosition().equals(nextPos)) {
                world.moveEntity(scheduler, this, nextPos);
            }
            return false;
        }
    }

    //next Position for lorax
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

