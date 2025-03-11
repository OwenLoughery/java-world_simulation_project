import processing.core.PImage;

import java.util.List;

public class SuperSapling extends Period implements Transform, Behavior_Tasks, Image_Animation{
    public static final String SAPLING_KEY = "supersapling";
    public static final int SAPLING_PARSE_PROPERTY_COUNT = 0;
    // Constant limits and default values for specific entity types.
    public static final int SAPLING_HEALTH_LIMIT = 5;
    public static final double SAPLING_ANIMATION_PERIOD = 0.0125; // Very small to react to health changes
    public static final double SAPLING_BEHAVIOR_PERIOD = 2.0;

    private int health;

    public SuperSapling(String id, Point position, List<PImage> images) {
        super(id, position, images, SuperSapling.SAPLING_ANIMATION_PERIOD, SuperSapling.SAPLING_BEHAVIOR_PERIOD);
        this.health = 0;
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
        health = health + 1;
        if (!transform(world, scheduler, imageLibrary)) {
            scheduleBehavior(scheduler, world, imageLibrary);
        }
    }


    // update image
    @Override
    public void updateImage() {
        if (health <= 0) {
            setImageIndex(0);
        } else if (health < SAPLING_HEALTH_LIMIT) {
            setImageIndex(getImages().size() * health / SAPLING_HEALTH_LIMIT);
        } else {
            setImageIndex(getImages().size() - 1);
        }
    }


    // schedule animation
    @Override
    public void scheduleAnimation(EventScheduler scheduler, World world, ImageLibrary imageLibrary) {
        scheduler.scheduleEvent(this, new Animation(this, 0), getAnimationPeriod());
    }
    //push
    @Override
    public boolean transform(World world, EventScheduler scheduler, ImageLibrary imageLibrary) {
        if (health <= 0) {
            Stump stump = new Stump(Stump.STUMP_KEY + "_" + getId(), getPosition(), imageLibrary.get(Stump.STUMP_KEY));

            world.removeEntity(scheduler, this);

            world.addEntity(stump);

            return true;
        } else if (health >= SuperSapling.SAPLING_HEALTH_LIMIT) {
            SuperTree supertree = new SuperTree(
                    SuperTree.SUPER_TREE_KEY + "_" + getId(),
                    getPosition(),
                    imageLibrary.get(SuperTree.SUPER_TREE_KEY),
                    NumberUtil.getRandomDouble(SuperTree.TREE_RANDOM_ANIMATION_PERIOD_MIN, SuperTree.TREE_RANDOM_ANIMATION_PERIOD_MAX), NumberUtil.getRandomDouble(SuperTree.TREE_RANDOM_BEHAVIOR_PERIOD_MIN, SuperTree.TREE_RANDOM_BEHAVIOR_PERIOD_MAX),
                    1000);


            world.removeEntity(scheduler, this);

            world.addEntity(supertree);
            supertree.scheduleTasks(scheduler, world, imageLibrary);

            return true;
        }

        return false;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }
}
