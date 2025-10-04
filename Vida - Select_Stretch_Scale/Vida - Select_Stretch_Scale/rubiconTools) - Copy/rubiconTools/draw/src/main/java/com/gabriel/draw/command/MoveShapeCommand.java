package com.gabriel.draw.command;

import com.gabriel.drawfx.command.Command;
import com.gabriel.drawfx.model.Shape;
import com.gabriel.drawfx.service.AppService;
import java.awt.Point;

public class MoveShapeCommand implements Command {
    private final AppService appService;
    private final Shape shape;
    private final Point oldLoc;
    private final Point newLoc;

    public MoveShapeCommand(AppService appService, Shape shape, Point oldLoc, Point newLoc) {
        this.appService = appService;
        this.shape = shape;
        this.oldLoc = oldLoc;
        this.newLoc = newLoc;
    }

    @Override
    public void execute() {
        // Execute the move to the new location
        appService.move(shape, newLoc);
        appService.repaint();
    }

    @Override
    public void undo() {
        // Undo the move to the old location
        appService.move(shape, oldLoc);
        appService.repaint();
    }

    @Override
    public void redo() {
        // Redo the move to the new location
        appService.move(shape, newLoc);
        appService.repaint();
    }
}