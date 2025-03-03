import processing.core.PImage;

import java.util.List;

public abstract class Period extends Entity {
    private double animationPeriod;
    private double behaviorPeriod;
    public Period(String id, Point position, List<PImage> images, double animationPeriod, double behaviorPeriod) {
        super(id, position, images);
        this.animationPeriod = animationPeriod;
        this.behaviorPeriod = behaviorPeriod;
    }

    public double getAnimationPeriod() {
        return animationPeriod;
    }

    public double getBehaviorPeriod() {
        return behaviorPeriod;
    }

}
