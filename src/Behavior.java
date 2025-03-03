import java.awt.*;

public class Behavior extends Task{
    private ImageLibrary imageLibrary;
    private World world;
    public Behavior(Entity entity, World world, ImageLibrary imageLibrary) {
        super(entity);
        this.imageLibrary = imageLibrary;
        this.world = world;
    }


    /** Performs 'Behavior' specific logic. */
    @Override
    public void execute(EventScheduler scheduler) {
        Entity entity = getEntity();
        Behavior_Tasks behavior = (Behavior_Tasks) entity;
        behavior.executeBehavior(world, imageLibrary, scheduler);
    }
}
