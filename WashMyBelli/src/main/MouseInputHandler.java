package main;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.Iterator;

public class MouseInputHandler implements MouseListener, MouseMotionListener {

    private UIManager uiManager;

    public MouseInputHandler(UIManager uiManager) {
        this.uiManager = uiManager;
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        uiManager.mouseX = e.getX();
        uiManager.mouseY = e.getY();

        if (uiManager.isMousePressed && uiManager.currentDragTarget != null && uiManager.isInLevel) {
            DraggableObj dragged = uiManager.currentDragTarget;

            // Move while preserving the offset where the user grabbed the tool
            dragged.x = e.getX() - dragged.dragOffsetX;
            dragged.y = e.getY() - dragged.dragOffsetY;

            // Remove dust patches that collide
            Iterator<DustPatch> it = uiManager.dustPatches.iterator();
            while (it.hasNext()) {
                DustPatch dust = it.next();
                if (dust.checkCollision(dragged)) {
                    it.remove(); // cleaned
                }
            }
        }

        uiManager.repaint();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        uiManager.mouseX = e.getX();
        uiManager.mouseY = e.getY();
        uiManager.repaint();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        uiManager.isMousePressed = true;
        uiManager.currentDragTarget = null;

        // Select top-most tool under cursor (iterate from end)
        for (int i = uiManager.draggableObjects.size() - 1; i >= 0; i--) {
            DraggableObj obj = uiManager.draggableObjects.get(i);
            if (obj.contains(e.getX(), e.getY())) {
                uiManager.currentDragTarget = obj;
                // set the offset so the grabbed point is preserved
                obj.dragOffsetX = e.getX() - obj.x;
                obj.dragOffsetY = e.getY() - obj.y;
                break;
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        uiManager.isMousePressed = false;

        if (uiManager.currentDragTarget != null) {
            // Snap back to original spot
            DraggableObj obj = uiManager.currentDragTarget;
            obj.x = obj.originalX;
            obj.y = obj.originalY;
            uiManager.currentDragTarget = null;
        }

        uiManager.repaint();
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}


