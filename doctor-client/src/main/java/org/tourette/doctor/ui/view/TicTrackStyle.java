package org.tourette.doctor.ui.view;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/**
 * Colors, fonts and small builders shared by the screens of the doctor application, so that all of them look like
 * the rest of TicTrack (the same colors as the patient application and the server window).
 * It is package-private: only the views use it.
 */
final class TicTrackStyle {

    static final Color PRIMARY_BLUE = new Color(11, 60, 93);    // Deep navy
    static final Color ACCENT_BLUE = new Color(29, 138, 201);   // Bright teal-blue
    static final Color BG_COLOR = new Color(245, 247, 250);     // Soft gray-blue
    static final Color BORDER_COLOR = new Color(220, 225, 230);
    static final Color TEXT_GRAY = new Color(100, 110, 120);
    static final Color MUTED_BUTTON = new Color(120, 144, 156); // gray-blue of the "Back" buttons
    static final Color GREEN = new Color(30, 130, 76);
    static final Color ORANGE = new Color(196, 110, 0);
    static final Color RED = new Color(190, 40, 40);

    /** How dates and times are shown to the doctor, for example 29/11/2026 10:15 */
    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private TicTrackStyle() {
        // only static members
    }

    /** The TicTrack logo scaled to a width, or the name in text if the image is not found */
    static JLabel logo(int width) {
        JLabel logoLabel = new JLabel();
        java.net.URL url = TicTrackStyle.class.getResource("/TicTrack_Logo.png");
        if (url != null) {
            Image scaled = new ImageIcon(url).getImage().getScaledInstance(width, -1, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaled));
        } else {
            logoLabel.setText("TicTrack");
            logoLabel.setFont(new Font("Arial", Font.BOLD, 26));
            logoLabel.setForeground(PRIMARY_BLUE);
        }
        return logoLabel;
    }

    /** Blue button with white text (main action of a screen) */
    static JButton primaryButton(String text) {
        return coloredButton(text, ACCENT_BLUE);
    }

    /** Gray-blue button with white text (secondary action, for example "Back") */
    static JButton secondaryButton(String text) {
        return coloredButton(text, MUTED_BUTTON);
    }

    static JButton coloredButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);          // paint every pixel of the button with the color
        button.setBorderPainted(false);  // no default Swing border
        button.setFocusPainted(false);   // no focus rectangle around the text
        return button;
    }

    /** Label of a form field */
    static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(PRIMARY_BLUE);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        return label;
    }

    /** Title of a section */
    static JLabel title(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, size));
        label.setForeground(PRIMARY_BLUE);
        return label;
    }

    /** White box with a thin border and an inner margin */
    static JPanel whiteBox(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        return panel;
    }

    /** Text in several lines with a fixed width (JLabel understands simple HTML) */
    static JLabel paragraph(String text, int widthPixels) {
        JLabel label = new JLabel("<html><div style='width:" + widthPixels + "px'>" + text + "</div></html>");
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(TEXT_GRAY);
        return label;
    }
}