import processing.core.PImage;

import java.util.List;

public class Trap extends Entity{
    public static final String TRAP_KEY = "trap";
    public static final int TRAP_PARSE_PROPERTY_COUNT = 0;

    public Trap(String id, Point position, List<PImage> images) {
        super(id, position, images);
    }

}

