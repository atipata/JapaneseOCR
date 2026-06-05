package app;

import settings.AppSettings;
import settings.AppearancePalette;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ButtonModel;
import javax.swing.JCheckBox;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButton;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JToolTip;
import javax.swing.JToolBar;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.SwingConstants;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicMenuBarUI;
import javax.swing.plaf.basic.BasicMenuUI;
import javax.swing.plaf.basic.BasicMenuItemUI;
import javax.swing.plaf.basic.BasicPopupMenuUI;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public final class AppearanceManager {
    private AppearanceManager() {
    }

    public static void applyDefaults(AppSettings settings) {
        Palette palette = Palette.from(settings);
        FontUIResource font = new FontUIResource(baseFont(settings));
        UIDefaults defaults = UIManager.getDefaults();
        List<Object> fontKeys = new ArrayList<Object>();
        Enumeration<Object> keys = defaults.keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = defaults.get(key);
            if (value instanceof Font || key.toString().toLowerCase().endsWith("font")) {
                fontKeys.add(key);
            }
        }
        for (Object key : fontKeys) {
            defaults.put(key, font);
        }

        putColorDefaults(palette);
    }

    public static void applyToWindow(Window window, AppSettings settings) {
        if (window == null) {
            return;
        }

        applyDefaults(settings);
        SwingUtilities.updateComponentTreeUI(window);
        applyComponent(window, Palette.from(settings), baseFont(settings));
        window.invalidate();
        window.validate();
        window.repaint();
    }

    private static Font baseFont(AppSettings settings) {
        return new Font(AppSettings.defaultFontFamily(), Font.PLAIN, 13);
    }

    private static void putColorDefaults(Palette palette) {
        UIManager.put("control", palette.background);
        UIManager.put("controlText", palette.foreground);
        UIManager.put("window", palette.background);
        UIManager.put("windowText", palette.foreground);
        UIManager.put("text", palette.inputBackground);
        UIManager.put("textText", palette.foreground);
        UIManager.put("textHighlight", palette.selection);
        UIManager.put("textHighlightText", palette.selectionForeground);
        UIManager.put("textInactiveText", palette.mutedForeground);
        UIManager.put("info", palette.surface);
        UIManager.put("infoText", palette.foreground);
        UIManager.put("nimbusBase", palette.selection);
        UIManager.put("nimbusFocus", palette.selection);
        UIManager.put("nimbusLightBackground", palette.inputBackground);

        UIManager.put("Panel.background", palette.background);
        UIManager.put("OptionPane.background", palette.background);
        UIManager.put("OptionPane.messageForeground", palette.foreground);
        UIManager.put("Label.foreground", palette.foreground);
        UIManager.put("TitledBorder.titleColor", palette.foreground);
        UIManager.put("TitledBorder.border", BorderFactory.createLineBorder(palette.border));

        UIManager.put("Button.background", palette.buttonBackground);
        UIManager.put("Button.foreground", palette.foreground);
        UIManager.put("Button.select", palette.pressedButtonBackground);
        UIManager.put("Button.focus", palette.selection);
        UIManager.put("Button.border", BorderFactory.createLineBorder(palette.border));
        UIManager.put("ToggleButton.background", palette.buttonBackground);
        UIManager.put("ToggleButton.foreground", palette.foreground);
        UIManager.put("ToggleButton.select", palette.pressedButtonBackground);
        UIManager.put("ToggleButton.focus", palette.selection);
        UIManager.put("CheckBox.background", palette.background);
        UIManager.put("CheckBox.foreground", palette.foreground);
        UIManager.put("RadioButton.background", palette.background);
        UIManager.put("RadioButton.foreground", palette.foreground);

        UIManager.put("TextField.background", palette.inputBackground);
        UIManager.put("TextField.foreground", palette.foreground);
        UIManager.put("TextField.caretForeground", palette.foreground);
        UIManager.put("TextField.inactiveBackground", palette.inputBackground);
        UIManager.put("TextField.inactiveForeground", palette.mutedForeground);
        UIManager.put("FormattedTextField.background", palette.inputBackground);
        UIManager.put("FormattedTextField.foreground", palette.foreground);
        UIManager.put("FormattedTextField.caretForeground", palette.foreground);
        UIManager.put("FormattedTextField.inactiveBackground", palette.inputBackground);
        UIManager.put("FormattedTextField.inactiveForeground", palette.mutedForeground);
        UIManager.put("TextArea.background", palette.inputBackground);
        UIManager.put("TextArea.foreground", palette.foreground);
        UIManager.put("TextArea.caretForeground", palette.foreground);
        UIManager.put("TextPane.background", palette.inputBackground);
        UIManager.put("TextPane.foreground", palette.foreground);
        UIManager.put("TextPane.caretForeground", palette.foreground);
        UIManager.put("EditorPane.background", palette.inputBackground);
        UIManager.put("EditorPane.foreground", palette.foreground);
        UIManager.put("TextField.selectionBackground", palette.selection);
        UIManager.put("TextArea.selectionBackground", palette.selection);
        UIManager.put("TextPane.selectionBackground", palette.selection);
        UIManager.put("TextField.selectionForeground", palette.selectionForeground);
        UIManager.put("TextArea.selectionForeground", palette.selectionForeground);
        UIManager.put("TextPane.selectionForeground", palette.selectionForeground);
        UIManager.put("FormattedTextField.selectionBackground", palette.selection);
        UIManager.put("FormattedTextField.selectionForeground", palette.selectionForeground);

        UIManager.put("List.background", palette.inputBackground);
        UIManager.put("List.foreground", palette.foreground);
        UIManager.put("List.selectionBackground", palette.selection);
        UIManager.put("List.selectionForeground", palette.selectionForeground);
        UIManager.put("ComboBox.background", palette.inputBackground);
        UIManager.put("ComboBox.foreground", palette.foreground);
        UIManager.put("ComboBox.disabledBackground", palette.inputBackground);
        UIManager.put("ComboBox.disabledForeground", palette.mutedForeground);
        UIManager.put("ComboBox.selectionBackground", palette.selection);
        UIManager.put("ComboBox.selectionForeground", palette.selectionForeground);
        UIManager.put("ComboBox.buttonBackground", palette.buttonBackground);
        UIManager.put("ComboBox.buttonDarkShadow", palette.border);
        UIManager.put("ComboBox.buttonHighlight", palette.buttonBackground);
        UIManager.put("ComboBox.buttonShadow", palette.border);
        UIManager.put("ComboBox.border", BorderFactory.createLineBorder(palette.border));
        UIManager.put("Spinner.background", palette.inputBackground);
        UIManager.put("Spinner.foreground", palette.foreground);
        UIManager.put("Spinner.border", BorderFactory.createLineBorder(palette.border));

        UIManager.put("MenuBar.background", palette.background);
        UIManager.put("MenuBar.foreground", palette.foreground);
        UIManager.put("MenuBar.border", BorderFactory.createMatteBorder(0, 0, 1, 0, palette.border));
        UIManager.put("Menu.background", palette.background);
        UIManager.put("Menu.foreground", palette.foreground);
        UIManager.put("Menu.selectionBackground", palette.hoverButtonBackground);
        UIManager.put("Menu.selectionForeground", palette.foreground);
        UIManager.put("Menu.acceleratorForeground", palette.mutedForeground);
        UIManager.put("Menu.acceleratorSelectionForeground", palette.foreground);
        UIManager.put("Menu.border", BorderFactory.createEmptyBorder(3, 6, 3, 6));
        UIManager.put("MenuItem.background", palette.background);
        UIManager.put("MenuItem.foreground", palette.foreground);
        UIManager.put("MenuItem.selectionBackground", palette.hoverButtonBackground);
        UIManager.put("MenuItem.selectionForeground", palette.foreground);
        UIManager.put("MenuItem.acceleratorForeground", palette.mutedForeground);
        UIManager.put("MenuItem.acceleratorSelectionForeground", palette.foreground);
        UIManager.put("PopupMenu.background", palette.background);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(palette.border));
        UIManager.put("ToolBar.background", palette.background);
        UIManager.put("ToolBar.border", BorderFactory.createMatteBorder(0, 0, 1, 0, palette.border));
        UIManager.put("ToolTip.background", palette.surface);
        UIManager.put("ToolTip.foreground", palette.foreground);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(palette.border));
        UIManager.put("TabbedPane.background", palette.background);
        UIManager.put("TabbedPane.foreground", palette.foreground);
        UIManager.put("TabbedPane.darkShadow", palette.border);
        UIManager.put("TabbedPane.focus", palette.selection);
        UIManager.put("TabbedPane.highlight", palette.surface);
        UIManager.put("TabbedPane.light", palette.surface);
        UIManager.put("TabbedPane.selected", palette.surface);
        UIManager.put("TabbedPane.selectHighlight", palette.selection);
        UIManager.put("TabbedPane.shadow", palette.border);
        UIManager.put("TabbedPane.tabAreaBackground", palette.background);
        UIManager.put("TabbedPane.contentAreaColor", palette.background);
        UIManager.put("ScrollPane.background", palette.background);
        UIManager.put("Viewport.background", palette.background);
        UIManager.put("SplitPane.background", palette.background);
        UIManager.put("SplitPane.border", BorderFactory.createLineBorder(palette.border));
        UIManager.put("SplitPane.darkShadow", palette.border);
        UIManager.put("SplitPane.dividerFocusColor", palette.border);
        UIManager.put("SplitPane.highlight", palette.border);
        UIManager.put("SplitPane.shadow", palette.border);
        UIManager.put("SplitPaneDivider.draggingColor", palette.border);
        UIManager.put("Separator.foreground", palette.border);
        UIManager.put("Separator.background", palette.background);
        UIManager.put("ScrollBar.background", palette.background);
        UIManager.put("ScrollBar.thumb", palette.buttonBackground);
    }

    private static void applyComponent(Component component, Palette palette, Font font) {
        component.setFont(font);
        component.setForeground(palette.foreground);
        component.setBackground(backgroundFor(component, palette));

        if (component instanceof ImagePreviewPanel) {
            component.setForeground(palette.mutedForeground);
        } else if (component instanceof JToolTip) {
            component.setBackground(palette.surface);
            component.setForeground(palette.foreground);
        }

        if (component instanceof JTextComponent) {
            JTextComponent textComponent = (JTextComponent) component;
            textComponent.setCaretColor(palette.foreground);
            textComponent.setSelectionColor(palette.selection);
            textComponent.setSelectedTextColor(palette.selectionForeground);
            textComponent.setDisabledTextColor(palette.mutedForeground);
            textComponent.setOpaque(true);
        } else if (component instanceof JList) {
            JList<?> list = (JList<?>) component;
            list.setSelectionBackground(palette.selection);
            list.setSelectionForeground(palette.selectionForeground);
        } else if (component instanceof JComboBox) {
            configureComboBox((JComboBox<?>) component, palette, font);
        } else if (component instanceof JSpinner) {
            configureSpinner((JSpinner) component, palette);
        } else if (component instanceof JSplitPane) {
            configureSplitPane((JSplitPane) component, palette);
        } else if (component instanceof JSeparator) {
            configureSeparator((JSeparator) component, palette);
        } else if (component instanceof JMenuBar) {
            configureMenuBar((JMenuBar) component, palette);
        } else if (component instanceof JToolBar) {
            configureToolBar((JToolBar) component, palette);
        } else if (component instanceof JMenu) {
            configureMenu((JMenu) component, palette, font);
        } else if (component instanceof JMenuItem) {
            configureMenuItem((JMenuItem) component, palette);
        } else if (component instanceof JPopupMenu) {
            configurePopupMenu((JPopupMenu) component, palette);
        } else if (component instanceof AbstractButton) {
            configureButton((AbstractButton) component, palette);
        }

        if (component instanceof JLabel) {
            ((JLabel) component).setOpaque(false);
        }

        if (component instanceof JComponent) {
            JComponent jComponent = (JComponent) component;
            setOpaqueForTheme(jComponent);
            applyBorderColor(jComponent.getBorder(), palette.foreground, palette.border);
        }

        if (component instanceof JScrollPane) {
            JScrollPane scrollPane = (JScrollPane) component;
            scrollPane.getViewport().setBackground(palette.inputBackground);
            if (!(scrollPane.getBorder() instanceof TitledBorder)) {
                scrollPane.setBorder(BorderFactory.createLineBorder(palette.border));
            }
        } else if (component instanceof JTabbedPane) {
            configureTabbedPane((JTabbedPane) component, palette);
        }

        if (component instanceof Container) {
            Component[] children = ((Container) component).getComponents();
            for (Component child : children) {
                applyComponent(child, palette, font);
            }
        }
    }

    private static void configureComboBox(JComboBox<?> comboBox, Palette palette, Font font) {
        comboBox.setUI(new ThemedComboBoxUI(palette));
        comboBox.setOpaque(true);
        comboBox.setBackground(palette.inputBackground);
        comboBox.setForeground(palette.foreground);
        comboBox.setRenderer(new ThemedComboBoxRenderer(palette, font));

        Component editorComponent = comboBox.getEditor() == null ? null : comboBox.getEditor().getEditorComponent();
        if (editorComponent instanceof JTextComponent) {
            JTextComponent textComponent = (JTextComponent) editorComponent;
            textComponent.setOpaque(true);
            textComponent.setBackground(palette.inputBackground);
            textComponent.setForeground(palette.foreground);
            textComponent.setCaretColor(palette.foreground);
            textComponent.setSelectionColor(palette.selection);
            textComponent.setSelectedTextColor(palette.selectionForeground);
        }
    }

    private static void configureButton(AbstractButton button, Palette palette) {
        boolean plainControl = button instanceof JCheckBox || button instanceof JRadioButton;
        if (!plainControl) {
            button.setUI(new ThemedButtonUI(palette));
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(palette.border),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        }
        button.setOpaque(!plainControl);
        button.setContentAreaFilled(!plainControl);
        button.setBorderPainted(!plainControl);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setBackground(plainControl ? palette.background : palette.buttonBackground);
        button.setForeground(palette.foreground);
    }

    private static void configureMenuItem(JMenuItem menuItem, Palette palette) {
        menuItem.setUI(new ThemedMenuItemUI(palette));
        menuItem.setOpaque(true);
        menuItem.setBackground(palette.background);
        menuItem.setForeground(palette.foreground);
        menuItem.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 16));
        menuItem.setBorderPainted(false);
        menuItem.setHorizontalAlignment(SwingConstants.LEADING);
        menuItem.setHorizontalTextPosition(SwingConstants.TRAILING);
    }

    private static void configureMenu(JMenu menu, Palette palette, Font font) {
        menu.setUI(new ThemedMenuUI(palette));
        menu.setOpaque(true);
        menu.setBackground(palette.background);
        menu.setForeground(palette.foreground);
        menu.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        menu.setMargin(new Insets(0, 0, 0, 0));
        menu.setIconTextGap(0);
        menu.setHorizontalAlignment(SwingConstants.CENTER);
        menu.setHorizontalTextPosition(SwingConstants.CENTER);
        Dimension menuSize = menuLabelSize(menu);
        menu.setMinimumSize(menuSize);
        menu.setPreferredSize(menuSize);
        menu.setMaximumSize(menuSize);
        configurePopupMenu(menu.getPopupMenu(), palette);

        Component[] menuComponents = menu.getMenuComponents();
        for (int index = 0; index < menuComponents.length; index++) {
            applyComponent(menuComponents[index], palette, font);
        }
    }

    private static Dimension menuLabelSize(JMenu menu) {
        FontMetrics metrics = menu.getFontMetrics(menu.getFont());
        Insets insets = menu.getInsets();
        int width = metrics.stringWidth(menu.getText()) + insets.left + insets.right + 14;
        int height = Math.max(28, metrics.getHeight() + insets.top + insets.bottom);
        return new Dimension(width, height);
    }

    private static void configurePopupMenu(JPopupMenu popupMenu, Palette palette) {
        popupMenu.setUI(new BasicPopupMenuUI());
        popupMenu.setOpaque(true);
        popupMenu.setBackground(palette.background);
        popupMenu.setForeground(palette.foreground);
        popupMenu.setBorder(BorderFactory.createLineBorder(palette.border));
    }

    private static void configureSpinner(JSpinner spinner, Palette palette) {
        spinner.setOpaque(true);
        spinner.setBackground(palette.inputBackground);
        spinner.setForeground(palette.foreground);
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor) {
            JFormattedTextField textField = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
            textField.setOpaque(true);
            textField.setBackground(palette.inputBackground);
            textField.setForeground(palette.foreground);
            textField.setCaretColor(palette.foreground);
            textField.setSelectionColor(palette.selection);
            textField.setSelectedTextColor(palette.selectionForeground);
            textField.setDisabledTextColor(palette.mutedForeground);
        }
    }

    private static void configureSplitPane(JSplitPane splitPane, Palette palette) {
        splitPane.setOpaque(true);
        splitPane.setBackground(palette.background);
        splitPane.setBorder(BorderFactory.createLineBorder(palette.border));
        if (splitPane.getUI() instanceof BasicSplitPaneUI) {
            ((BasicSplitPaneUI) splitPane.getUI()).getDivider().setBackground(palette.border);
        }
    }

    private static void configureSeparator(JSeparator separator, Palette palette) {
        separator.setOpaque(true);
        separator.setForeground(palette.border);
        separator.setBackground(palette.background);
    }

    private static void configureMenuBar(JMenuBar menuBar, Palette palette) {
        menuBar.setUI(new ThemedMenuBarUI(palette));
        menuBar.setOpaque(true);
        menuBar.setBackground(palette.background);
        menuBar.setForeground(palette.foreground);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, palette.border));
    }

    private static void configureToolBar(JToolBar toolBar, Palette palette) {
        toolBar.setOpaque(true);
        toolBar.setBackground(palette.background);
        toolBar.setForeground(palette.foreground);
        toolBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, palette.border));
    }

    private static void configureTabbedPane(JTabbedPane tabbedPane, Palette palette) {
        tabbedPane.setUI(new ThemedTabbedPaneUI(palette));
        tabbedPane.setOpaque(true);
        tabbedPane.setBackground(palette.background);
        tabbedPane.setForeground(palette.foreground);
        int selectedIndex = tabbedPane.getSelectedIndex();
        for (int index = 0; index < tabbedPane.getTabCount(); index++) {
            tabbedPane.setBackgroundAt(index, index == selectedIndex ? palette.surface : palette.background);
            tabbedPane.setForegroundAt(index, palette.foreground);
        }
    }

    private static Color backgroundFor(Component component, Palette palette) {
        if (component instanceof ImagePreviewPanel) {
            return palette.previewBackground;
        }
        if (component instanceof JTextComponent
                || component instanceof JList
                || component instanceof JComboBox
                || component instanceof JSpinner) {
            return palette.inputBackground;
        }
        if (component instanceof JCheckBox || component instanceof JRadioButton || component instanceof JMenuItem) {
            return palette.background;
        }
        if (component instanceof AbstractButton) {
            return palette.buttonBackground;
        }
        if (component instanceof JPanel
                || component instanceof JMenuBar
                || component instanceof JToolBar
                || component instanceof JTabbedPane
                || component instanceof JScrollPane
                || component instanceof JViewport
                || component instanceof JSplitPane
                || component instanceof JScrollBar) {
            return palette.background;
        }
        return palette.surface;
    }

    private static void setOpaqueForTheme(JComponent component) {
        if (component instanceof JPanel
                || component instanceof JToolBar
                || component instanceof JTabbedPane
                || component instanceof JScrollPane
                || component instanceof JViewport
                || component instanceof JTextComponent
                || component instanceof JList
                || component instanceof JComboBox) {
            component.setOpaque(true);
        }
    }

    private static void applyBorderColor(Border border, Color titleColor, Color lineColor) {
        if (border instanceof TitledBorder) {
            TitledBorder titledBorder = (TitledBorder) border;
            titledBorder.setTitleColor(titleColor);
            titledBorder.setBorder(BorderFactory.createLineBorder(lineColor));
        } else if (border instanceof CompoundBorder) {
            CompoundBorder compoundBorder = (CompoundBorder) border;
            applyBorderColor(compoundBorder.getInsideBorder(), titleColor, lineColor);
            applyBorderColor(compoundBorder.getOutsideBorder(), titleColor, lineColor);
        }
    }

    private static final class ThemedButtonUI extends BasicButtonUI {
        private final Palette palette;

        private ThemedButtonUI(Palette palette) {
            this.palette = palette;
        }

        @Override
        public void update(Graphics graphics, JComponent component) {
            paintButtonBackground(graphics, (AbstractButton) component);
            paint(graphics, component);
        }

        private void paintButtonBackground(Graphics graphics, AbstractButton button) {
            ButtonModel model = button.getModel();
            Color background = palette.buttonBackground;
            if (!button.isEnabled()) {
                background = palette.disabledButtonBackground;
            } else if (model.isPressed() || model.isSelected()) {
                background = palette.pressedButtonBackground;
            } else if (model.isRollover() || button.hasFocus()) {
                background = palette.hoverButtonBackground;
            }

            Graphics2D graphics2D = (Graphics2D) graphics.create();
            try {
                graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                graphics2D.setColor(background);
                graphics2D.fillRoundRect(0, 0, button.getWidth(), button.getHeight(), 6, 6);
                graphics2D.setColor(palette.border);
                graphics2D.drawRoundRect(0, 0, button.getWidth() - 1, button.getHeight() - 1, 6, 6);
            } finally {
                graphics2D.dispose();
            }
        }
    }

    private static final class ThemedMenuBarUI extends BasicMenuBarUI {
        private final Palette palette;

        private ThemedMenuBarUI(Palette palette) {
            this.palette = palette;
        }

        @Override
        public void paint(Graphics graphics, JComponent component) {
            graphics.setColor(palette.background);
            graphics.fillRect(0, 0, component.getWidth(), component.getHeight());
        }
    }

    private static final class ThemedMenuItemUI extends BasicMenuItemUI {
        private ThemedMenuItemUI(Palette palette) {
            selectionBackground = palette.hoverButtonBackground;
            selectionForeground = palette.foreground;
            disabledForeground = palette.mutedForeground;
            acceleratorForeground = palette.mutedForeground;
            acceleratorSelectionForeground = palette.foreground;
        }
    }

    private static final class ThemedMenuUI extends BasicMenuUI {
        private ThemedMenuUI(Palette palette) {
            selectionBackground = palette.hoverButtonBackground;
            selectionForeground = palette.foreground;
            disabledForeground = palette.mutedForeground;
            acceleratorForeground = palette.mutedForeground;
            acceleratorSelectionForeground = palette.foreground;
        }
    }

    private static final class ThemedComboBoxUI extends BasicComboBoxUI {
        private final Palette palette;

        private ThemedComboBoxUI(Palette palette) {
            this.palette = palette;
        }

        @Override
        protected JButton createArrowButton() {
            JButton button = new JButton("\u25be");
            configureArrowButton(button);
            return button;
        }

        private void configureArrowButton(JButton button) {
            button.setUI(new ThemedButtonUI(palette));
            button.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, palette.border));
            button.setBackground(palette.buttonBackground);
            button.setForeground(palette.foreground);
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setFocusPainted(false);
            button.setRolloverEnabled(true);
        }

        @Override
        public void paintCurrentValueBackground(Graphics graphics, java.awt.Rectangle bounds, boolean hasFocus) {
            graphics.setColor(hasFocus ? palette.hoverButtonBackground : palette.inputBackground);
            graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected ComboPopup createPopup() {
            return new BasicComboPopup(comboBox) {
                @Override
                protected void configureList() {
                    super.configureList();
                    list.setBackground(palette.inputBackground);
                    list.setForeground(palette.foreground);
                    list.setSelectionBackground(palette.selection);
                    list.setSelectionForeground(palette.selectionForeground);
                    list.setOpaque(true);
                }
            };
        }
    }

    private static final class ThemedTabbedPaneUI extends BasicTabbedPaneUI {
        private final Palette palette;

        private ThemedTabbedPaneUI(Palette palette) {
            this.palette = palette;
        }

        @Override
        protected void paintTabBackground(Graphics graphics,
                                          int tabPlacement,
                                          int tabIndex,
                                          int x,
                                          int y,
                                          int width,
                                          int height,
                                          boolean isSelected) {
            graphics.setColor(isSelected ? palette.surface : palette.background);
            graphics.fillRect(x, y, width, height);
        }

        @Override
        protected void paintContentBorder(Graphics graphics, int tabPlacement, int selectedIndex) {
            graphics.setColor(palette.border);
            graphics.drawRect(0, 0, tabPane.getWidth() - 1, tabPane.getHeight() - 1);
        }

        @Override
        protected void paintFocusIndicator(Graphics graphics,
                                           int tabPlacement,
                                           java.awt.Rectangle[] rectangles,
                                           int tabIndex,
                                           java.awt.Rectangle iconRect,
                                           java.awt.Rectangle textRect,
                                           boolean isSelected) {
            if (isSelected) {
                graphics.setColor(palette.selection);
                java.awt.Rectangle rectangle = rectangles[tabIndex];
                graphics.drawRect(rectangle.x + 2, rectangle.y + 2, rectangle.width - 5, rectangle.height - 5);
            }
        }
    }

    private static final class ThemedComboBoxRenderer extends DefaultListCellRenderer {
        private final Palette palette;
        private final Font font;

        private ThemedComboBoxRenderer(Palette palette, Font font) {
            this.palette = palette;
            this.font = font;
        }

        @Override
        public Component getListCellRendererComponent(JList list,
                                                      Object value,
                                                      int index,
                                                      boolean isSelected,
                                                      boolean cellHasFocus) {
            Component component = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            component.setFont(font);
            component.setBackground(isSelected ? palette.selection : palette.inputBackground);
            component.setForeground(isSelected ? palette.selectionForeground : palette.foreground);
            if (component instanceof JComponent) {
                ((JComponent) component).setOpaque(true);
            }
            return component;
        }
    }

    private static final class Palette {
        private final Color background;
        private final Color surface;
        private final Color inputBackground;
        private final Color previewBackground;
        private final Color buttonBackground;
        private final Color hoverButtonBackground;
        private final Color pressedButtonBackground;
        private final Color disabledButtonBackground;
        private final Color foreground;
        private final Color mutedForeground;
        private final Color selection;
        private final Color selectionForeground;
        private final Color border;

        private Palette(Color background,
                        Color surface,
                        Color inputBackground,
                        Color previewBackground,
                        Color buttonBackground,
                        Color hoverButtonBackground,
                        Color pressedButtonBackground,
                        Color disabledButtonBackground,
                        Color foreground,
                        Color mutedForeground,
                        Color selection,
                        Color selectionForeground,
                        Color border) {
            this.background = background;
            this.surface = surface;
            this.inputBackground = inputBackground;
            this.previewBackground = previewBackground;
            this.buttonBackground = buttonBackground;
            this.hoverButtonBackground = hoverButtonBackground;
            this.pressedButtonBackground = pressedButtonBackground;
            this.disabledButtonBackground = disabledButtonBackground;
            this.foreground = foreground;
            this.mutedForeground = mutedForeground;
            this.selection = selection;
            this.selectionForeground = selectionForeground;
            this.border = border;
        }

        private static Palette from(AppSettings settings) {
            AppearancePalette appearancePalette = settings.getAppearancePalette();
            if (appearancePalette == AppearancePalette.DARK) {
                return new Palette(
                        new Color(24, 26, 29),
                        new Color(32, 35, 39),
                        new Color(18, 20, 23),
                        new Color(16, 17, 19),
                        new Color(42, 46, 52),
                        new Color(54, 60, 68),
                        new Color(37, 68, 112),
                        new Color(35, 38, 43),
                        new Color(235, 237, 240),
                        new Color(160, 166, 174),
                        new Color(52, 82, 130),
                        Color.WHITE,
                        new Color(45, 49, 55));
            }

            if (appearancePalette == AppearancePalette.HIGH_CONTRAST) {
                return new Palette(
                        Color.BLACK,
                        new Color(18, 18, 18),
                        Color.BLACK,
                        Color.BLACK,
                        new Color(32, 32, 32),
                        new Color(48, 48, 48),
                        new Color(0, 95, 180),
                        new Color(24, 24, 24),
                        Color.WHITE,
                        new Color(205, 205, 205),
                        new Color(0, 95, 180),
                        Color.WHITE,
                        new Color(155, 155, 155));
            }

            return new Palette(
                    new Color(245, 245, 245),
                    Color.WHITE,
                    Color.WHITE,
                    new Color(235, 235, 235),
                    new Color(238, 238, 238),
                    new Color(226, 234, 246),
                    new Color(198, 216, 242),
                    new Color(225, 225, 225),
                    new Color(32, 32, 32),
                    new Color(105, 105, 105),
                    new Color(190, 215, 250),
                    Color.BLACK,
                    new Color(190, 190, 190));
        }
    }
}
