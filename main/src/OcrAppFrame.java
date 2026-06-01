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
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class OcrAppFrame extends JFrame {
    private final AppSettings settings;
    private final ScreenCaptureService screenCaptureService = new ScreenCaptureService();
    private final TesseractOcrService tesseractOcrService = new TesseractOcrService();
    private final DefaultListModel<OcrLine> lineModel = new DefaultListModel<OcrLine>();
    private final JList<OcrLine> lineList = new JList<OcrLine>(lineModel);
    private final JTextArea textArea = new JTextArea();
    private final JTextArea selectedLineArea = new JTextArea(4, 20);
    private final ImagePreviewPanel imagePreviewPanel = new ImagePreviewPanel();
    private final JLabel statusLabel = new JLabel("Ready. Press Ctrl+S to capture Japanese text.");
    private final JTabbedPane tabs = new JTabbedPane();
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

    private final Action clearAction = new AbstractAction("Clear") {
        @Override
        public void actionPerformed(ActionEvent event) {
            clearText();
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
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(840, 560));
        setSize(1000, 680);

        configureActions();
        buildWindow();
        installShortcuts();
        refreshLineModel();
    }

    private void configureActions() {
        captureAction.putValue(Action.SHORT_DESCRIPTION, "Hide this window, select a screen region, and run Tesseract OCR");
        captureAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK));
        saveAsAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        deleteLineAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        copyLineAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
    }

    private void buildWindow() {
        setJMenuBar(buildMenuBar());
        add(buildToolBar(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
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
        editMenu.add(new JMenuItem(copyLineAction));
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
        toolBar.add(new JButton(deleteLineAction));
        toolBar.add(new JButton(copyLineAction));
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

        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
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
        selectedLineArea.setLineWrap(true);
        selectedLineArea.setWrapStyleWord(true);
        selectedLineArea.setBorder(BorderFactory.createTitledBorder("Selected line"));

        JPanel textPanel = new JPanel(new BorderLayout(6, 6));
        textPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        textPanel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        textPanel.add(new JScrollPane(selectedLineArea), BorderLayout.SOUTH);

        JScrollPane lineScrollPane = new JScrollPane(lineList);
        lineScrollPane.setBorder(BorderFactory.createTitledBorder("Lines"));
        lineScrollPane.setPreferredSize(new Dimension(300, 400));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, lineScrollPane, textPanel);
        splitPane.setResizeWeight(0.30);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        return splitPane;
    }

    private JPanel buildStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        panel.add(statusLabel, BorderLayout.CENTER);
        return panel;
    }

    private void installShortcuts() {
        getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "captureOcr");
        getRootPane().getActionMap().put("captureOcr", captureAction);

        getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "deleteLine");
        getRootPane().getActionMap().put("deleteLine", deleteLineAction);
    }

    private void startCapture() {
        if (activeWorker != null && !activeWorker.isDone()) {
            setStatus("OCR is already running.");
            return;
        }

        final AppSettings captureSettings = settings.copy();
        setBusy(true);
        setStatus(captureSettings.isFullScreenCapture() ? "Capturing full screen..." : "Select a region with Japanese text.");
        setVisible(false);

        activeWorker = new SwingWorker<OcrResult, Void>() {
            @Override
            protected OcrResult doInBackground() throws Exception {
                Thread.sleep(250);
                BufferedImage capture = screenCaptureService.capture(captureSettings);
                if (capture == null) {
                    throw new IllegalStateException("No screen region was selected.");
                }

                File imageFile = captureSettings.getImageOutputFile();
                FileUtil.ensureParentDirectory(imageFile);
                ImageIO.write(capture, "png", imageFile);

                String text = tesseractOcrService.readText(imageFile, captureSettings);
                return new OcrResult(text, imageFile);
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
                    showResult(result);
                    FileUtil.writeUtf8(settings.getTextOutputFile(), result.getText());
                    setStatus("OCR complete. Text saved to " + settings.getTextOutputFile().getAbsolutePath());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    showError("OCR was interrupted.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause() == null ? exception : exception.getCause();
                    showError(cause.getMessage());
                } catch (Exception exception) {
                    showError(exception.getMessage());
                }
            }
        };
        activeWorker.execute();
    }

    private void showResult(OcrResult result) throws Exception {
        setText(result.getText());
        imagePreviewPanel.setImage(result.getImageFile());
        tabs.setSelectedIndex(0);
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

        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(line.getText()), null);
        setStatus("Copied selected line.");
    }

    private void clearText() {
        if (textArea.getText().trim().isEmpty()) {
            return;
        }

        int result = JOptionPane.showConfirmDialog(this, "Clear all recognized text?", "Clear Text", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            setText("");
            setStatus("Cleared text.");
        }
    }

    private void openSettings() {
        SettingsDialog dialog = new SettingsDialog(this, settings.copy());
        dialog.setVisible(true);
        if (!dialog.isAccepted()) {
            return;
        }

        settings.apply(dialog.getSettings());
        try {
            SettingsStore.save(settings);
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
        }
    }

    private void updateSelectedLineText() {
        OcrLine selectedLine = lineList.getSelectedValue();
        selectedLineArea.setText(selectedLine == null ? "" : selectedLine.getText());
        selectedLineArea.setCaretPosition(0);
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

    private void showError(String message) {
        String safeMessage = message == null || message.trim().isEmpty() ? "Unknown error." : message;
        setStatus(safeMessage);
        JOptionPane.showMessageDialog(this, safeMessage, "Japanese OCR", JOptionPane.ERROR_MESSAGE);
    }
}
