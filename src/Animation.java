public class Animation extends Task{
    private int repeatCount;
    public Animation(Entity entity, int repeatCount) {
        super(entity);
        this.repeatCount = repeatCount;
    }

    @Override
    public void execute(EventScheduler scheduler) {
        Entity entity = getEntity();
        Image_Animation image = (Image_Animation) entity;
        image.updateImage();

        if (repeatCount != 1) {
            scheduler.scheduleEvent(
                    getEntity(),
                    new Animation(entity, Math.max(this.repeatCount - 1, 0)),
                    image.getAnimationPeriod()
            );
        }
    }

}
