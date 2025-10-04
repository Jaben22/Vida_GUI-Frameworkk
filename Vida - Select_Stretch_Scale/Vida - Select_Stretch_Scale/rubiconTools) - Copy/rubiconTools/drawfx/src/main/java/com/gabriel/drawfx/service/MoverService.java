package com.gabriel.drawfx.service;

import com.gabriel.drawfx.model.Shape;
import java.awt.*;

public final class MoverService {
    // We only need a method to set the shape's final location
    public void  move(Shape shape, Point newLoc)
    {
        // Calculate the difference between the shape's current location and the new location
        // This is necessary because the shape's location needs to change relative to its 'end' point too
        int dx = newLoc.x - shape.getLocation().x;
        int dy = newLoc.y - shape.getLocation().y;

        // Apply the delta to both location and end points
        shape.getLocation().x += dx;
        shape.getLocation().y += dy;
        shape.getEnd().x += dx;
        shape.getEnd().y += dy;
    }
}