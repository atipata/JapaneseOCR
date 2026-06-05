package app;

import capture.ScreenCaptureService;
import model.OcrLine;
import model.OcrResult;
import ocr.FuriganaService;
import ocr.OcrReadResult;
import ocr.PaddleOcrService;
import ocr.TesseractOcrService;
import settings.AppSettings;
import settings.OcrEngine;
import settings.SettingsDialog;
import settings.SettingsStore;
import settings.ShortcutParser;
import util.FileUtil;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.undo.CannotRedoException;
import javax.swing.undo.CannotUndoException;
import javax.swing.undo.UndoManager;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class OcrAppFrame extends JFrame {
    private final AppSettings settings;
    private final ScreenCaptureService screenCaptureService = new ScreenCaptureService();
    private final TesseractOcrService tesseractOcrService = new TesseractOcrService();
    private final PaddleOcrService paddleOcrService = new PaddleOcrService();
    private final FuriganaService furiganaService = new FuriganaService();
    private final GlobalHotkeyService globalHotkeyService = new GlobalHotkeyService();
    private final DefaultListModel<OcrLine> lineModel = new DefaultListModel<OcrLine>();
    private final JList<OcrLine> lineList = new JList<OcrLine>(lineModel);
    private final JTextArea textArea = new JTextArea();
    private final JTextPane selectedLineArea = new JTextPane();
    private final JTextPane furiganaArea = new JTextPane();
    private final ImagePreviewPanel imagePreviewPanel = new ImagePreviewPanel();
    private final JLabel captureDetailsLabel = new JLabel("No capture yet.");
    private final JLabel statusLabel = new JLabel("Ready. Press Ctrl+F to capture Japanese text.");
    private final JLabel ocrTimingLabel = new JLabel("OCR: --");
    private final JTabbedPane tabs = new JTabbedPane();
    private final List<KeyStroke> registeredShortcuts = new ArrayList<KeyStroke>();
    private final UndoManager undoManager = new UndoManager();
    private boolean updatingText;
    private SwingWorker<OcrResult, Void> activeWorker;

    private final Action captureAction = new AbstractAction("Capture OCR") {
        @Override
        public void actionPerformed(ActionEvent event) {
            startCapture();
        }
    };

    private final Action saveAction = new AbstractAction("Save Text") {
        @Override
        public void actionPerformed(ActionEvent event) {
            saveText(settings.getTextOutputFile());
        }
    };

    private final Action saveAsAction = new AbstractAction("Save As") {
        @Override
        public void actionPerformed(ActionEvent event) {
            saveTextAs();
        }
    };

    private final Action deleteLineAction = new AbstractAction("Delete Line") {
        @Override
        public void actionPerformed(ActionEvent event) {
            deleteSelectedLine();
        }
    };

    private final Action copyLineAction = new AbstractAction("Copy Line") {
        @Override
        public void actionPerformed(ActionEvent event) {
            copySelectedLine();
        }
    };

    private final Action copyAllAction = new AbstractAction("Copy All Text") {
        @Override
        public void actionPerformed(ActionEvent event) {
            copyAllText();
        }
    };

    private final Action clearAction = new AbstractAction("Clear") {
        @Override
        public void actionPerformed(ActionEvent event) {
            clearText();
        }
    };

    private final Action undoAction = new AbstractAction("Undo") {
        @Override
        public void actionPerformed(ActionEvent event) {
            undoText();
        }
    };

    private final Action redoAction = new AbstractAction("Redo") {
        @Override
        public void actionPerformed(ActionEvent event) {
            redoText();
        }
    };

    private final Action settingsAction = new AbstractAction("Settings") {
        @Override
        public void actionPerformed(ActionEvent event) {
            openSettings();
        }
    };

    private final Action showTextAction = new AbstractAction("Text View") {
        @Override
        public void actionPerformed(ActionEvent event) {
            tabs.setSelectedIndex(0);
        }
    };

    private final Action showPreviewAction = new AbstractAction("Screenshot View") {
        @Override
        public void actionPerformed(ActionEvent event) {
            tabs.setSelectedIndex(1);
        }
    };

    public OcrAppFrame(AppSettings settings) {
        this.settings = settings;
        setTitle("Japanese OCR Capture");
        ApplicationIcon.apply(this);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(840, 560));
        setSize(1000, 680);

        configureActions();
        buildWindow();
        applyAppearance();
        installWindowLifecycle();
        installShortcuts();
        restartGlobalHotkeyService();
        refreshLineModel();
        setStatus("Ready. Press " + settings.getCaptureShortcut() + " to capture Japanese text.");
    }

    private void configureActions() {
        captureAction.putValue(Action.SHORT_DESCRIPTION, "Hide this window, select a screen region, and run " + settings.getOcrEngine() + " OCR");
        captureAction.putValue(Action.ACCELERATOR_KEY, ShortcutParser.parse(settings.getCaptureShortcut()));
        saveAction.putValue(Action.ACCELERATOR_KEY, ShortcutParser.parse(settings.getSaveShortcut()));
        saveAsAction.putValue(Action.ACCELERATOR_KEY, ShortcutParser.parse(settings.getSaveAsShortcut()));
        deleteLineAction.putValue(Action.ACCELERATOR_KEY, ShortcutParser.parse(settings.getDeleteLineShortcut()));
        copyLineAction.putValue(Action.ACCELERATOR_KEY, ShortcutParser.parse(settings.getCopyLineShortcut()));
        copyAllAction.putValue(Action.ACCELERATOR_KEY, ShortcutParser.parse(settings.getCopyAllShortcut()));
        undoAction.putValue(Action.ACCELERATOR_KEY, ShortcutParser.parse(settings.getUndoShortcut()));
        redoAction.putValue(Action.ACCELERATOR_KEY, ShortcutParser.parse(settings.getRedoShortcut()));
    }

    private void applyAppearance() {
        AppearanceManager.applyToWindow(this, settings);
        Font ocrTextFont = new Font(settings.getFontFamily(), Font.PLAIN, settings.getAppFontSize());
        Font readingFont = new Font(settings.getFontFamily(), Font.PLAIN, settings.getReadingFontSize());
        lineList.setFont(ocrTextFont);
        textArea.setFont(ocrTextFont);
        selectedLineArea.setFont(readingFont);
        furiganaArea.setFont(readingFont);
        centerText(selectedLineArea);
        centerText(furiganaArea);
        WindowsTitleBar.apply(this, settings);
    }

    private void buildWindow() {
        setJMenuBar(buildMenuBar());
        add(buildToolBar(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private void installWindowLifecycle() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent event) {
                WindowsTitleBar.apply(OcrAppFrame.this, settings);
            }

            @Override
            public void windowClosing(WindowEvent event) {
                globalHotkeyService.stop();
            }

            @Override
            public void windowClosed(WindowEvent event) {
                globalHotkeyService.stop();
            }
        });
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.add(new JMenuItem(captureAction));
        fileMenu.addSeparator();
        fileMenu.add(new JMenuItem(saveAction));
        fileMenu.add(new JMenuItem(saveAsAction));
        fileMenu.addSeparator();
        fileMenu.add(new JMenuItem(new AbstractAction("Exit") {
            @Override
            public void actionPerformed(ActionEvent event) {
                dispose();
            }
        }));

        JMenu editMenu = new JMenu("Edit");
        editMenu.add(new JMenuItem(undoAction));
        editMenu.add(new JMenuItem(redoAction));
        editMenu.addSeparator();
        editMenu.add(new JMenuItem(copyLineAction));
        editMenu.add(new JMenuItem(copyAllAction));
        editMenu.add(new JMenuItem(deleteLineAction));
        editMenu.add(new JMenuItem(clearAction));

        JMenu viewMenu = new JMenu("View");
        viewMenu.add(new JMenuItem(showTextAction));
        viewMenu.add(new JMenuItem(showPreviewAction));

        JMenu toolsMenu = new JMenu("Tools");
        toolsMenu.add(new JMenuItem(settingsAction));

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);
        menuBar.add(toolsMenu);
        return menuBar;
    }

    private JToolBar buildToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.add(new JButton(captureAction));
        toolBar.addSeparator();
        toolBar.add(new JButton(saveAction));
        toolBar.add(new JButton(undoAction));
        toolBar.add(new JButton(redoAction));
        toolBar.add(new JButton(deleteLineAction));
        toolBar.add(new JButton(copyLineAction));
        toolBar.add(new JButton(copyAllAction));
        toolBar.addSeparator();
        toolBar.add(new JButton(settingsAction));
        return toolBar;
    }

    private JTabbedPane buildTabs() {
        tabs.addTab("Text", buildTextPanel());
        tabs.addTab("Screenshot", imagePreviewPanel);
        return tabs;
    }

    private JSplitPane buildTextPanel() {
        lineList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lineList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent event) {
                if (!event.getValueIsAdjusting()) {
                    updateSelectedLineText();
                }
            }
        });
        lineList.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                int index = lineList.locationToIndex(event.getPoint());
                if (index >= 0 && lineList.getCellBounds(index, index).contains(event.getPoint())) {
                    lineList.setSelectedIndex(index);
                }
            }
        });

        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.getDocument().addUndoableEditListener(undoManager);
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                textChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                textChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                textChanged();
            }
        });

        selectedLineArea.setEditable(false);
        selectedLineArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 24));
        selectedLineArea.setBorder(BorderFactory.createTitledBorder("Selected line"));
        furiganaArea.setEditable(false);
        furiganaArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 24));
        furiganaArea.setBorder(BorderFactory.createTitledBorder("Hiragana / kanji reading"));
        centerText(selectedLineArea);
        centerText(furiganaArea);
        captureDetailsLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JPanel bottomPanel = new JPanel(new BorderLayout(4, 4));
        JPanel readingPanel = new JPanel(new BorderLayout(4, 4));
        readingPanel.add(new JScrollPane(selectedLineArea), BorderLayout.CENTER);
        readingPanel.add(new JScrollPane(furiganaArea), BorderLayout.SOUTH);
        bottomPanel.add(readingPanel, BorderLayout.CENTER);
        bottomPanel.add(captureDetailsLabel, BorderLayout.SOUTH);

        JPanel textPanel = new JPanel(new BorderLayout(6, 6));
        textPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        textPanel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        textPanel.add(bottomPanel, BorderLayout.SOUTH);

        JScrollPane lineScrollPane = new JScrollPane(lineList);
        lineScrollPane.setBorder(BorderFactory.createTitledBorder("Lines"));
        lineScrollPane.setPreferredSize(new Dimension(190, 400));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, lineScrollPane, textPanel);
        splitPane.setResizeWeight(0.16);
        splitPane.setDividerLocation(190);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        return splitPane;
    }

    private JPanel buildStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        panel.add(statusLabel, BorderLayout.CENTER);
        panel.add(ocrTimingLabel, BorderLayout.EAST);
        return panel;
    }

    private void installShortcuts() {
        javax.swing.InputMap inputMap = getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        javax.swing.InputMap textInputMap = textArea.getInputMap(javax.swing.JComponent.WHEN_FOCUSED);
        for (KeyStroke keyStroke : registeredShortcuts) {
            inputMap.remove(keyStroke);
            textInputMap.remove(keyStroke);
        }
        registeredShortcuts.clear();

        registerShortcut("captureOcr", settings.getCaptureShortcut(), captureAction);
        registerShortcut("saveText", settings.getSaveShortcut(), saveAction);
        registerShortcut("saveTextAs", settings.getSaveAsShortcut(), saveAsAction);
        registerShortcut("deleteLine", settings.getDeleteLineShortcut(), deleteLineAction);
        registerShortcut("copyLine", settings.getCopyLineShortcut(), copyLineAction);
        registerShortcut("copyAllText", settings.getCopyAllShortcut(), copyAllAction);
        registerShortcut("undoText", settings.getUndoShortcut(), undoAction);
        registerShortcut("redoText", settings.getRedoShortcut(), redoAction);
    }

    private void registerShortcut(String name, String shortcutText, Action action) {
        KeyStroke keyStroke = ShortcutParser.parse(shortcutText);
        if (keyStroke == null) {
            return;
        }

        getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).put(keyStroke, name);
        getRootPane().getActionMap().put(name, action);
        textArea.getInputMap(javax.swing.JComponent.WHEN_FOCUSED).put(keyStroke, name);
        textArea.getActionMap().put(name, action);
        registeredShortcuts.add(keyStroke);
    }

    private void startCapture() {
        if (activeWorker != null && !activeWorker.isDone()) {
            setStatus("OCR is already running.");
            return;
        }

        final AppSettings captureSettings = settings.copy();
        setBusy(true);
        setOcrTimingText("OCR: running...");
        setStatus(captureSettings.isFullScreenCapture() ? "Capturing full screen..." : "Select a region with Japanese text.");
        setVisible(false);

        activeWorker = new SwingWorker<OcrResult, Void>() {
            @Override
            protected OcrResult doInBackground() throws Exception {
                Thread.sleep(captureSettings.getCaptureDelayMillis());
                BufferedImage capture = screenCaptureService.capture(captureSettings);
                if (capture == null) {
                    return null;
                }

                File imageFile = captureSettings.getImageOutputFile();
                FileUtil.ensureParentDirectory(imageFile);
                ImageIO.write(capture, "png", imageFile);

                long ocrStartNanos = System.nanoTime();
                OcrReadResult ocrText = readText(imageFile, captureSettings);
                long ocrElapsedMillis = elapsedMillisSince(ocrStartNanos);
                return new OcrResult(ocrText.getText(), imageFile, resultLabel(captureSettings, ocrText), ocrElapsedMillis);
            }

            @Override
            protected void done() {
                setVisible(true);
                setState(JFrame.NORMAL);
                toFront();
                requestFocus();
                setBusy(false);

                try {
                    OcrResult result = get();
                    if (result == null) {
                        setOcrTimingText("OCR: --");
                        setStatus("Capture canceled.");
                        return;
                    }
                    showResult(result);
                    setOcrTiming(result.getOcrElapsedMillis());
                    if (settings.isAutoSaveAfterCapture()) {
                        FileUtil.writeUtf8(settings.getTextOutputFile(), textArea.getText());
                    }
                    if (settings.isAutoCopyAfterCapture()) {
                        copyToClipboard(result.getText());
                    }
                    setStatus("OCR complete (" + result.getDirectionLabel() + ", " + result.getOcrElapsedMillis() + " ms)."
                            + (settings.isAutoSaveAfterCapture() ? " Text saved to " + settings.getTextOutputFile().getAbsolutePath() : ""));
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    setOcrTimingText("OCR: interrupted");
                    showError("OCR was interrupted.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause() == null ? exception : exception.getCause();
                    setOcrTimingText("OCR: failed");
                    showError(cause.getMessage());
                } catch (Exception exception) {
                    setOcrTimingText("OCR: failed");
                    showError(exception.getMessage());
                }
            }
        };
        activeWorker.execute();
    }

    private OcrReadResult readText(File imageFile, AppSettings captureSettings) throws Exception {
        if (captureSettings.getOcrEngine() == OcrEngine.PADDLE_OCR) {
            return paddleOcrService.readText(imageFile, captureSettings);
        }
        return tesseractOcrService.readText(imageFile, captureSettings);
    }

    private String resultLabel(AppSettings captureSettings, OcrReadResult result) {
        return captureSettings.getOcrEngine() + " / " + result.getDirectionLabel();
    }

    private long elapsedMillisSince(long startNanos) {
        return Math.max(0L, (System.nanoTime() - startNanos) / 1000000L);
    }

    private void startCaptureFromGlobalHotkey() {
        if (!settings.isGlobalCaptureShortcutEnabled()) {
            return;
        }
        startCapture();
    }

    private void restartGlobalHotkeyService() {
        globalHotkeyService.restart(settings, new Runnable() {
            @Override
            public void run() {
                startCaptureFromGlobalHotkey();
            }
        }, new GlobalHotkeyService.StatusSink() {
            @Override
            public void status(String message) {
                setStatus(message);
            }
        });
    }

    private void showResult(OcrResult result) throws Exception {
        if (settings.isAppendCaptures() && !textArea.getText().trim().isEmpty()) {
            appendText(result);
        } else {
            setText(result.getText());
        }
        setCaptureDetails(result.getCaptureInfo());
        imagePreviewPanel.setImage(result.getImageFile());
        tabs.setSelectedIndex(0);
    }

    private void appendText(OcrResult result) {
        StringBuilder builder = new StringBuilder(textArea.getText());
        if (builder.length() > 0 && !builder.toString().endsWith(System.lineSeparator())) {
            builder.append(System.lineSeparator());
        }
        builder.append(System.lineSeparator()).append(result.getText());
        setText(builder.toString());
        textArea.setCaretPosition(textArea.getDocument().getLength());
    }

    private void setCaptureDetails(String captureInfo) {
        if (settings.isAddCaptureHeader()) {
            captureDetailsLabel.setText("Last capture: " + captureInfo);
        } else {
            captureDetailsLabel.setText(" ");
        }
    }

    private void saveText(File file) {
        try {
            FileUtil.writeUtf8(file, textArea.getText());
            setStatus("Saved text to " + file.getAbsolutePath());
        } catch (Exception exception) {
            showError(exception.getMessage());
        }
    }

    private void saveTextAs() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(settings.getTextOutputFile());
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            settings.setTextOutputFile(chooser.getSelectedFile());
            saveSettingsQuietly();
            saveText(settings.getTextOutputFile());
        }
    }

    private void deleteSelectedLine() {
        int selectedIndex = lineList.getSelectedIndex();
        if (selectedIndex < 0) {
            setStatus("Select a line to delete.");
            return;
        }

        List<String> lines = new ArrayList<String>();
        for (int index = 0; index < lineModel.size(); index++) {
            if (index != selectedIndex) {
                lines.add(lineModel.get(index).getText());
            }
        }
        setText(joinLines(lines));
        if (lineModel.size() > 0) {
            lineList.setSelectedIndex(Math.min(selectedIndex, lineModel.size() - 1));
        }
        setStatus("Deleted selected line. Use Save Text to update the text file.");
    }

    private void copySelectedLine() {
        OcrLine line = lineList.getSelectedValue();
        if (line == null) {
            setStatus("Select a line to copy.");
            return;
        }

        copyToClipboard(line.getText());
        setStatus("Copied selected line.");
    }

    private void copyAllText() {
        copyToClipboard(textArea.getText());
        setStatus("Copied all text.");
    }

    private void copyToClipboard(String text) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text == null ? "" : text), null);
    }

    private void clearText() {
        if (textArea.getText().trim().isEmpty()) {
            return;
        }

        int result = ThemedDialogs.showConfirm(this, settings, "Clear all recognized text?", "Clear Text", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            setText("");
            setStatus("Cleared text.");
        }
    }

    private void undoText() {
        try {
            if (undoManager.canUndo()) {
                undoManager.undo();
                setStatus("Undo.");
            }
        } catch (CannotUndoException exception) {
            setStatus("Nothing to undo.");
        }
    }

    private void redoText() {
        try {
            if (undoManager.canRedo()) {
                undoManager.redo();
                setStatus("Redo.");
            }
        } catch (CannotRedoException exception) {
            setStatus("Nothing to redo.");
        }
    }

    private void openSettings() {
        SettingsDialog dialog = new SettingsDialog(this, settings.copy());
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent event) {
                WindowsTitleBar.apply(dialog, settings);
            }
        });
        AppearanceManager.applyToWindow(dialog, settings);
        dialog.setVisible(true);
        if (!dialog.isAccepted()) {
            return;
        }

        settings.apply(dialog.getSettings());
        try {
            SettingsStore.save(settings);
            configureActions();
            installShortcuts();
            restartGlobalHotkeyService();
            applyAppearance();
            setCaptureDetails(captureDetailsLabel.getText().startsWith("Last capture: ")
                    ? captureDetailsLabel.getText().substring("Last capture: ".length())
                    : "");
            setStatus("Settings saved.");
        } catch (Exception exception) {
            showError(exception.getMessage());
        }
    }

    private void saveSettingsQuietly() {
        try {
            SettingsStore.save(settings);
        } catch (Exception ignored) {
            // Saving the text is more important than persisting the file chooser path.
        }
    }

    private void setText(String text) {
        updatingText = true;
        try {
            textArea.setText(text == null ? "" : text);
            textArea.setCaretPosition(0);
        } finally {
            updatingText = false;
        }
        refreshLineModel();
    }

    private void textChanged() {
        if (!updatingText) {
            refreshLineModel();
        }
    }

    private void refreshLineModel() {
        int selectedIndex = lineList.getSelectedIndex();
        lineModel.clear();
        List<OcrLine> lines = OcrResult.toLines(textArea.getText());
        for (OcrLine line : lines) {
            lineModel.addElement(line);
        }
        if (lineModel.size() > 0) {
            lineList.setSelectedIndex(Math.min(Math.max(selectedIndex, 0), lineModel.size() - 1));
        } else {
            selectedLineArea.setText("");
            furiganaArea.setText("");
        }
    }

    private void updateSelectedLineText() {
        OcrLine selectedLine = lineList.getSelectedValue();
        String lineText = selectedLine == null ? "" : selectedLine.getText();
        selectedLineArea.setText(lineText);
        selectedLineArea.setCaretPosition(0);
        furiganaArea.setText(furiganaService.readingForDisplay(lineText));
        furiganaArea.setCaretPosition(0);
        centerText(selectedLineArea);
        centerText(furiganaArea);
    }

    private void centerText(JTextPane textPane) {
        StyledDocument document = textPane.getStyledDocument();
        SimpleAttributeSet attributes = new SimpleAttributeSet();
        StyleConstants.setAlignment(attributes, StyleConstants.ALIGN_CENTER);
        document.setParagraphAttributes(0, document.getLength(), attributes, false);
    }

    private String joinLines(List<String> lines) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < lines.size(); index++) {
            if (index > 0) {
                builder.append(System.lineSeparator());
            }
            builder.append(lines.get(index));
        }
        return builder.toString();
    }

    private void setBusy(boolean busy) {
        captureAction.setEnabled(!busy);
        settingsAction.setEnabled(!busy);
        deleteLineAction.setEnabled(!busy);
        clearAction.setEnabled(!busy);
    }

    private void setStatus(String message) {
        statusLabel.setText(message == null || message.trim().isEmpty() ? "Ready." : message);
    }

    private void setOcrTiming(long elapsedMillis) {
        ocrTimingLabel.setText("OCR: " + Math.max(0L, elapsedMillis) + " ms");
    }

    private void setOcrTimingText(String message) {
        ocrTimingLabel.setText(message == null || message.trim().isEmpty() ? "OCR: --" : message);
    }

    private void showError(String message) {
        String safeMessage = message == null || message.trim().isEmpty() ? "Unknown error." : message;
        setStatus(safeMessage);
        ThemedDialogs.showMessage(this, settings, safeMessage, "Japanese OCR", JOptionPane.ERROR_MESSAGE);
    }
}
