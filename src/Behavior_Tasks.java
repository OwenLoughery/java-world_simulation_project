public interface Behavior_Tasks {
    void scheduleTasks(EventScheduler scheduler, World world, ImageLibrary imageLibrary);

    void scheduleBehavior(EventScheduler scheduler, World world, ImageLibrary imageLibrary);

    void executeBehavior(World world, ImageLibrary imageLibrary, EventScheduler scheduler);

}
