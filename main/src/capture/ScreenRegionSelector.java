package capture;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.KeyStroke;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.awt.KeyEventDispatcher;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;

public class ScreenRegionSelector extends JWindow {
    private final Rectangle screenBounds;
    private final BufferedImage screenImage;
    private final Object lock = new Object();
    private Point startPoint;
    private Point endPoint;
    private Rectangle selectedRegion;
    private KeyEventDispatcher escapeDispatcher;
    private boolean finished;

    private ScreenRegionSelector(Rectangle screenBounds, BufferedImage screenImage) {
        this.screenBounds = new Rectangle(screenBounds);
        this.screenImage = screenImage;
        setBounds(screenBounds);
        setAlwaysOnTop(true);
        setFocusableWindowState(true);

        SelectionPanel panel = new SelectionPanel();
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        panel.setFocusable(true);
        setContentPane(panel);
        installKeyBindings(panel);
        installMouseHandlers(panel);
    }

    public static Rectangle select(final Rectangle screenBounds, final BufferedImage screenImage)
            throws InvocationTargetException, InterruptedException {
        final ScreenRegionSelector[] selector = new ScreenRegionSelector[1];
        EventQueue.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                selector[0] = new ScreenRegionSelector(screenBounds, screenImage);
                selector[0].setVisible(true);
                selector[0].toFront();
                selector[0].requestSelectorFocus();
            }
        });
        return selector[0].waitForSelection();
    }

    private Rectangle waitForSelection() throws InterruptedException {
        synchronized (lock) {
            while (!finished) {
                lock.wait();
            }
            return selectedRegion == null ? null : new Rectangle(selectedRegion);
        }
    }

    private void installKeyBindings(JComponent component) {
        InputMap inputMap = component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = component.getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        actionMap.put("cancel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                finish(null);
            }
        });

        KeyAdapter escapeKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    event.consume();
                    finish(null);
                }
            }
        };
        component.addKeyListener(escapeKeyListener);
        addKeyListener(escapeKeyListener);

        escapeDispatcher = new KeyEventDispatcher() {
            @Override
            public boolean dispatchKeyEvent(KeyEvent event) {
                if (event.getID() == KeyEvent.KEY_PRESSED
                        && event.getKeyCode() == KeyEvent.VK_ESCAPE
                        && isVisible()) {
                    finish(null);
                    return true;
                }
                return false;
            }
        };
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(escapeDispatcher);
    }

    private void installMouseHandlers(final SelectionPanel panel) {
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (event.isPopupTrigger()) {
                    finish(null);
                    return;
                }
                startPoint = event.getLocationOnScreen();
                endPoint = startPoint;
                updateSelection(panel);
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                endPoint = event.getLocationOnScreen();
                updateSelection(panel);
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (event.isPopupTrigger()) {
                    finish(null);
                    return;
                }
                endPoint = event.getLocationOnScreen();
                updateSelection(panel);
                if (selectedRegion != null
                        && selectedRegion.width >= ScreenCaptureService.MIN_SELECTION_SIZE
                        && selectedRegion.height >= ScreenCaptureService.MIN_SELECTION_SIZE) {
                    finish(selectedRegion);
                } else {
                    finish(null);
                }
            }
        };
        panel.addMouseListener(mouseAdapter);
        panel.addMouseMotionListener(mouseAdapter);
    }

    private void updateSelection(JComponent component) {
        if (startPoint == null || endPoint == null) {
            selectedRegion = null;
        } else {
            int x = Math.min(startPoint.x, endPoint.x);
            int y = Math.min(startPoint.y, endPoint.y);
            int width = Math.abs(startPoint.x - endPoint.x);
            int height = Math.abs(startPoint.y - endPoint.y);
            selectedRegion = new Rectangle(x, y, width, height);
        }
        component.repaint();
    }

    private void finish(Rectangle region) {
        synchronized (lock) {
            if (finished) {
                return;
            }
            selectedRegion = region == null ? null : new Rectangle(region);
            finished = true;
            if (escapeDispatcher != null) {
                KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(escapeDispatcher);
                escapeDispatcher = null;
            }
            dispose();
            lock.notifyAll();
        }
    }

    private void requestSelectorFocus() {
        requestFocus();
        requestFocusInWindow();
        getContentPane().requestFocus();
        getContentPane().requestFocusInWindow();
    }

    private class SelectionPanel extends JPanel {
        private SelectionPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D graphics2D = (Graphics2D) graphics.create();
            try {
                graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                graphics2D.drawImage(screenImage, 0, 0, null);
                graphics2D.setColor(new Color(0, 0, 0, 120));
                graphics2D.fillRect(0, 0, getWidth(), getHeight());

                if (selectedRegion != null) {
                    Rectangle localSelection = new Rectangle(selectedRegion);
                    localSelection.translate(-screenBounds.x, -screenBounds.y);
                    graphics2D.setColor(new Color(255, 255, 255, 55));
                    graphics2D.fill(localSelection);
                    graphics2D.setColor(Color.WHITE);
                    graphics2D.setStroke(new BasicStroke(2f));
                    graphics2D.draw(localSelection);
                }

                graphics2D.setColor(Color.WHITE);
                graphics2D.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
                graphics2D.drawString("Drag over Japanese text. Press Esc to cancel.", 24, 36);
            } finally {
                graphics2D.dispose();
            }
        }
    }
}
