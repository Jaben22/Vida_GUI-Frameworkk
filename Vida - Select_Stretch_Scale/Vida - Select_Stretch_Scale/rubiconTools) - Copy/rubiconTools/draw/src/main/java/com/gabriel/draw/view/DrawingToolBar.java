package com.gabriel.draw.view;

import com.gabriel.draw.controller.ActionController;
import com.gabriel.drawfx.ActionCommand;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.net.URL;

public class DrawingToolBar extends JToolBar {
    JButton undobutton;
    JButton redoButton;
    public DrawingToolBar(ActionListener actionListener){

        undobutton = new JButton();

        String imgLocation = "images/"
                + "undoButton"
                +".png";
        URL imageURL = DrawingToolBar.class.getResource(imgLocation);

        undobutton.setActionCommand(ActionCommand.UNDO);
        undobutton.setToolTipText("Undo");
        undobutton.addActionListener(actionListener);
        undobutton.setIcon(new ImageIcon(imageURL, "Undo"));
        if (imageURL != null) {
            ImageIcon original = new ImageIcon(imageURL);
            Image scaled = original.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            undobutton.setIcon(new ImageIcon(scaled, "Undo"));
        }
        undobutton.setEnabled(false);
        add(undobutton);

        redoButton = new JButton();

        imgLocation = "images/"
                + "redoButton"
                +".png";
        imageURL = DrawingToolBar.class.getResource(imgLocation);

        redoButton.setActionCommand(ActionCommand.REDO);
        redoButton.setToolTipText("Redo");
        redoButton.addActionListener(actionListener);
        redoButton.setIcon(new ImageIcon(imageURL, "Redo"));
        if (imageURL != null) {
            ImageIcon original = new ImageIcon(imageURL);
            Image scaled = original.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            redoButton.setIcon(new ImageIcon(scaled, "Redo"));
        }redoButton.setEnabled(false);
        add(redoButton);

        JButton button = new JButton();

        imgLocation = "images/"
                + "ellipseButton"
                +".png";
         imageURL = DrawingToolBar.class.getResource(imgLocation);

        button.setActionCommand(ActionCommand.ELLIPSE);
        button.setToolTipText("Ellipse");
        button.addActionListener(actionListener);
        button.setIcon(new ImageIcon(imageURL, "Ellipse"));
        if (imageURL != null) {
            ImageIcon original = new ImageIcon(imageURL);
            Image scaled = original.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaled, "Ellipse"));
        }
        add(button);

        button = new JButton();

        imgLocation = "images/"
                + "lineButton"
                +".png";
        imageURL = DrawingToolBar.class.getResource(imgLocation);

        button.setActionCommand(ActionCommand.LINE);
        button.setToolTipText("Line");
        button.addActionListener(actionListener);
        button.setIcon(new ImageIcon(imageURL, "Line"));
        if (imageURL != null) {
            ImageIcon original = new ImageIcon(imageURL);
            Image scaled = original.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaled, "Line"));
        }add(button);

        button = new JButton();

        imgLocation = "images/"
                + "rectangleButton"
                +".png";
        imageURL = DrawingToolBar.class.getResource(imgLocation);

        button.setActionCommand(ActionCommand.RECT);
        button.setToolTipText("Rectangle");
        button.addActionListener(actionListener);
        button.setIcon(new ImageIcon(imageURL, "Rectangle"));
        if (imageURL != null) {
            ImageIcon original = new ImageIcon(imageURL);
            Image scaled = original.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaled, "Rectangle"));
        }
        add(button);

        button = new JButton();

        imgLocation = "images/"
                + "setColorButton"
                +".png";
        imageURL = DrawingToolBar.class.getResource(imgLocation);

        button.setActionCommand(ActionCommand.SETCOLOR);
        button.setToolTipText("Set Color");
        button.addActionListener(actionListener);
        button.setIcon(new ImageIcon(imageURL, "Set Color"));
        if (imageURL != null) {
            ImageIcon original = new ImageIcon(imageURL);
            Image scaled = original.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaled, "Set Color"));
        }
        add(button);

        button = new JButton();

        imgLocation = "images/"
                + "point"
                +".png";
        imageURL = DrawingToolBar.class.getResource(imgLocation);

        button.setActionCommand(ActionCommand.POINTER);
        button.setToolTipText("Pointer");
        button.addActionListener(actionListener);
        button.setIcon(new ImageIcon(imageURL, "Pointer"));
        if (imageURL != null) {
            ImageIcon original = new ImageIcon(imageURL);
            Image scaled = original.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(scaled, "Pointer"));
        }
        add(button);

    }
    public void setUndoEnabled(boolean enabled){
        undobutton.setEnabled(enabled);
    }
    public void setRedoButton(boolean enabled){
        redoButton.setEnabled(enabled);
    }
}
