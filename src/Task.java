/** A scheduled task to be carried out by a specific entity. */
public abstract class Task {
    /** Entity enacting the task. */
    private final Entity entity;

    public Task(Entity entity) {
        this.entity = entity;
    }

    /** Called when the task's scheduled time occurs. */
    public abstract void execute(EventScheduler scheduler);

    public Entity getEntity() {
        return entity;
    }
}
