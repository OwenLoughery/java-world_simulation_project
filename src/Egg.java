import processing.core.PImage;

import java.util.List;

public class Egg extends Period implements Image_Animation {
    public static final String EGG_KEY = "egg";
    public static final int EGG_PARSE_PROPERTY_COUNT = 0;

    public Egg(String id, Point position, List<PImage> images, double animation, double behavior) {
        super(id, position, images, animation, behavior);
    }


    public void scheduleTasks(EventScheduler scheduler, World world, ImageLibrary imageLibrary) {
        scheduleAnimation(scheduler, world, imageLibrary);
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
}
