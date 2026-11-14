package patient.ui.view;

import org.tourette.common.model.Notification;
import patient.ui.PatientActions;

import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.*;
import java.awt.*;

public class NotificationCenterPanel extends JPanel {
    // We set the colors
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue
    private final Color CARD_BLUE = new Color(220, 252, 255);   // Light blue for doctor details
    private final Color BORDER_COLOR = new Color(220, 225, 230);

    private final List<Notification> notifications;
    private final PatientActions patientActions;

    // We create the panel's components
    private JPanel listContentPanel;
    private JButton allFilterButton;
    private JButton feedbackFilterButton;
    private JButton reminderFilterButton;
    private JButton markAllReadButton;
    private JButton backButton;

    private String currentFilter = "ALL";
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Constructor of the NotificationCenterPanel class. This class receives 2 parameters which are used to initialise the
     * class' fields and also calls the methods that set the panel's functionality.
     * @param notifications list of Notification objects.
     * @param patientActions PatientActions object that is used to determine the panel's workflow by making use of the methods
     *                       declared in this interface (and implemented in PatientController)
     */
    public NotificationCenterPanel(List<Notification> notifications, PatientActions patientActions) {
        this.notifications = notifications;
        this.patientActions = patientActions;

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel containerCard = new JPanel(new BorderLayout(0, 15));
        containerCard.setBackground(Color.WHITE);
        containerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // We set the header of the panel
        setHeaderPanel(containerCard);

        // We set the notification area & the filter bar
        setNotificationListArea(containerCard);

        // We set the buttons located on the bottom of the panel
        setBottomButtons(containerCard);

        add(containerCard, BorderLayout.CENTER);

        setUpListeners();

        //renderNotifications();
    }

    /**
     * Method that creates the header of the panel (the title).
     * @param containerCard the created container panel is passed as parameter so that we add the created header panel.
     */
    private void setHeaderPanel(JPanel containerCard) {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));

        JLabel titleLabel = new JLabel("My Notifications");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(PRIMARY_BLUE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        containerCard.add(headerPanel, BorderLayout.NORTH);
    }

    /**
     * Method used to set the filter bar below the header and above the notification area & the notification area.
     * @param containerCard the created container panel is passed as parameter so that we add the created header panel.
     */
    private void setNotificationListArea(JPanel containerCard) {
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 10));
        centerWrapper.setBackground(Color.WHITE);

        // Top filter bar
        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setBackground(Color.WHITE);
        topWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.setBackground(Color.WHITE);

        // We call the create filter button method for every filter button
        allFilterButton = createFilterButton("All", true);
        feedbackFilterButton = createFilterButton("Doctor Feedback", false);
        reminderFilterButton = createFilterButton("Reminders", false);

        // We add the created filter buttons to the filterPanel
        filterPanel.add(allFilterButton);
        filterPanel.add(feedbackFilterButton);
        filterPanel.add(reminderFilterButton);

        markAllReadButton = new JButton("Mark all as read");
        markAllReadButton.setFont(new Font("Arial", Font.PLAIN, 11));
        markAllReadButton.setForeground(ACCENT_BLUE);
        markAllReadButton.setBackground(Color.WHITE);
        markAllReadButton.setFocusPainted(false);
        markAllReadButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 210)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        topWrapper.add(filterPanel, BorderLayout.WEST);
        topWrapper.add(markAllReadButton, BorderLayout.EAST);
        centerWrapper.add(topWrapper, BorderLayout.NORTH);

        // Scrollable List Content Panel
        listContentPanel = new JPanel();
        listContentPanel.setLayout(new BoxLayout(listContentPanel, BoxLayout.Y_AXIS));
        listContentPanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(listContentPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 240)));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        centerWrapper.add(scrollPane, BorderLayout.CENTER);
        containerCard.add(centerWrapper, BorderLayout.CENTER);
    }

    /**
     * Method that creates a filter button using a string and a boolean that are received as parameters. The method
     * returns a JButton object
     * @param text String variable that contains the content of the button
     * @param isActive boolean variable that determines if a button is active or not (because one of them must always be active)
     * @return a JButton object
     */
    private JButton createFilterButton(String text, boolean isActive) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setOpaque(true);
        styleFilterButton(button, isActive);
        return button;
    }

    /**
     * Method that styles a filter button. It receives a button and a boolean variable as parameter.
     * @param button JButton object that is to be styled
     * @param isActive boolean variable that determines if the button is active or not, because style varies between
     *                 active and inactive buttons
     */
    private void styleFilterButton(JButton button, boolean isActive) {
        if (isActive) {
            button.setBackground(PRIMARY_BLUE);
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(PRIMARY_BLUE);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 205, 210)),
                    BorderFactory.createEmptyBorder(5, 11, 5, 11)
            ));
        }
    }

    // TODO CONTINUE FROM HERE

    private void setBottomButtons(JPanel containerCard) {

    }

    private void setUpListeners(){

    }
}
