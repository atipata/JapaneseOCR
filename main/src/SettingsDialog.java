import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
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
    private final JTextField languageField = new JTextField(12);
    private final JTextField psmField = new JTextField(6);
    private final JTextField imageField = new JTextField(34);
    private final JTextField textField = new JTextField(34);
    private final JCheckBox fullScreenCheckBox = new JCheckBox("Capture full screen instead of selecting a region");
    private final TesseractOcrService tesseractService = new TesseractOcrService();
    private boolean accepted;

    public SettingsDialog(Frame owner, AppSettings settings) {
        super(owner, "Settings", true);
        setLayout(new BorderLayout(10, 10));
        fillFields(settings);
        add(buildForm(), BorderLayout.CENTER);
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
        settings.setLanguage(languageField.getText());
        settings.setPageSegmentationMode(psmField.getText());
        settings.setImageOutputFile(new File(imageField.getText()));
        settings.setTextOutputFile(new File(textField.getText()));
        settings.setFullScreenCapture(fullScreenCheckBox.isSelected());
        return settings;
    }

    private void fillFields(AppSettings settings) {
        tesseractField.setText(settings.getTesseractCommand());
        languageField.setText(settings.getLanguage());
        psmField.setText(settings.getPageSegmentationMode());
        imageField.setText(settings.getImageOutputFile().getPath());
        textField.setText(settings.getTextOutputFile().getPath());
        fullScreenCheckBox.setSelected(settings.isFullScreenCapture());
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 0, 12));

        addRow(panel, 0, "Tesseract exe", tesseractField, browseButton(tesseractField, true));
        addRow(panel, 1, "Language", languageField, null);
        addRow(panel, 2, "PSM", psmField, null);
        addRow(panel, 3, "Screenshot file", imageField, browseButton(imageField, false));
        addRow(panel, 4, "Text file", textField, browseButton(textField, false));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = 5;
        constraints.gridwidth = 2;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(8, 4, 4, 4);
        panel.add(fullScreenCheckBox, constraints);

        JLabel hint = new JLabel("Use language jpn for horizontal Japanese, or jpn_vert with PSM 5 for vertical Japanese.");
        constraints.gridy = 6;
        constraints.insets = new Insets(4, 4, 10, 4);
        panel.add(hint, constraints);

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
                accepted = true;
                dispose();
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

    private void addRow(JPanel panel, int row, String labelText, JTextField field, JButton button) {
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

    private void testTesseract() {
        try {
            String languages = tesseractService.listLanguages(getSettings());
            JOptionPane.showMessageDialog(this, languages, "Installed Languages", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Tesseract Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
