import processing.core.PImage;

import java.util.List;

public class SpiritDude extends Entity {
    public static final String SPIRITDUDE_KEY = "spiritdude";
    public static final int SPIRITDUDE_PARSE_PROPERTY_COUNT = 0;
    public SpiritDude(String id, Point position, List<PImage> images) {
        super(id, position, images);
    }
}
