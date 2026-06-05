package settings;

import app.ThemedDialogs;
import ocr.PaddleOcrService;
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
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

public class SettingsDialog extends JDialog {
    private final JComboBox<AppearancePalette> appearancePaletteComboBox =
            new JComboBox<AppearancePalette>(AppearancePalette.values());
    private final JComboBox<String> fontFamilyComboBox = new JComboBox<String>(AppSettings.compatibleFontFamilies());
    private final JSpinner appFontSizeSpinner = new JSpinner(new SpinnerNumberModel(13, 10, 32, 1));
    private final JSpinner readingFontSizeSpinner = new JSpinner(new SpinnerNumberModel(24, 12, 72, 1));
    private final JComboBox<OcrEngine> engineComboBox = new JComboBox<OcrEngine>(OcrEngine.values());
    private final JTextField tesseractField = new JTextField(34);
    private final JTextField paddleCommandField = new JTextField(34);
    private final JComboBox<PaddleOcrModel> paddleModelComboBox = new JComboBox<PaddleOcrModel>(PaddleOcrModel.values());
    private final JTextField paddleDeviceField = new JTextField(10);
    private final JTextField paddleConfigField = new JTextField(34);
    private final JComboBox<OcrLanguage> languageComboBox = new JComboBox<OcrLanguage>(OcrLanguage.values());
    private final JComboBox<OcrDirection> directionComboBox = new JComboBox<OcrDirection>(OcrDirection.values());
    private final JComboBox<CaptureScale> captureScaleComboBox = new JComboBox<CaptureScale>(CaptureScale.values());
    private final JTextField horizontalPsmField = new JTextField(6);
    private final JTextField verticalPsmField = new JTextField(6);
    private final JTextField captureDelayField = new JTextField(6);
    private final JTextField imageField = new JTextField(34);
    private final JTextField textField = new JTextField(34);
    private final ShortcutField captureShortcutField = new ShortcutField(14);
    private final ShortcutField globalCaptureShortcutField = new ShortcutField(14);
    private final ShortcutField saveShortcutField = new ShortcutField(14);
    private final ShortcutField saveAsShortcutField = new ShortcutField(14);
    private final ShortcutField deleteShortcutField = new ShortcutField(14);
    private final ShortcutField copyShortcutField = new ShortcutField(14);
    private final ShortcutField copyAllShortcutField = new ShortcutField(14);
    private final ShortcutField undoShortcutField = new ShortcutField(14);
    private final ShortcutField redoShortcutField = new ShortcutField(14);
    private final JCheckBox fullScreenCheckBox = new JCheckBox("Capture full screen instead of selecting a region");
    private final JCheckBox enlargeWholeScreenCheckBox = new JCheckBox("Enlarge the whole screen image before cropping");
    private final JCheckBox sharpTextScalingCheckBox = new JCheckBox("Use sharp text scaling for OCR");
    private final JCheckBox appendCapturesCheckBox = new JCheckBox("Keep previous OCR text and append new captures");
    private final JCheckBox captureHeaderCheckBox = new JCheckBox("Show capture details below the selected line");
    private final JCheckBox autoSaveCheckBox = new JCheckBox("Automatically save text after capture");
    private final JCheckBox autoCopyCheckBox = new JCheckBox("Automatically copy recognized text after capture");
    private final JCheckBox globalCaptureShortcutCheckBox = new JCheckBox("Enable global capture shortcut while this app is running");
    private final TesseractOcrService tesseractService = new TesseractOcrService();
    private final PaddleOcrService paddleService = new PaddleOcrService();
    private boolean accepted;

    public SettingsDialog(Frame owner, AppSettings settings) {
        super(owner, "Settings", true);
        setLayout(new BorderLayout(10, 10));
        alignSpinnerTextLeft(appFontSizeSpinner);
        alignSpinnerTextLeft(readingFontSizeSpinner);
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
        settings.setAppearancePalette((AppearancePalette) appearancePaletteComboBox.getSelectedItem());
        settings.setFontFamily(selectedFontFamily());
        settings.setAppFontSize(spinnerValue(appFontSizeSpinner));
        settings.setReadingFontSize(spinnerValue(readingFontSizeSpinner));
        settings.setOcrEngine((OcrEngine) engineComboBox.getSelectedItem());
        settings.setTesseractCommand(tesseractField.getText());
        settings.setPaddleOcrCommand(paddleCommandField.getText());
        settings.setPaddleOcrModel((PaddleOcrModel) paddleModelComboBox.getSelectedItem());
        settings.setPaddleOcrDevice(paddleDeviceField.getText());
        settings.setPaddleOcrConfigFile(new File(paddleConfigField.getText()));
        settings.setLanguage((OcrLanguage) languageComboBox.getSelectedItem());
        settings.setOcrDirection((OcrDirection) directionComboBox.getSelectedItem());
        settings.setCaptureScale((CaptureScale) captureScaleComboBox.getSelectedItem());
        settings.setHorizontalPageSegmentationMode(horizontalPsmField.getText());
        settings.setVerticalPageSegmentationMode(verticalPsmField.getText());
        settings.setCaptureDelayMillis(captureDelayField.getText());
        settings.setImageOutputFile(new File(imageField.getText()));
        settings.setTextOutputFile(new File(textField.getText()));
        settings.setFullScreenCapture(fullScreenCheckBox.isSelected());
        settings.setEnlargeWholeScreenBeforeCrop(enlargeWholeScreenCheckBox.isSelected());
        settings.setSharpTextScaling(sharpTextScalingCheckBox.isSelected());
        settings.setAppendCaptures(appendCapturesCheckBox.isSelected());
        settings.setAddCaptureHeader(captureHeaderCheckBox.isSelected());
        settings.setAutoSaveAfterCapture(autoSaveCheckBox.isSelected());
        settings.setAutoCopyAfterCapture(autoCopyCheckBox.isSelected());
        settings.setGlobalCaptureShortcutEnabled(globalCaptureShortcutCheckBox.isSelected());
        settings.setCaptureShortcut(ShortcutParser.normalize(captureShortcutField.getText(),
                AppSettings.DEFAULT_CAPTURE_SHORTCUT));
        settings.setGlobalCaptureShortcut(ShortcutParser.normalize(globalCaptureShortcutField.getText(),
                AppSettings.DEFAULT_GLOBAL_CAPTURE_SHORTCUT));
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
        appearancePaletteComboBox.setSelectedItem(settings.getAppearancePalette());
        fontFamilyComboBox.setSelectedItem(settings.getFontFamily());
        appFontSizeSpinner.setValue(Integer.valueOf(settings.getAppFontSize()));
        readingFontSizeSpinner.setValue(Integer.valueOf(settings.getReadingFontSize()));
        engineComboBox.setSelectedItem(settings.getOcrEngine());
        tesseractField.setText(settings.getTesseractCommand());
        paddleCommandField.setText(settings.getPaddleOcrCommand());
        paddleModelComboBox.setSelectedItem(settings.getPaddleOcrModel());
        paddleDeviceField.setText(settings.getPaddleOcrDevice());
        paddleConfigField.setText(settings.getPaddleOcrConfigPath());
        languageComboBox.setSelectedItem(settings.getLanguage());
        directionComboBox.setSelectedItem(settings.getOcrDirection());
        captureScaleComboBox.setSelectedItem(settings.getCaptureScale());
        horizontalPsmField.setText(settings.getHorizontalPageSegmentationMode());
        verticalPsmField.setText(settings.getVerticalPageSegmentationMode());
        captureDelayField.setText(Integer.toString(settings.getCaptureDelayMillis()));
        imageField.setText(settings.getImageOutputFile().getPath());
        textField.setText(settings.getTextOutputFile().getPath());
        fullScreenCheckBox.setSelected(settings.isFullScreenCapture());
        enlargeWholeScreenCheckBox.setSelected(settings.isEnlargeWholeScreenBeforeCrop());
        sharpTextScalingCheckBox.setSelected(settings.isSharpTextScaling());
        appendCapturesCheckBox.setSelected(settings.isAppendCaptures());
        captureHeaderCheckBox.setSelected(settings.isAddCaptureHeader());
        autoSaveCheckBox.setSelected(settings.isAutoSaveAfterCapture());
        autoCopyCheckBox.setSelected(settings.isAutoCopyAfterCapture());
        globalCaptureShortcutCheckBox.setSelected(settings.isGlobalCaptureShortcutEnabled());
        captureShortcutField.setText(settings.getCaptureShortcut());
        globalCaptureShortcutField.setText(settings.getGlobalCaptureShortcut());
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
        tabs.addTab("Appearance", buildAppearancePanel());
        tabs.addTab("OCR", buildOcrPanel());
        tabs.addTab("Files", buildFilesPanel());
        tabs.addTab("Shortcuts", buildShortcutsPanel());
        return tabs;
    }

    private JPanel buildAppearancePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        addRow(panel, 0, "Palette", appearancePaletteComboBox, null);
        addRow(panel, 1, "OCR text font", fontFamilyComboBox, null);
        addRow(panel, 2, "OCR text size", appFontSizeSpinner, null);
        addRow(panel, 3, "Reading text size", readingFontSizeSpinner, null);
        return panel;
    }

    private JPanel buildOcrPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        int row = 0;
        JButton tesseractBrowseButton = browseButton(tesseractField, true);
        configureTesseractPathField(tesseractBrowseButton);

        addRow(panel, row++, "OCR engine", engineComboBox, null);
        if (AppSettings.hidesOcrPathSettings()) {
            addRow(panel, row++, "PaddleOCR model", paddleModelComboBox, null);
            addRow(panel, row++, "PaddleOCR device", paddleDeviceField, null);
        } else {
            addRow(panel, row++, "Tesseract exe", tesseractField, tesseractBrowseButton);
            addRow(panel, row++, "PaddleOCR command", paddleCommandField, browseButton(paddleCommandField, true));
            addRow(panel, row++, "PaddleOCR model", paddleModelComboBox, null);
            addRow(panel, row++, "PaddleOCR device", paddleDeviceField, null);
            addRow(panel, row++, "PaddleX config", paddleConfigField, browseButton(paddleConfigField, true));
        }
        addRow(panel, row++, "Language", languageComboBox, null);
        addRow(panel, row++, "Text direction", directionComboBox, null);
        addRow(panel, row++, "Horizontal PSM", horizontalPsmField, null);
        addRow(panel, row++, "Vertical PSM", verticalPsmField, null);
        addRow(panel, row++, "Capture size", captureScaleComboBox, null);
        addRow(panel, row++, "Capture delay ms", captureDelayField, null);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = row++;
        constraints.gridwidth = 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(8, 4, 4, 4);
        panel.add(fullScreenCheckBox, constraints);

        constraints.gridy = row++;
        constraints.insets = new Insets(4, 4, 4, 4);
        panel.add(enlargeWholeScreenCheckBox, constraints);

        constraints.gridy = row++;
        panel.add(sharpTextScalingCheckBox, constraints);

        JLabel hint = new JLabel(ocrSettingsHint());
        constraints.gridy = row;
        constraints.insets = new Insets(4, 4, 10, 4);
        panel.add(hint, constraints);
        return panel;
    }

    private void configureTesseractPathField(JButton browseButton) {
        if (!AppSettings.hasBundledTesseract()) {
            return;
        }

        tesseractField.setText("Bundled Tesseract OCR");
        tesseractField.setEditable(false);
        tesseractField.setToolTipText(AppSettings.bundledTesseractCommand());
        browseButton.setEnabled(false);
        browseButton.setToolTipText("This app includes Tesseract OCR.");
    }

    private String ocrSettingsHint() {
        if (AppSettings.hidesOcrPathSettings()) {
            if (AppSettings.hasBundledTesseract() && AppSettings.hasBundledPaddleOcr()) {
                return "This edition includes Tesseract OCR and PaddleOCR, and hides OCR executable path settings.";
            }
            if (AppSettings.hasBundledTesseract()) {
                return "This edition includes Tesseract OCR and hides OCR executable path settings.";
            }
            return "This edition uses default OCR commands and hides OCR executable path settings.";
        }
        return "PaddleOCR uses PP-OCRv5 by default. Use PaddleX config for custom local PaddleOCR model paths.";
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
        addRow(panel, 1, "Global capture", globalCaptureShortcutField, null);
        addRow(panel, 2, "Save text", saveShortcutField, null);
        addRow(panel, 3, "Save as", saveAsShortcutField, null);
        addRow(panel, 4, "Delete line", deleteShortcutField, null);
        addRow(panel, 5, "Copy line", copyShortcutField, null);
        addRow(panel, 6, "Copy all text", copyAllShortcutField, null);
        addRow(panel, 7, "Undo", undoShortcutField, null);
        addRow(panel, 8, "Redo", redoShortcutField, null);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = 9;
        constraints.gridwidth = 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(8, 4, 4, 4);
        panel.add(globalCaptureShortcutCheckBox, constraints);

        constraints.gridy = 10;
        constraints.insets = new Insets(4, 4, 4, 4);
        panel.add(new JLabel("Click a shortcut field, then press the key combination. Esc keeps the current value."), constraints);

        constraints.gridy = 11;
        panel.add(new JLabel("Global shortcut is Windows-only and works while this app is running."), constraints);
        return panel;
    }

    private JPanel buildButtons() {
        JPanel panel = new JPanel();
        JButton testButton = new JButton("Test OCR Engine");
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");

        testButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                testSelectedOcrEngine();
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
                && validateShortcut("Global capture", globalCaptureShortcutField.getText())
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

        ThemedDialogs.showMessage(this,
                currentAppearanceSettings(),
                label + " shortcut is invalid. Use a value like Ctrl+S, Ctrl+Shift+C, Alt+F8, or Delete.",
                "Shortcut Error",
                JOptionPane.ERROR_MESSAGE);
        return false;
    }

    private int spinnerValue(JSpinner spinner) {
        Object value = spinner.getValue();
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return 13;
    }

    private String selectedFontFamily() {
        Object item = fontFamilyComboBox.getSelectedItem();
        return item == null ? "" : item.toString();
    }

    private AppSettings currentAppearanceSettings() {
        AppSettings settings = new AppSettings();
        settings.setAppearancePalette((AppearancePalette) appearancePaletteComboBox.getSelectedItem());
        settings.setFontFamily(selectedFontFamily());
        settings.setAppFontSize(spinnerValue(appFontSizeSpinner));
        settings.setReadingFontSize(spinnerValue(readingFontSizeSpinner));
        return settings;
    }

    private void alignSpinnerTextLeft(JSpinner spinner) {
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor) {
            JTextField textField = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
            textField.setHorizontalAlignment(JTextField.LEFT);
        }
    }

    private void testSelectedOcrEngine() {
        try {
            AppSettings settings = getSettings();
            if (settings.getOcrEngine() == OcrEngine.PADDLE_OCR) {
                ThemedDialogs.showMessage(this,
                        currentAppearanceSettings(),
                        paddleService.test(settings),
                        "PaddleOCR Test",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                String languages = tesseractService.listLanguages(settings);
                ThemedDialogs.showMessage(this,
                        currentAppearanceSettings(),
                        languages,
                        "Installed Languages",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception exception) {
            ThemedDialogs.showMessage(this,
                    currentAppearanceSettings(),
                    exception.getMessage(),
                    "OCR Engine Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
