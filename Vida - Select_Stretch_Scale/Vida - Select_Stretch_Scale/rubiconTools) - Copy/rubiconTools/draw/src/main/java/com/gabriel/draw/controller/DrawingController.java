package com.gabriel.draw.controller;

import com.gabriel.draw.model.Ellipse;
import com.gabriel.draw.model.Line;
import com.gabriel.draw.model.Rectangle;
import com.gabriel.draw.view.DrawingView;
import com.gabriel.drawfx.DrawMode;
import com.gabriel.drawfx.EditMode; // NEW IMPORT
import com.gabriel.drawfx.ShapeMode;
import com.gabriel.drawfx.model.Drawing; // NEW IMPORT
import com.gabriel.drawfx.model.Shape;
import com.gabriel.drawfx.service.AppService;
import com.gabriel.drawfx.service.ScalerService;
import com.gabriel.drawfx.service.SearchService; // NEW IMPORT
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import com.gabriel.drawfx.ScalingMode; // NEW IMPORT

public class DrawingController  implements MouseListener, MouseMotionListener {
    private Point end;
    private Point startMove; // Point where mouse was pressed for move/scale
    final private DrawingView drawingView;
    private Shape currentShape;
    private final AppService appService;
    private final SearchService searchService; // NEW FIELD
    private final ScalerService scalerService;

    public DrawingController(AppService appService, DrawingView drawingView){
        this.appService = appService;
        this.drawingView = drawingView;
        this.searchService = new SearchService(appService); // Initialize SearchService
        this.scalerService = new ScalerService();
        drawingView.addMouseListener(this);
        drawingView.addMouseMotionListener(this);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        // Use ShapeMode.None for pointer tool functionality
        if(appService.getShapeMode() == ShapeMode.None) {
            searchService.search(e.getPoint());
            appService.repaint();
        }
    }

    @Override
public void mousePressed(MouseEvent e) {
    Point start = e.getPoint();
    Drawing drawing = (Drawing) appService.getModel();

    if (appService.getDrawMode() == DrawMode.Idle) {
        // --- Drawing Mode ---
        if (appService.getShapeMode() != ShapeMode.None) {
            switch (appService.getShapeMode()) {
                case Line: currentShape = new Line(start, start); break;
                case Rectangle: currentShape = new Rectangle(start, start); break;
                case Ellipse: currentShape = new Ellipse(start, start); break;
                default: return;
            }
            currentShape.setColor(appService.getColor());
            currentShape.setFill(appService.getFill());
            currentShape.getRendererService().render(drawingView.getGraphics(), currentShape, false);
            appService.setDrawMode(DrawMode.MousePressed);
        }
        // --- Pointer Mode ---
        else if (appService.getShapeMode() == ShapeMode.None) {
            searchService.search(start); // Search for a shape to select/move
            if (!drawing.getSelectedShapes().isEmpty()) {
                currentShape = drawing.getSelectedShapes().get(0);
                startMove = start;

                // Save originals for move/scale
                currentShape.setOriginalLocation(new Point(currentShape.getLocation()));
                currentShape.setOriginalEnd(new Point(currentShape.getEnd()));

                // 🔹 Check if near a corner/side for scaling
                Point loc = currentShape.getLocation();
                Point end = currentShape.getEnd();

                int x1 = Math.min(loc.x, end.x);
                int y1 = Math.min(loc.y, end.y);
                int x2 = Math.max(loc.x, end.x);
                int y2 = Math.max(loc.y, end.y);
                int buffer = 5;

                ScalingMode mode = null;

                // Corners
                if (isNear(start, x1, y1, buffer)) mode = ScalingMode.UPPERLEFT;
                else if (isNear(start, x2, y1, buffer)) mode = ScalingMode.UPPERRIGHT;
                else if (isNear(start, x1, y2, buffer)) mode = ScalingMode.LOWERLEFT;
                else if (isNear(start, x2, y2, buffer)) mode = ScalingMode.LOWERRIGHT;

                // Sides
                else if (isNear(start.x, x1, buffer) && start.y >= y1 && start.y <= y2)
                    mode = ScalingMode.MIDDLELEFT;
                else if (isNear(start.x, x2, buffer) && start.y >= y1 && start.y <= y2)
                    mode = ScalingMode.MIDDLERIGHT;
                else if (isNear(start.y, y1, buffer) && start.x >= x1 && start.x <= x2)
                    mode = ScalingMode.MIDDLETOP;
                else if (isNear(start.y, y2, buffer) && start.x >= x1 && start.x <= x2)
                    mode = ScalingMode.MIDDLEBOTTOM;

                // If scaling grip found → set mode, else it’s a move
                currentShape.setScalingMode(mode);

                appService.setDrawMode(DrawMode.Pointer); // Stay in edit mode
            } else {
                appService.setDrawMode(DrawMode.Idle);
            }
            appService.repaint();
        }
    }
}

// --- helper functions ---
private boolean isNear(Point p, int x, int y, int buffer) {
    return Math.abs(p.x - x) <= buffer && Math.abs(p.y - y) <= buffer;
}
private boolean isNear(int value, int target, int buffer) {
    return Math.abs(value - target) <= buffer;
}

    @Override
    public void mouseReleased(MouseEvent e) {
        Drawing drawing = (Drawing) appService.getModel();

        if (appService.getDrawMode() == DrawMode.MousePressed) {
            // Existing New Shape Creation Logic
            if (currentShape != null) {
                end = e.getPoint();
                currentShape.getRendererService().render(drawingView.getGraphics(), currentShape, true);
                appService.scale(currentShape, end);
                appService.create(currentShape);
            }
            appService.setDrawMode(DrawMode.Idle);
            appService.repaint();
        } else if (appService.getDrawMode() == DrawMode.Pointer && currentShape != null) {
            // New Move Logic
            Point finalPoint = e.getPoint();
            Point finalLoc = currentShape.getLocation();
            Point finalEnd = currentShape.getEnd();
            if (drawing.getEditMode() == EditMode.MOVE) {
                // Calculate the final location based on the original starting point and the drag delta
                int dx = finalPoint.x - startMove.x;
                int dy = finalPoint.y - startMove.y;
                finalLoc = new Point(currentShape.getOriginalLocation().x + dx,
                        currentShape.getOriginalLocation().y + dy);


                // Calculate the final end point for consistency (important for undo/redo)
                finalEnd = new Point(currentShape.getOriginalEnd().x + dx,
                        currentShape.getOriginalEnd().y + dy);

                // Only create a command if the shape actually moved
                if (!currentShape.getOriginalLocation().equals(finalLoc)) {
                    appService.move(currentShape, finalLoc);
                }
            }else if (drawing.getEditMode() == EditMode.SCALE) { // <-- NEW SCALE LOGIC
                // The finalLoc and finalEnd already contain the scaled coordinates
                // because they were updated *temporarily* in mouseDragged.

                // Check if bounds have actually changed from original to prevent unnecessary command
                if (!currentShape.getOriginalLocation().equals(finalLoc) ||
                        !currentShape.getOriginalEnd().equals(finalEnd)) {

                    // Call the appService.scale that accepts two points (which uses ScaleShapeCommand)
                    appService.scale(currentShape, finalLoc, finalEnd);
                }
            } // <-- END NEW SCALE LOGIC

            // Reset state
            startMove = null;
            currentShape.setScalingMode(ScalingMode.NONE);
            currentShape = null;
            appService.setDrawMode(DrawMode.Idle);
            appService.repaint();
        }
    }

    // In com.gabriel.draw.controller.DrawingController.java

    @Override
public void mouseDragged(MouseEvent e) {
    Point currentPoint = e.getPoint();
    Drawing drawing = (Drawing) appService.getModel();

    if (appService.getDrawMode() == DrawMode.MousePressed) {
        // --- Shape Creation Preview (keep trails intentionally erased/redrawn) ---
        end = e.getPoint();
        currentShape.getRendererService().render(drawingView.getGraphics(), currentShape, true); 
        appService.scale(currentShape, end);
        currentShape.getRendererService().render(drawingView.getGraphics(), currentShape, true);
    } 
    else if (appService.getDrawMode() == DrawMode.Pointer && currentShape != null) {
        // --- MOVE or SCALE (no trails!) ---
        
        // Instead of erasing manually, just update shape coords in memory
        if (drawing.getEditMode() == EditMode.MOVE && currentShape.getScalingMode() == null) {
            int dx = currentPoint.x - startMove.x;
            int dy = currentPoint.y - startMove.y;

            Point tempLoc = new Point(currentShape.getOriginalLocation().x + dx,
                                      currentShape.getOriginalLocation().y + dy);
            Point tempEnd = new Point(currentShape.getOriginalEnd().x + dx,
                                      currentShape.getOriginalEnd().y + dy);

            currentShape.setLocation(tempLoc);
            currentShape.setEnd(tempEnd);
        } 
        else if (drawing.getEditMode() == EditMode.SCALE && currentShape.getScalingMode() != null) {
            // Scale using ScalerService (with preview)
            scalerService.scale(currentShape, currentPoint);
        }

        // 🔑 Instead of drawing directly on Graphics → trigger a repaint of whole view
        appService.repaint();
    }
}

    // Unchanged mouseEntered, mouseExited, mouseMoved
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void mouseMoved(MouseEvent e) {}
}