package com.gabriel.draw.view;

import com.gabriel.draw.controller.DrawingController;
import com.gabriel.draw.controller.DrawingWindowController;
import com.gabriel.drawfx.model.Drawing;
import com.gabriel.drawfx.model.Shape;
import com.gabriel.drawfx.service.AppService;

import javax.swing.*;
import java.awt.*;

public class DrawingView extends JPanel {
    private final AppService appService;

    public DrawingView(AppService appService){

        this.appService = appService;
        appService.setView(this);
        setDoubleBuffered(true);

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // clears background properly

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Drawing drawing = (Drawing) appService.getModel();
        if (drawing != null) {
            for (Shape shape : drawing.getShapes()) {
                if (shape.getRendererService() != null) {
                    shape.getRendererService().render(g2d, shape, false);
                }
            }
        }
    }
}
