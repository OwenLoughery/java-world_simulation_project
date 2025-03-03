public interface Image_Animation {
    void updateImage();

    void scheduleAnimation(EventScheduler scheduler, World world, ImageLibrary imageLibrary);

    double getAnimationPeriod();
}
