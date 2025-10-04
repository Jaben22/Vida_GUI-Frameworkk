package com.gabriel.drawfx.service;
import com.gabriel.drawfx.ScalingMode;
import com.gabriel.drawfx.model.Shape;
import java.awt.*;

public final class ScalerService {

    // 1. For initial shape creation
    public void setEnd(Shape shape, Point newEnd){
        shape.setEnd(newEnd);
    }

    // 2. For temporary scaling during mouse drag (PREVIEW)
    public void scale(Shape shape, Point currentPoint) {
        ScalingMode mode = shape.getScalingMode();
        Point originalLoc = shape.getOriginalLocation();
        Point originalEnd = shape.getOriginalEnd();

        // Define new coordinates, initialized to the original bounds
        int newLocX = originalLoc.x;
        int newLocY = originalLoc.y;
        int newEndX = originalEnd.x;
        int newEndY = originalEnd.y;

        // Apply changes based on the scaling mode (grip being dragged)
        switch (mode) {
            case UPPERLEFT:
                newLocX = currentPoint.x;
                newLocY = currentPoint.y;
                break;
            case UPPERRIGHT:
                newLocY = currentPoint.y;
                newEndX = currentPoint.x;
                break;
            case LOWERLEFT:
                newLocX = currentPoint.x;
                newEndY = currentPoint.y;
                break;
            case LOWERRIGHT:
                newEndX = currentPoint.x;
                newEndY = currentPoint.y;
                break;
            case MIDDLETOP:
                newLocY = currentPoint.y;
                break;
            case MIDDLEBOTTOM:
                newEndY = currentPoint.y;
                break;
            case MIDDLELEFT: // Corrected from REDOLEFT
                newLocX = currentPoint.x;
                break;
            case MIDDLERIGHT: // Corrected from REDORIGHT
                newEndX = currentPoint.x;
                break;
            default:
                return;
        }

       
        // Apply the changes to the shape for temporary redraw
        // Note: These points remain un-normalized (allowing flipping)
        shape.setLocation(new Point(newLocX, newLocY));
        shape.setEnd(new Point(newEndX, newEndY));
    }

    // 3. For applying final command-based bounds (for undo/redo)
    // This is the method signature required by DrawingAppService (and used by ScaleShapeCommand)
    public void scale(Shape shape, Point newLoc, Point newEnd) {
        // Apply the final location and end points directly
        shape.setLocation(newLoc);
        shape.setEnd(newEnd);
    }
}