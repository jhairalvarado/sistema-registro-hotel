package vista;

import com.formdev.flatlaf.FlatClientProperties;
import util.AppLogger;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class FormularioView extends JDialog {
    private JLabel roomNumberLabel;
    private JLabel checkInDateLabel;
    private JLabel checkInTimeLabel;
    private JLabel expectedDateLabel;
    private JLabel expectedTimeLabel;
    private JLabel elapsedTimeLabel;
    private JPanel timesPanel;

    private JComboBox<String> tipoDocumentoComboBox;
    private JTextField numDocumentoField;
    private JTextField namesField;
    private JTextField birthDateField;
    private JTextField addressField;
    private JTextField visitorsField;
    private JButton promotionButton;
    private JTextField phoneField;
    private JTextField checkOutTimeField;
    private JButton deleteButton;
    private JButton reserveButton;
    private JButton revertButton;
    private JPanel reserveRevertCardPanel;
    private CardLayout reserveRevertCardLayout;
    private JButton registerButton;
    private JButton saveButton;

    private JButton chargeButton, paidButton, storeButton, changeDeliverButton;
    private JLabel balanceLabel, changeLabel;
    private JTextField roomPriceField, increaseField, discountField;

    private CardLayout bottomCardLayout;
    private JPanel bottomCardPanel;
    private JPanel promotionsContainerPanel;

    private static final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);

    public FormularioView(Frame owner) {
        super(owner, "Gestión de Estadía", true);
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(Color.WHITE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        mainPanel.setFocusable(true);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                mainPanel.requestFocusInWindow();
            }
        });

        add(mainPanel, BorderLayout.CENTER);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setOpaque(true);

        leftPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        leftPanel.add(createClientPanel(), BorderLayout.CENTER);

        mainPanel.add(leftPanel, BorderLayout.CENTER);
        mainPanel.add(createBillingPanel(), BorderLayout.EAST);

        pack();

        GraphicsConfiguration gc = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getDefaultScreenDevice()
                .getDefaultConfiguration();
        Rectangle screenBounds = gc.getBounds();
        Insets screenInsets = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        int availableWidth  = screenBounds.width  - screenInsets.left - screenInsets.right  - 40;
        int availableHeight = screenBounds.height - screenInsets.top  - screenInsets.bottom - 40;

        int dialogWidth  = getWidth();
        int dialogHeight = getHeight();

        if (dialogWidth > availableWidth || dialogHeight > availableHeight) {
            double scaleX = (double) availableWidth  / dialogWidth;
            double scaleY = (double) availableHeight / dialogHeight;
            double scale  = Math.min(scaleX, scaleY);
            int newWidth  = (int) (dialogWidth  * scale);
            int newHeight = (int) (dialogHeight * scale);
            setSize(newWidth, newHeight);
            AppLogger.info("FormularioView", "SYSTEM", "RESIZE", "DIALOG",
                    "SUCCESS",
                    "Tamaño ajustado de " + dialogWidth + "x" + dialogHeight
                    + " a " + newWidth + "x" + newHeight
                    + " (escala=" + String.format("%.2f", scale) + ")");
        }

        setLocationRelativeTo(null);
        setResizable(false);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setOpaque(false);

        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.BLACK));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.insets = new Insets(0, 0, -15, 0);

        roomNumberLabel = new JLabel("115");
        roomNumberLabel.setFont(new Font("Times New Roman", Font.BOLD, 110));
        roomNumberLabel.setForeground(Color.BLACK);
        roomNumberLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.SOUTHWEST;
        headerPanel.add(roomNumberLabel, gbc);

        timesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        timesPanel.setOpaque(false);

        Font timeFont = new Font("Segoe UI", Font.PLAIN, 16);
        Font dateFont = new Font("Segoe UI", Font.BOLD, 14);

        JPanel checkInPanel = new JPanel();
        checkInPanel.setLayout(new BoxLayout(checkInPanel, BoxLayout.Y_AXIS));
        checkInPanel.setOpaque(false);

        checkInDateLabel = new JLabel("Fecha Ingreso");
        checkInDateLabel.setFont(dateFont);
        checkInDateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        checkInTimeLabel = new JLabel("Ingreso: 14:00");
        checkInTimeLabel.setFont(timeFont);
        checkInTimeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        checkInPanel.add(checkInDateLabel);
        checkInPanel.add(checkInTimeLabel);

        JPanel expectedPanel = new JPanel();
        expectedPanel.setLayout(new BoxLayout(expectedPanel, BoxLayout.Y_AXIS));
        expectedPanel.setOpaque(false);

        expectedDateLabel = new JLabel("Fecha Prevista");
        expectedDateLabel.setFont(dateFont);
        expectedDateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        expectedTimeLabel = new JLabel("Previsto: 14:00");
        expectedTimeLabel.setFont(timeFont);
        expectedTimeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        expectedPanel.add(expectedDateLabel);
        expectedPanel.add(expectedTimeLabel);

        JPanel elapsedPanel = new JPanel();
        elapsedPanel.setLayout(new BoxLayout(elapsedPanel, BoxLayout.Y_AXIS));
        elapsedPanel.setOpaque(false);

        JLabel emptyDateLabel = new JLabel(" ");
        emptyDateLabel.setFont(dateFont);
        emptyDateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        elapsedTimeLabel = new JLabel("Transcurrido: 14:00:00");
        elapsedTimeLabel.setFont(timeFont);
        elapsedTimeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        elapsedPanel.add(emptyDateLabel);
        elapsedPanel.add(elapsedTimeLabel);

        timesPanel.add(checkInPanel);
        timesPanel.add(expectedPanel);
        timesPanel.add(elapsedPanel);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.SOUTHWEST;

        gbc.insets = new Insets(0, 0, 12, 0);
        headerPanel.add(timesPanel, gbc);

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        headerPanel.add(Box.createHorizontalGlue(), gbc);

        return headerPanel;
    }

    private JPanel createClientPanel() {
        JPanel clientPanel = new JPanel(new GridBagLayout());
        clientPanel.setOpaque(false);
        clientPanel.setBorder(new EmptyBorder(20, 0, 0, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.insets = new Insets(0, 0, 25, 10);
        gbc.anchor = GridBagConstraints.NORTHWEST;

        gbc.gridy = 0;

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 2, 10);

        JPanel docHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        docHeaderPanel.setOpaque(false);
        docHeaderPanel.add(createLabel("Tipo"));
        docHeaderPanel.add(createLabel("/"));
        docHeaderPanel.add(createLabel("Num. Documento"));

        clientPanel.add(docHeaderPanel, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 15, 10);

        tipoDocumentoComboBox = new JComboBox<>(new String[]{"DNI", "EXTRANJERO"});
        tipoDocumentoComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tipoDocumentoComboBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tipoDocumentoComboBox.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        tipoDocumentoComboBox.setPreferredSize(new Dimension(85, 42));

        numDocumentoField = createTextField("");
        numDocumentoField.setPreferredSize(new Dimension(120, 42));

        JPanel docPanel = new JPanel(new BorderLayout(5, 0));
        docPanel.setOpaque(false);
        docPanel.add(tipoDocumentoComboBox, BorderLayout.WEST);
        docPanel.add(numDocumentoField, BorderLayout.CENTER);

        clientPanel.add(docPanel, gbc);

        gbc.gridy = 0;
        gbc.gridx = 1;
        gbc.weightx = 2.0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 2, 10);
        clientPanel.add(createLabel("Nombres"), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 15, 10);
        namesField = createTextField("");

        ((AbstractDocument) namesField.getDocument())
                .setDocumentFilter(new DocumentFilter() {
                    @Override
                    public void insertString(FilterBypass fb, int offset, String string,
                            AttributeSet attr) throws BadLocationException {
                        if (string == null)
                            return;
                        replace(fb, offset, 0, string, attr);
                    }

                    @Override
                    public void replace(FilterBypass fb, int offset, int length, String text,
                            AttributeSet attrs) throws BadLocationException {
                        if (text == null)
                            return;
                        StringBuilder sb = new StringBuilder();
                        for (char c : text.toCharArray()) {
                            if (Character.isLetter(c) || Character.isSpaceChar(c)) {
                                sb.append(Character.toLowerCase(c));
                            }
                        }
                        if (sb.length() > 0 || (text.isEmpty() && length > 0)) {
                            super.replace(fb, offset, length, sb.toString(), attrs);
                        } else if (text.isEmpty() && length == 0 && offset == 0 && fb.getDocument().getLength() > 0) {
                            super.replace(fb, 0, fb.getDocument().getLength(), "", attrs);
                        }
                    }
                });
        clientPanel.add(namesField, gbc);

        gbc.gridwidth = 1;

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 10);
        clientPanel.add(createLabel("Nacimiento"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        clientPanel.add(createLabel("Direccion"), gbc);

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        clientPanel.add(createLabel("Visitas"), gbc);
        gbc.insets = new Insets(0, 0, 15, 10);

        gbc.gridy = 3;
        gbc.gridx = 0;

        birthDateField = createTextField("");
        clientPanel.add(birthDateField, gbc);

        gbc.gridx = 1;
        addressField = createTextField("");
        clientPanel.add(addressField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 15, 0);
        visitorsField = createTextField("");
        visitorsField.setEditable(false);
        clientPanel.add(visitorsField, gbc);
        gbc.insets = new Insets(0, 0, 15, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 0, 10);
        clientPanel.add(createLabel("Promocion"), gbc);

        gbc.gridx = 1;
        clientPanel.add(createLabel("Celular"), gbc);

        gbc.gridx = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        clientPanel.add(createLabel("Hora de salida"), gbc);
        gbc.insets = new Insets(0, 0, 0, 10);

        gbc.gridy = 5;
        gbc.gridx = 0;
        promotionButton = createButton("Promociones");
        promotionButton.setPreferredSize(new Dimension(150, 42));
        promotionButton.setMinimumSize(new Dimension(150, 42));
        promotionButton.setEnabled(false);
        clientPanel.add(promotionButton, gbc);

        gbc.gridx = 1;
        phoneField = createTextField("");
        ((AbstractDocument) phoneField.getDocument())
                .setDocumentFilter(new DocumentFilter() {
                    @Override
                    public void insertString(FilterBypass fb, int offset, String string,
                            AttributeSet attr) throws BadLocationException {
                        if (string == null)
                            return;
                        replace(fb, offset, 0, string, attr);
                    }

                    @Override
                    public void replace(FilterBypass fb, int offset, int length, String text,
                            AttributeSet attrs) throws BadLocationException {
                        if (text == null)
                            return;
                        StringBuilder sb = new StringBuilder();
                        for (char c : text.toCharArray()) {
                            if (Character.isDigit(c)) {
                                sb.append(c);
                            }
                        }
                        if (sb.length() > 0 || (text.isEmpty() && length > 0)) {
                            super.replace(fb, offset, length, sb.toString(), attrs);
                        } else if (text.isEmpty() && length == 0 && offset == 0 && fb.getDocument().getLength() > 0) {
                            super.replace(fb, 0, fb.getDocument().getLength(), "", attrs);
                        }
                    }
                });
        clientPanel.add(phoneField, gbc);

        gbc.gridx = 2;
        gbc.insets = new Insets(0, 0, 15, 0);
        checkOutTimeField = createTextField("");
        ((AbstractDocument) checkOutTimeField.getDocument())
                .setDocumentFilter(new DocumentFilter() {
                    @Override
                    public void insertString(FilterBypass fb, int offset, String string,
                            AttributeSet attr) throws BadLocationException {
                        if (string == null)
                            return;
                        replace(fb, offset, 0, string, attr);
                    }

                    @Override
                    public void replace(FilterBypass fb, int offset, int length, String text,
                            AttributeSet attrs) throws BadLocationException {
                        if (text == null)
                            return;

                        if (text.isEmpty() && length > 0) {
                            super.replace(fb, offset, length, text, attrs);
                            return;
                        }

                        StringBuilder cleanText = new StringBuilder();
                        for (char c : text.toCharArray()) {
                            if (Character.isDigit(c) || c == ':') {
                                cleanText.append(c);
                            }
                        }
                        text = cleanText.toString();
                        if (text.isEmpty()) return;

                        String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
                        String beforeOffset = currentText.substring(0, offset);

                        if (!currentText.contains(":")) {
                            if (beforeOffset.length() == 1 && text.length() == 1 && Character.isDigit(text.charAt(0))) {
                                text = text + ":";
                            } else if (beforeOffset.length() == 2 && text.length() == 1 && Character.isDigit(text.charAt(0))) {
                                text = ":" + text;
                            }
                        }

                        String afterOffset = currentText.substring(offset + length);
                        String proposedText = beforeOffset + text + afterOffset;

                        if (proposedText.length() > 5) {
                            return;
                        }

                        super.replace(fb, offset, length, text, attrs);
                    }
                });
        clientPanel.add(checkOutTimeField, gbc);
        gbc.insets = new Insets(0, 0, 15, 10);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        buttonPanel.setOpaque(false);
        deleteButton = createButton("Eliminar");

        reserveButton = createButton("Reservar");
        revertButton = createButton("Revertir");
        revertButton.setBackground(new Color(102, 0, 153));

        reserveRevertCardLayout = new CardLayout();
        reserveRevertCardPanel = new JPanel(reserveRevertCardLayout);
        reserveRevertCardPanel.setOpaque(false);

        reserveRevertCardPanel.add(reserveButton, "reserve");
        reserveRevertCardPanel.add(revertButton, "revert");

        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        reserveRevertCardPanel.add(emptyPanel, "empty");

        registerButton = createButton("Registrar");
        saveButton = createButton("Guardar");

        buttonPanel.add(deleteButton);
        buttonPanel.add(reserveRevertCardPanel);
        buttonPanel.add(registerButton);
        buttonPanel.add(saveButton);

        bottomCardLayout = new CardLayout();
        bottomCardPanel = new JPanel(bottomCardLayout);
        bottomCardPanel.setOpaque(false);

        JPanel buttonPanelWrapper = new JPanel(new BorderLayout());
        buttonPanelWrapper.setOpaque(false);
        buttonPanelWrapper.add(buttonPanel, BorderLayout.NORTH);

        bottomCardPanel.add(buttonPanelWrapper, "buttons");

        promotionsContainerPanel = new JPanel(new BorderLayout());
        promotionsContainerPanel.setOpaque(false);
        bottomCardPanel.add(promotionsContainerPanel, "promotions");

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        clientPanel.add(Box.createVerticalStrut(0), gbc);

        gbc.gridy = 7;
        gbc.gridx = 0;
        gbc.gridwidth = 3;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.NORTH;
        gbc.insets = new Insets(2, 0, 0, 0);

        clientPanel.add(bottomCardPanel, gbc);

        return clientPanel;
    }

    private JPanel createBillingPanel() {
        JPanel billingPanel = new JPanel(new BorderLayout());
        billingPanel.setOpaque(false);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(10, 20, 20, 0));

        paidButton = createBigButton("Pagado: 0.0");
        storeButton = createBigButton("Bodega: 0.0");

        topPanel.add(paidButton);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(storeButton);

        billingPanel.add(topPanel, BorderLayout.NORTH);

        JPanel listPanel = new JPanel(new GridBagLayout());
        listPanel.setOpaque(false);
        listPanel.setBorder(new EmptyBorder(0, 30, 0, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        JLabel roomLabel = new JLabel("Habitacion");
        roomLabel.setFont(BOLD_FONT);
        listPanel.add(roomLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        roomPriceField = createTextField("250.0");
        roomPriceField.setEditable(false);
        roomPriceField.setHorizontalAlignment(JTextField.RIGHT);
        roomPriceField.setBorder(null);
        roomPriceField.setOpaque(false);
        roomPriceField.setFont(BOLD_FONT);
        roomPriceField.setPreferredSize(new Dimension(80, 25));
        listPanel.add(roomPriceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        JLabel increaseLabel = new JLabel("Aumento");
        increaseLabel.setFont(BOLD_FONT);
        listPanel.add(increaseLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        increaseField = createTextField("0.0");
        increaseField.setHorizontalAlignment(JTextField.RIGHT);
        increaseField.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 1; borderColor: #A0A0A0");
        increaseField.setPreferredSize(new Dimension(100, 25));

        increaseField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if ("0.0".equals(increaseField.getText().trim())) {
                    increaseField.setText("");
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (increaseField.getText().trim().isEmpty()) {
                    increaseField.setText("0.0");
                }
            }
        });

        listPanel.add(increaseField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        JLabel discountTitleLabel = new JLabel("Descuento");
        discountTitleLabel.setFont(BOLD_FONT);
        listPanel.add(discountTitleLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        discountField = createTextField("0.0");
        discountField.setHorizontalAlignment(JTextField.RIGHT);
        discountField.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 1; borderColor: #A0A0A0");
        discountField.setPreferredSize(new Dimension(100, 25));

        discountField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if ("0.0".equals(discountField.getText().trim())) {
                    discountField.setText("");
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (discountField.getText().trim().isEmpty()) {
                    discountField.setText("0.0");
                }
            }
        });

        listPanel.add(discountField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        JSeparator s1 = new JSeparator();
        s1.setForeground(Color.BLACK);
        listPanel.add(s1, gbc);

        gbc.insets = new Insets(2, 0, 2, 0);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        JLabel balanceTitleLabel = new JLabel("Saldo");
        balanceTitleLabel.setFont(BOLD_FONT);
        listPanel.add(balanceTitleLabel, gbc);
        gbc.gridx = 1;
        balanceLabel = new JLabel("0.0");
        balanceLabel.setFont(BOLD_FONT);
        balanceLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        balanceLabel.setPreferredSize(new Dimension(80, 25));
        listPanel.add(balanceLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        JSeparator s2 = new JSeparator();
        s2.setForeground(Color.BLACK);
        listPanel.add(s2, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 1;
        JLabel changeTitleLabel = new JLabel("Vuelto");
        changeTitleLabel.setFont(BOLD_FONT);
        listPanel.add(changeTitleLabel, gbc);
        gbc.gridx = 1;
        changeLabel = new JLabel("0.0");
        changeLabel.setFont(BOLD_FONT);
        changeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        changeLabel.setPreferredSize(new Dimension(80, 25));
        listPanel.add(changeLabel, gbc);

        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setOpaque(false);
        wrapperPanel.add(listPanel, BorderLayout.NORTH);

        billingPanel.add(wrapperPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(10, 20, 10, 0));

        chargeButton = createBigButton("Cobrar");
        chargeButton.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        chargeButton.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; focusWidth: 0");
        chargeButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        changeDeliverButton = createBigButton("Entregar vuelto");
        changeDeliverButton.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        changeDeliverButton.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; focusWidth: 0");
        changeDeliverButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        bottomPanel.add(chargeButton);
        bottomPanel.add(Box.createVerticalStrut(10));
        bottomPanel.add(changeDeliverButton);

        billingPanel.add(bottomPanel, BorderLayout.SOUTH);

        return billingPanel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(MAIN_FONT);
        label.setForeground(Color.BLACK);
        return label;
    }

    private JTextField createTextField(String text) {
        JTextField field = new JTextField(text);
        field.setFont(MAIN_FONT);
        field.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 1; borderColor: #808080");
        field.setPreferredSize(new Dimension(150, 42));
        field.setMinimumSize(new Dimension(150, 42));
        return field;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(Color.BLACK);
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; focusWidth: 0");
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 65));
        button.setMinimumSize(new Dimension(140, 65));
        return button;
    }

    private JButton createBigButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(Color.BLACK);
        button.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; focusWidth: 0");
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        button.setPreferredSize(new Dimension(280, 50));
        return button;
    }

    public JTextField getRoomPriceField() {
        return roomPriceField;
    }

    public JComboBox<String> getTipoDocumentoComboBox() {
        return tipoDocumentoComboBox;
    }

    public JTextField getNumDocumentoField() {
        return numDocumentoField;
    }

    public JTextField getNamesField() {
        return namesField;
    }

    public JTextField getBirthDateField() {
        return birthDateField;
    }

    public JTextField getAddressField() {
        return addressField;
    }

    public JButton getPromotionButton() {
        return promotionButton;
    }

    public JTextField getPhoneField() {
        return phoneField;
    }

    public JTextField getCheckOutTimeField() {
        return checkOutTimeField;
    }

    public JLabel getRoomNumberLabel() {
        return roomNumberLabel;
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public JButton getReserveButton() {
        return reserveButton;
    }

    public JButton getRevertButton() {
        return revertButton;
    }

    public void showReserveButton() {
        reserveRevertCardLayout.show(reserveRevertCardPanel, "reserve");
    }

    public void showRevertButton() {
        reserveRevertCardLayout.show(reserveRevertCardPanel, "revert");
    }

    public void hideReserveAndRevert() {
        reserveRevertCardLayout.show(reserveRevertCardPanel, "empty");
    }

    public JButton getRegisterButton() {
        return registerButton;
    }

    public JTextField getVisitorsField() {
        return visitorsField;
    }

    public JButton getStoreButton() {
        return storeButton;
    }

    public JButton getChargeButton() {
        return chargeButton;
    }

    public JButton getChangeDeliverButton() {
        return changeDeliverButton;
    }

    public JButton getPaidButton() {
        return paidButton;
    }

    public JLabel getBalanceLabel() {
        return balanceLabel;
    }

    public JLabel getChangeLabel() {
        return changeLabel;
    }

    public JTextField getIncreaseField() {
        return increaseField;
    }

    public JTextField getDiscountField() {
        return discountField;
    }

    public void showButtonsPanel() {
        if (bottomCardLayout != null) {
            bottomCardLayout.show(bottomCardPanel, "buttons");
        }
    }

    public void setPromotionsContent(JPanel content) {
        if (promotionsContainerPanel != null) {
            promotionsContainerPanel.removeAll();
            promotionsContainerPanel.add(content, BorderLayout.CENTER);
            promotionsContainerPanel.revalidate();
            promotionsContainerPanel.repaint();
            bottomCardLayout.show(bottomCardPanel, "promotions");
        }
    }

    public void setSaveButtonSuccess(boolean isSuccess) {
        if (isSuccess) {
            saveButton.setBackground(new Color(46, 204, 113));
        } else {
            saveButton.setBackground(Color.BLACK);
        }
    }

    public void setCheckInTimeText(String text) {
        checkInTimeLabel.setText("Ingreso: " + text);
    }

    public void setExpectedTimeText(String text) {
        expectedTimeLabel.setText("Previsto: " + text);
    }

    public void setElapsedTimeText(String text) {
        elapsedTimeLabel.setText("Transcurrido: " + text);
    }

    public void setCheckInDateText(String text) {
        checkInDateLabel.setText(text);
    }

    public void setExpectedDateText(String text) {
        expectedDateLabel.setText(text);
    }

    public void setTimesPanelVisible(boolean visible) {
        if (timesPanel != null) {
            timesPanel.setVisible(visible);
        }
    }

    @Override
    public void setVisible(boolean b) {
        if (b) {
            addDarkOverlay();
            super.setVisible(true);
            removeDarkOverlay();
        } else {
            super.setVisible(false);
            removeDarkOverlay();
        }
    }

    private void addDarkOverlay() {
        Window owner = getOwner();
        if (owner instanceof JFrame) {
            JFrame frame = (JFrame) owner;
            JPanel glass = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.setColor(new Color(0, 0, 0, 150));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            glass.setOpaque(false);
            frame.setGlassPane(glass);
            glass.setVisible(true);
        }
    }

    private void removeDarkOverlay() {
        Window owner = getOwner();
        if (owner instanceof JFrame) {
            ((JFrame) owner).getGlassPane().setVisible(false);
        }
    }
}
