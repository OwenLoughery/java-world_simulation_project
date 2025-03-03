/** A scheduled task to be carried out by a specific entity. */
public class Task {
    /**
     * Enumerated type defining different kinds of tasks that entities take in the world.
     * Specific values are assigned to the task's 'kind' instance variable at initialization.
     * There are two types of tasks: animations (image updates) and behaviors (logic updates).
     */
    public enum TaskKind {
        ANIMATION,
        BEHAVIOR
    }

    /** Type that determines instance logic and categorization. */
    private final TaskKind kind;

    /** Entity enacting the task. */
    private final Entity entity;

    /** World in which the task occurs. */
    private final World world;

    /** Image data that may be used by the task. */
    private final ImageLibrary imageLibrary;

    /** Number of animation repeats. A zero indicates indefinite repeats. */
    private int repeatCount;

    /**
     * Constructs an Task object with specified characteristics.
     * In the base program, this is not called directly.
     * Instead, the encapsulated 'create' method are used to create specific kinds.
     *
     * @param kind The type that determines instance logic and categorization.
     * @param entity The entity enacting the task.
     * @param world The world in which the task occurs.
     * @param imageLibrary The image data that may be used by the task.
     * @param repeatCount The number of animation repeats. A zero indicates indefinite repeats.
     */
    public Task(TaskKind kind, Entity entity, World world, ImageLibrary imageLibrary, int repeatCount) {
        this.kind = kind;
        this.entity = entity;
        this.world = world;
        this.imageLibrary = imageLibrary;
        this.repeatCount = repeatCount;
    }

    /**
     * Returns a new 'Animation' type task.
     * Constructor arguments provide hints to data necessary for a subclass.
     *
     * @param entity The entity that the animation is applied to.
     * @param repeatCount The number of animation repeats. A zero indicates indefinite repeats.
     *
     * @return A new Task object configured as a(n) 'Animation'.
     */
    public static Task createAnimation(Entity entity, int repeatCount) {
        return new Task(TaskKind.ANIMATION, entity, null, null, repeatCount);
    }

    /**
     * Returns a new 'Behavior' type task.
     * Constructor arguments provide hints to data necessary for a subclass.
     *
     * @param entity The entity enacting the behavior.
     * @param world The world in which the behavior occurs.
     * @param imageLibrary The image data that may be used by the behavior.
     *
     * @return A new Task object configured as a(n) 'Behavior'.
     */
    public static Task createBehavior(Entity entity, World world, ImageLibrary imageLibrary) {
        return new Task(TaskKind.BEHAVIOR, entity, world, imageLibrary, 0);
    }

    /** Called when the task's scheduled time occurs. */
    public void execute(EventScheduler scheduler) {
        switch (kind) {
            case ANIMATION:
                executeAnimation(scheduler);
                break;
            case BEHAVIOR:
                executeBehavior(scheduler);
                break;
            default:
                throw new UnsupportedOperationException(String.format("execute not supported for %s", kind));
        }
    }

    /** Performs 'Animation' specific logic. */
    public void executeAnimation(EventScheduler scheduler) {
        entity.updateImage();

        if (repeatCount != 1) {
            scheduler.scheduleEvent(entity, createAnimation(this.entity, Math.max(this.repeatCount - 1, 0)), entity.getAnimationPeriod());
        }
    }

    /** Performs 'Behavior' specific logic. */
    public void executeBehavior(EventScheduler scheduler) {
        entity.executeBehavior(world, imageLibrary, scheduler);
    }

}
