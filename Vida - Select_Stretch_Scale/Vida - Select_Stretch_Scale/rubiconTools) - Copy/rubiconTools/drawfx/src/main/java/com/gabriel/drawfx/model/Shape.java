package com.gabriel.drawfx.model;

import com.gabriel.drawfx.ScalingMode; // NEW IMPORT: Assume this is available
import com.gabriel.drawfx.service.RendererService;
import lombok.Data;
import java.awt.*;

@Data
public abstract class Shape {
    int id;
    private Point location;
    private Point end;
    private Color color;
    private Color fill;
    private RendererService rendererService;

    // NEW FIELDS for selection, move, and scale
    private ScalingMode scalingMode = ScalingMode.NONE;
    private Point originalLocation;
    private Point originalEnd;

    public Shape(Point location){
        this.setLocation(location);
        this.setEnd(location);
    }

    // NEW: Helper to get the bounding rectangle for selection
    public Rectangle getBounds() {
        int x = Math.min(location.x, end.x);
        int y = Math.min(location.y, end.y);
        int width = Math.abs(location.x - end.x);
        int height = Math.abs(location.y - end.y);
        return new Rectangle(x, y, width, height);
    }
}