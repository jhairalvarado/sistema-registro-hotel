package vista;

import modelo.entidad.PaisMundial;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class MundialPromotionPanel extends JPanel {
    private JTextField countryField;
    private JLabel recommendationLabel;
    private JButton btnVerLista;
    private JButton btnGuardar;
    private boolean isValidCountry = false;
    private PaisMundial selectedCountry = null;
    private boolean isAutocompleted = false;

    private final List<PaisMundial> allCountries = Arrays.asList(PaisMundial.values());

    public MundialPromotionPanel() {
        setLayout(new BorderLayout(10, 0));
        setBackground(new Color(240, 240, 240));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(new Color(240, 240, 240));

        JLabel titleLabel = new JLabel("Ingrese el Pais");
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(titleLabel);
        leftPanel.add(Box.createVerticalStrut(5));

        countryField = new JTextField();
        countryField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        countryField.setPreferredSize(new Dimension(180, 40));

        Font baseFont = new Font("Segoe UI", Font.PLAIN, 16);
        Map<TextAttribute, Object> attributes = new HashMap<>();
        attributes.put(TextAttribute.TRACKING, 0.08);
        countryField.setFont(baseFont.deriveFont(attributes));

        countryField.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(countryField);

        recommendationLabel = new JLabel(" ");
        recommendationLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        recommendationLabel.setForeground(Color.BLACK);
        recommendationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recommendationLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        leftPanel.add(recommendationLabel);

        add(leftPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridLayout(2, 1, 0, 5));
        buttonsPanel.setBackground(new Color(240, 240, 240));
        buttonsPanel.setPreferredSize(new Dimension(110, 0));

        btnVerLista = new JButton("VER LISTA");
        btnVerLista.setBackground(Color.BLACK);
        btnVerLista.setForeground(Color.WHITE);
        btnVerLista.setFocusPainted(false);

        btnGuardar = new JButton("GUARDAR");
        btnGuardar.setBackground(Color.BLACK);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);

        buttonsPanel.add(btnGuardar);
        buttonsPanel.add(btnVerLista);

        add(buttonsPanel, BorderLayout.EAST);

        setupListeners();
    }

    private void setupListeners() {
        countryField.setFocusTraversalKeysEnabled(false);

        countryField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (isAutocompleted) {
                    SwingUtilities.invokeLater(() -> countryField.selectAll());
                }
            }
        });

        countryField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isAutocompleted) {
                    countryField.selectAll();
                }
            }
        });

        countryField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (isAutocompleted && e.getKeyCode() != KeyEvent.VK_TAB && e.getKeyCode() != KeyEvent.VK_ENTER) {
                    isAutocompleted = false;
                }
                if (e.getKeyCode() != KeyEvent.VK_TAB) {
                    validateAndRecommend();
                }
            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_TAB || e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (!recommendationLabel.getText().trim().isEmpty()) {
                        countryField.setText(recommendationLabel.getText().trim());
                        isAutocompleted = false;
                        validateAndRecommend();
                        e.consume();
                    } else if (e.getKeyCode() == KeyEvent.VK_TAB) {
                        countryField.transferFocus();
                    }
                }
            }
        });

        recommendationLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!recommendationLabel.getText().trim().isEmpty()) {
                    countryField.setText(recommendationLabel.getText().trim());
                    isAutocompleted = false;
                    validateAndRecommend();
                }
            }
        });
    }

    private void validateAndRecommend() {
        String input = countryField.getText().trim().toLowerCase();

        if (input.isEmpty()) {
            countryField.setBorder(new LineBorder(Color.GRAY, 1));
            recommendationLabel.setText(" ");
            isValidCountry = false;
            selectedCountry = null;
            return;
        }

        for (PaisMundial p : allCountries) {
            if (p.getNombre().toLowerCase().equals(input)) {
                countryField.setBorder(new LineBorder(new Color(46, 204, 113), 2));
                recommendationLabel.setText(" ");
                isValidCountry = true;
                selectedCountry = p;
                return;
            }
        }

        countryField.setBorder(new LineBorder(new Color(231, 76, 60), 2));
        isValidCountry = false;
        selectedCountry = null;

        // Si no hay coincidencia exacta, se busca el país más parecido.
        PaisMundial recommended = null;
        int bestScore = Integer.MAX_VALUE;

        for (PaisMundial p : allCountries) {
            String countryName = p.getNombre().toLowerCase();

            if (countryName.startsWith(input)) {
                recommended = p;
                break;
            }

            if (countryName.contains(input)) {
                if (bestScore > 0) {
                    bestScore = 0;
                    recommended = p;
                }
                continue;
            }

            if (input.length() >= 3) {
                int dist = calculateLevenshteinDistance(input, countryName);
                int maxAllowedDist = Math.max(2, countryName.length() / 3);

                if (dist <= maxAllowedDist && dist < bestScore) {
                    bestScore = dist;
                    recommended = p;
                }
            }
        }

        if (recommended != null) {
            recommendationLabel.setText(recommended.getNombre());
        } else {
            recommendationLabel.setText(" ");
        }
    }

    public void blockInputWithText(String text) {
        countryField.setEnabled(false);
        countryField.setText("");
        countryField.setBorder(new LineBorder(new Color(46, 204, 113), 2));
        recommendationLabel.setText(text);
        btnGuardar.setEnabled(false);
    }

    public JButton getBtnVerLista() {
        return btnVerLista;
    }

    public JButton getBtnGuardar() {
        return btnGuardar;
    }

    public boolean isValidCountry() {
        return isValidCountry;
    }

    public PaisMundial getSelectedCountry() {
        return selectedCountry;
    }

    public void setAutocompleteCountry(PaisMundial pais) {
        if (pais != null) {
            countryField.setText(pais.getNombre());
            validateAndRecommend();
            this.isAutocompleted = true;
        }
    }

    private int calculateLevenshteinDistance(String x, String y) {
        int[][] dp = new int[x.length() + 1][y.length() + 1];
        for (int i = 0; i <= x.length(); i++) {
            for (int j = 0; j <= y.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = Math.min(dp[i - 1][j - 1]
                        + (x.charAt(i - 1) == y.charAt(j - 1) ? 0 : 1),
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1));
                }
            }
        }
        return dp[x.length()][y.length()];
    }
}
