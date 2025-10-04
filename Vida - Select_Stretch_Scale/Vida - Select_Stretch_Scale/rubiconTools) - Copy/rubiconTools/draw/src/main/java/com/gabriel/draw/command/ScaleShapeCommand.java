package com.gabriel.draw.command;

import com.gabriel.drawfx.command.Command;
import com.gabriel.drawfx.model.Shape;
import com.gabriel.drawfx.service.AppService;
import java.awt.Point;

public class ScaleShapeCommand implements Command {
    private final AppService appService;
    private final Shape shape;
    private final Point oldLoc;
    private final Point oldEnd;
    private final Point newLoc;
    private final Point newEnd;

    public ScaleShapeCommand(AppService appService, Shape shape, Point oldLoc, Point oldEnd, Point newLoc, Point newEnd) {
        this.appService = appService;
        this.shape = shape;
        this.oldLoc = oldLoc;
        this.oldEnd = oldEnd;
        this.newLoc = newLoc;
        this.newEnd = newEnd;
    }

    @Override
    public void execute() {
        appService.scale(shape, newLoc, newEnd); // Will update both location and end
    }

    @Override
    public void undo() {
        appService.scale(shape, oldLoc, oldEnd); // Restore to old bounds
        appService.repaint();
    }

    @Override
    public void redo() {
        appService.scale(shape, newLoc, newEnd); // Apply new bounds
        appService.repaint();
    }
}