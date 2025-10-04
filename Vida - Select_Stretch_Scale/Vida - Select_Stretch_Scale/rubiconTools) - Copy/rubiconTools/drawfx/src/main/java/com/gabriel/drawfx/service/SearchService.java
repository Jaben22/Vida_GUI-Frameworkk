package com.gabriel.drawfx.service;

import com.gabriel.drawfx.DrawMode;
import com.gabriel.drawfx.EditMode;
import com.gabriel.drawfx.ScalingMode;
import com.gabriel.drawfx.model.Drawing;
import com.gabriel.drawfx.model.Shape;
import java.awt.*;
import java.util.List;

public final class SearchService {
    AppService appService;
    private static final int GRIP_SIZE = 8; // Size of the interactive grip area

    public SearchService(AppService appService){
        this.appService = appService;
    }

    public void search(Point p) {
        Drawing drawing = ((Drawing) (appService.getModel()));
        List<Shape> shapes = drawing.getShapes();

        // Clear previous selections and modes
        drawing.getSelectedShapes().clear();
        drawing.setEditMode(EditMode.ADD);
        appService.setDrawMode(DrawMode.Idle);

        for (int i = shapes.size() - 1; i >= 0; i--) {
            Shape shape = shapes.get(i);

            // --- 1. Check for Scaling Grips (Priority 1: Scale) ---
            ScalingMode mode = selectVertex(shape, p);
            if (mode != ScalingMode.NONE) {
                drawing.getSelectedShapes().add(shape);
                shape.setScalingMode(mode); // Store which grip was hit
                drawing.setEditMode(EditMode.SCALE);
                appService.setDrawMode(DrawMode.Pointer); // Enter Pointer mode for drag
                return;
            }

            // --- 2. Check for Shape selection (Priority 2: Move) ---
            if (shape.getBounds().contains(p)) {
                drawing.getSelectedShapes().add(shape);
                drawing.setEditMode(EditMode.MOVE);
                appService.setDrawMode(DrawMode.Pointer);
                return;
            }
        }
    }

    private ScalingMode selectVertex(Shape shape, Point p) {
        Rectangle bounds = shape.getBounds();
        int x = bounds.x;
        int y = bounds.y;
        int w = bounds.width;
        int h = bounds.height;

        // Helper function to check if point p is near a target point (tx, ty)
        java.util.function.BiPredicate<Integer, Integer> isNear = (tx, ty) ->
                p.x >= tx - GRIP_SIZE && p.x <= tx + GRIP_SIZE &&
                        p.y >= ty - GRIP_SIZE && p.y <= ty + GRIP_SIZE;

        // Corner Grips
        if (isNear.test(x, y)) return ScalingMode.UPPERLEFT;
        if (isNear.test(x + w, y)) return ScalingMode.UPPERRIGHT;
        if (isNear.test(x, y + h)) return ScalingMode.LOWERLEFT;
        if (isNear.test(x + w, y + h)) return ScalingMode.LOWERRIGHT;

        // Midpoint Grips (Approximate locations)
        if (isNear.test(x + w / 2, y)) return ScalingMode.MIDDLETOP;
        if (isNear.test(x + w / 2, y + h)) return ScalingMode.MIDDLEBOTTOM;
        // {{ edit_1 }}
        if (isNear.test(x, y + h / 2)) return ScalingMode.MIDDLELEFT; // Fixed from REDOLEFT
        if (isNear.test(x + w, y + h / 2)) return ScalingMode.MIDDLERIGHT; // Fixed from REDORIGHT
        // {{ edit_1 }}

        return ScalingMode.NONE;
    }
}