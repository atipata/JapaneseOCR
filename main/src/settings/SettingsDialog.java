package settings;

import ocr.TesseractOcrService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

public class SettingsDialog extends JDialog {
    private final JTextField tesseractField = new JTextField(34);
    private final JComboBox<OcrLanguage> languageComboBox = new JComboBox<OcrLanguage>(OcrLanguage.values());
    private final JComboBox<OcrDirection> directionComboBox = new JComboBox<OcrDirection>(OcrDirection.values());
    private final JComboBox<CaptureScale> captureScaleComboBox = new JComboBox<CaptureScale>(CaptureScale.values());
    private final JTextField horizontalPsmField = new JTextField(6);
    private final JTextField verticalPsmField = new JTextField(6);
    private final JTextField captureDelayField = new JTextField(6);
    private final JTextField imageField = new JTextField(34);
    private final JTextField textField = new JTextField(34);
    private final JTextField captureShortcutField = new JTextField(14);
    private final JTextField saveShortcutField = new JTextField(14);
    private final JTextField saveAsShortcutField = new JTextField(14);
    private final JTextField deleteShortcutField = new JTextField(14);
    private final JTextField copyShortcutField = new JTextField(14);
    private final JTextField copyAllShortcutField = new JTextField(14);
    private final JTextField undoShortcutField = new JTextField(14);
    private final JTextField redoShortcutField = new JTextField(14);
    private final JCheckBox fullScreenCheckBox = new JCheckBox("Capture full screen instead of selecting a region");
    private final JCheckBox appendCapturesCheckBox = new JCheckBox("Keep previous OCR text and append new captures");
    private final JCheckBox captureHeaderCheckBox = new JCheckBox("Show capture details below the selected line");
    private final JCheckBox autoSaveCheckBox = new JCheckBox("Automatically save text after capture");
    private final JCheckBox autoCopyCheckBox = new JCheckBox("Automatically copy recognized text after capture");
    private final TesseractOcrService tesseractService = new TesseractOcrService();
    private boolean accepted;

    public SettingsDialog(Frame owner, AppSettings settings) {
        super(owner, "Settings", true);
        setLayout(new BorderLayout(10, 10));
        fillFields(settings);
        add(buildTabs(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isAccepted() {
        return accepted;
    }

    public AppSettings getSettings() {
        AppSettings settings = new AppSettings();
        settings.setTesseractCommand(tesseractField.getText());
        settings.setLanguage((OcrLanguage) languageComboBox.getSelectedItem());
        settings.setOcrDirection((OcrDirection) directionComboBox.getSelectedItem());
        settings.setCaptureScale((CaptureScale) captureScaleComboBox.getSelectedItem());
        settings.setHorizontalPageSegmentationMode(horizontalPsmField.getText());
        settings.setVerticalPageSegmentationMode(verticalPsmField.getText());
        settings.setCaptureDelayMillis(captureDelayField.getText());
        settings.setImageOutputFile(new File(imageField.getText()));
        settings.setTextOutputFile(new File(textField.getText()));
        settings.setFullScreenCapture(fullScreenCheckBox.isSelected());
        settings.setAppendCaptures(appendCapturesCheckBox.isSelected());
        settings.setAddCaptureHeader(captureHeaderCheckBox.isSelected());
        settings.setAutoSaveAfterCapture(autoSaveCheckBox.isSelected());
        settings.setAutoCopyAfterCapture(autoCopyCheckBox.isSelected());
        settings.setCaptureShortcut(ShortcutParser.normalize(captureShortcutField.getText(), "Ctrl+S"));
        settings.setSaveShortcut(ShortcutParser.normalize(saveShortcutField.getText(), "Ctrl+Enter"));
        settings.setSaveAsShortcut(ShortcutParser.normalize(saveAsShortcutField.getText(), "Ctrl+Shift+S"));
        settings.setDeleteLineShortcut(ShortcutParser.normalize(deleteShortcutField.getText(), "Delete"));
        settings.setCopyLineShortcut(ShortcutParser.normalize(copyShortcutField.getText(), "Ctrl+Shift+C"));
        settings.setCopyAllShortcut(ShortcutParser.normalize(copyAllShortcutField.getText(), "Ctrl+Alt+C"));
        settings.setUndoShortcut(ShortcutParser.normalize(undoShortcutField.getText(), "Ctrl+Z"));
        settings.setRedoShortcut(ShortcutParser.normalize(redoShortcutField.getText(), "Ctrl+Y"));
        return settings;
    }

    private void fillFields(AppSettings settings) {
        tesseractField.setText(settings.getTesseractCommand());
        languageComboBox.setSelectedItem(settings.getLanguage());
        directionComboBox.setSelectedItem(settings.getOcrDirection());
        captureScaleComboBox.setSelectedItem(settings.getCaptureScale());
        horizontalPsmField.setText(settings.getHorizontalPageSegmentationMode());
        verticalPsmField.setText(settings.getVerticalPageSegmentationMode());
        captureDelayField.setText(Integer.toString(settings.getCaptureDelayMillis()));
        imageField.setText(settings.getImageOutputFile().getPath());
        textField.setText(settings.getTextOutputFile().getPath());
        fullScreenCheckBox.setSelected(settings.isFullScreenCapture());
        appendCapturesCheckBox.setSelected(settings.isAppendCaptures());
        captureHeaderCheckBox.setSelected(settings.isAddCaptureHeader());
        autoSaveCheckBox.setSelected(settings.isAutoSaveAfterCapture());
        autoCopyCheckBox.setSelected(settings.isAutoCopyAfterCapture());
        captureShortcutField.setText(settings.getCaptureShortcut());
        saveShortcutField.setText(settings.getSaveShortcut());
        saveAsShortcutField.setText(settings.getSaveAsShortcut());
        deleteShortcutField.setText(settings.getDeleteLineShortcut());
        copyShortcutField.setText(settings.getCopyLineShortcut());
        copyAllShortcutField.setText(settings.getCopyAllShortcut());
        undoShortcutField.setText(settings.getUndoShortcut());
        redoShortcutField.setText(settings.getRedoShortcut());
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("OCR", buildOcrPanel());
        tabs.addTab("Files", buildFilesPanel());
        tabs.addTab("Shortcuts", buildShortcutsPanel());
        return tabs;
    }

    private JPanel buildOcrPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));

        addRow(panel, 0, "Tesseract exe", tesseractField, browseButton(tesseractField, true));
        addRow(panel, 1, "Language", languageComboBox, null);
        addRow(panel, 2, "Text direction", directionComboBox, null);
        addRow(panel, 3, "Horizontal PSM", horizontalPsmField, null);
        addRow(panel, 4, "Vertical PSM", verticalPsmField, null);
        addRow(panel, 5, "Capture size", captureScaleComboBox, null);
        addRow(panel, 6, "Capture delay ms", captureDelayField, null);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = 7;
        constraints.gridwidth = 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(8, 4, 4, 4);
        panel.add(fullScreenCheckBox, constraints);

        JLabel hint = new JLabel("Auto detect compares horizontal Japanese with vertical Japanese and displays vertical OCR as horizontal text.");
        constraints.gridy = 8;
        constraints.insets = new Insets(4, 4, 10, 4);
        panel.add(hint, constraints);
        return panel;
    }

    private JPanel buildFilesPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        addRow(panel, 0, "Screenshot file", imageField, browseButton(imageField, false));
        addRow(panel, 1, "Text file", textField, browseButton(textField, false));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = 2;
        constraints.gridwidth = 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(8, 4, 4, 4);
        panel.add(appendCapturesCheckBox, constraints);

        constraints.gridy = 3;
        panel.add(captureHeaderCheckBox, constraints);

        constraints.gridy = 4;
        panel.add(autoSaveCheckBox, constraints);

        constraints.gridy = 5;
        panel.add(autoCopyCheckBox, constraints);
        return panel;
    }

    private JPanel buildShortcutsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        addRow(panel, 0, "Capture OCR", captureShortcutField, null);
        addRow(panel, 1, "Save text", saveShortcutField, null);
        addRow(panel, 2, "Save as", saveAsShortcutField, null);
        addRow(panel, 3, "Delete line", deleteShortcutField, null);
        addRow(panel, 4, "Copy line", copyShortcutField, null);
        addRow(panel, 5, "Copy all text", copyAllShortcutField, null);
        addRow(panel, 6, "Undo", undoShortcutField, null);
        addRow(panel, 7, "Redo", redoShortcutField, null);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = 8;
        constraints.gridwidth = 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(8, 4, 4, 4);
        panel.add(new JLabel("Examples: Ctrl+S, Ctrl+Shift+C, Alt+F8, Delete"), constraints);
        return panel;
    }

    private JPanel buildButtons() {
        JPanel panel = new JPanel();
        JButton testButton = new JButton("Test Tesseract");
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");

        testButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                testTesseract();
            }
        });
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (validateShortcuts()) {
                    accepted = true;
                    dispose();
                }
            }
        });
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                dispose();
            }
        });

        panel.add(testButton);
        panel.add(okButton);
        panel.add(cancelButton);
        return panel;
    }

    private void addRow(JPanel panel, int row, String labelText, java.awt.Component field, JButton button) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(4, 4, 4, 8);
        panel.add(new JLabel(labelText), constraints);

        constraints.gridx = 1;
        constraints.weightx = 1.0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(4, 4, 4, 4);
        panel.add(field, constraints);

        if (button != null) {
            constraints.gridx = 2;
            constraints.weightx = 0.0;
            constraints.fill = GridBagConstraints.NONE;
            panel.add(button, constraints);
        }
    }

    private JButton browseButton(final JTextField targetField, final boolean openExistingFile) {
        JButton button = new JButton("Browse");
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                JFileChooser chooser = new JFileChooser();
                chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
                File current = new File(targetField.getText());
                File parent = current.getAbsoluteFile().getParentFile();
                if (parent != null && parent.isDirectory()) {
                    chooser.setCurrentDirectory(parent);
                }
                int result = openExistingFile
                        ? chooser.showOpenDialog(SettingsDialog.this)
                        : chooser.showSaveDialog(SettingsDialog.this);
                if (result == JFileChooser.APPROVE_OPTION) {
                    targetField.setText(chooser.getSelectedFile().getPath());
                }
            }
        });
        return button;
    }

    private boolean validateShortcuts() {
        return validateShortcut("Capture OCR", captureShortcutField.getText())
                && validateShortcut("Save text", saveShortcutField.getText())
                && validateShortcut("Save as", saveAsShortcutField.getText())
                && validateShortcut("Delete line", deleteShortcutField.getText())
                && validateShortcut("Copy line", copyShortcutField.getText())
                && validateShortcut("Copy all text", copyAllShortcutField.getText())
                && validateShortcut("Undo", undoShortcutField.getText())
                && validateShortcut("Redo", redoShortcutField.getText());
    }

    private boolean validateShortcut(String label, String value) {
        KeyStroke keyStroke = ShortcutParser.parse(value);
        if (keyStroke != null) {
            return true;
        }

        JOptionPane.showMessageDialog(this,
                label + " shortcut is invalid. Use a value like Ctrl+S, Ctrl+Shift+C, Alt+F8, or Delete.",
                "Shortcut Error",
                JOptionPane.ERROR_MESSAGE);
        return false;
    }

    private void testTesseract() {
        try {
            String languages = tesseractService.listLanguages(getSettings());
            JOptionPane.showMessageDialog(this, languages, "Installed Languages", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Tesseract Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
