package patient.ui.view;

import patient.ui.PatientActions;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.*;
import java.awt.*;
import java.util.stream.Collectors;

//public class NotificationCenterPanel extends JPanel {
//    // We set the colors
//    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
//    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
//    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue
//    private final Color CARD_BLUE = new Color(220, 252, 255);   // Light blue for doctor details
//    private final Color BORDER_COLOR = new Color(220, 225, 230);
//    private final Color CARD_UNREAD_BG = new Color(220, 252, 255);
//    private final Color CARD_READ_BG = new Color(250, 251, 252);
//
//    private final List<Notification> notifications;
//    private final PatientActions patientActions;
//
//    // We create the panel's components
//    private JPanel listContentPanel;
//    private JButton allFilterButton;
//    private JButton feedbackFilterButton;
//    private JButton reminderFilterButton;
//    private JButton markAllReadButton;
//    private JButton backButton;
//
//    private String currentFilter = "ALL";
//    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
//
//    /**
//     * Constructor of the NotificationCenterPanel class. This class receives 2 parameters which are used to initialise the
//     * class' fields and also calls the methods that set the panel's functionality.
//     * @param notifications list of Notification objects.
//     * @param patientActions PatientActions object that is used to determine the panel's workflow by making use of the methods
//     *                       declared in this interface (and implemented in PatientController)
//     */
//    public NotificationCenterPanel(List<Notification> notifications, PatientActions patientActions) {
//        this.notifications = notifications;
//        this.patientActions = patientActions;
//
//        setLayout(new BorderLayout(0, 15));
//        setBackground(BG_COLOR);
//        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
//
//        JPanel containerCard = new JPanel(new BorderLayout(0, 15));
//        containerCard.setBackground(Color.WHITE);
//        containerCard.setBorder(BorderFactory.createCompoundBorder(
//                BorderFactory.createLineBorder(BORDER_COLOR),
//                BorderFactory.createEmptyBorder(10, 10, 10, 10)
//        ));
//
//        // We set the header of the panel
//        setHeaderPanel(containerCard);
//
//        // We set the notification area & the filter bar
//        setNotificationListArea(containerCard);
//
//        // We set the buttons located on the bottom of the panel
//        setBottomButtons(containerCard);
//
//        add(containerCard, BorderLayout.CENTER);
//
//        setUpListeners();
//
//        renderNotifications();
//    }
//
//    /**
//     * Method that creates the header of the panel (the title).
//     * @param containerCard the created container panel is passed as parameter so that we add the created header panel.
//     */
//    private void setHeaderPanel(JPanel containerCard) {
//        JPanel headerPanel = new JPanel(new BorderLayout());
//        headerPanel.setBackground(Color.WHITE);
//        headerPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
//
//        JLabel titleLabel = new JLabel("My Notifications");
//        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
//        titleLabel.setForeground(PRIMARY_BLUE);
//        headerPanel.add(titleLabel, BorderLayout.WEST);
//
//        containerCard.add(headerPanel, BorderLayout.NORTH);
//    }
//
//    /**
//     * Method used to set the filter bar below the header and above the notification area & the notification area.
//     * @param containerCard the created container panel is passed as parameter so that we add the created header panel.
//     */
//    private void setNotificationListArea(JPanel containerCard) {
//        JPanel centerWrapper = new JPanel(new BorderLayout(0, 10));
//        centerWrapper.setBackground(Color.WHITE);
//
//        // Top filter bar
//        JPanel topWrapper = new JPanel(new BorderLayout());
//        topWrapper.setBackground(Color.WHITE);
//        topWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
//
//        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
//        filterPanel.setBackground(Color.WHITE);
//
//        // We call the create filter button method for every filter button
//        allFilterButton = createFilterButton("All", true);
//        feedbackFilterButton = createFilterButton("Doctor Feedback", false);
//        reminderFilterButton = createFilterButton("Reminders", false);
//
//        // We add the created filter buttons to the filterPanel
//        filterPanel.add(allFilterButton);
//        filterPanel.add(feedbackFilterButton);
//        filterPanel.add(reminderFilterButton);
//
//        markAllReadButton = new JButton("Mark all as read");
//        markAllReadButton.setFont(new Font("Arial", Font.PLAIN, 11));
//        markAllReadButton.setForeground(ACCENT_BLUE);
//        markAllReadButton.setBackground(Color.WHITE);
//        markAllReadButton.setFocusPainted(false);
//        markAllReadButton.setBorder(BorderFactory.createCompoundBorder(
//                BorderFactory.createLineBorder(new Color(200, 205, 210)),
//                BorderFactory.createEmptyBorder(5, 10, 5, 10)
//        ));
//
//        topWrapper.add(filterPanel, BorderLayout.WEST);
//        topWrapper.add(markAllReadButton, BorderLayout.EAST);
//        centerWrapper.add(topWrapper, BorderLayout.NORTH);
//
//        // Scrollable List Content Panel
//        listContentPanel = new JPanel();
//        listContentPanel.setLayout(new BoxLayout(listContentPanel, BoxLayout.Y_AXIS));
//        listContentPanel.setBackground(Color.WHITE);
//
//        JScrollPane scrollPane = new JScrollPane(listContentPanel);
//        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 240)));
//        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
//
//        centerWrapper.add(scrollPane, BorderLayout.CENTER);
//        containerCard.add(centerWrapper, BorderLayout.CENTER);
//    }
//
//    /**
//     * Method that creates a filter button using a string and a boolean that are received as parameters. The method
//     * returns a JButton object
//     * @param text String variable that contains the content of the button
//     * @param isActive boolean variable that determines if a button is active or not (because one of them must always be active)
//     * @return a JButton object
//     */
//    private JButton createFilterButton(String text, boolean isActive) {
//        JButton button = new JButton(text);
//        button.setFont(new Font("Arial", Font.BOLD, 11));
//        button.setFocusPainted(false);
//        button.setOpaque(true);
//        styleFilterButton(button, isActive);
//        return button;
//    }
//
//    /**
//     * Method that styles a filter button. It receives a button and a boolean variable as parameter.
//     * @param button JButton object that is to be styled
//     * @param isActive boolean variable that determines if the button is active or not, because style varies between
//     *                 active and inactive buttons
//     */
//    private void styleFilterButton(JButton button, boolean isActive) {
//        if (isActive) {
//            button.setBackground(PRIMARY_BLUE);
//            button.setForeground(Color.WHITE);
//            button.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
//        } else {
//            button.setBackground(Color.WHITE);
//            button.setForeground(PRIMARY_BLUE);
//            button.setBorder(BorderFactory.createCompoundBorder(
//                    BorderFactory.createLineBorder(new Color(200, 205, 210)),
//                    BorderFactory.createEmptyBorder(5, 11, 5, 11)
//            ));
//        }
//    }
//
//
//    private void setBottomButtons(JPanel containerCard) {
//        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
//        buttonPanel.setBackground(Color.WHITE);
//        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
//
//        backButton = new JButton("Back");
//        backButton.setFont(new Font("Arial", Font.BOLD, 14));
//        backButton.setForeground(PRIMARY_BLUE);
//        backButton.setBackground(Color.WHITE);
//        backButton.setFocusPainted(false);
//        backButton.setBorder(BorderFactory.createCompoundBorder(
//                BorderFactory.createLineBorder(BORDER_COLOR),
//                BorderFactory.createEmptyBorder(8, 25, 8, 25)
//        ));
//
//        buttonPanel.add(backButton);
//        containerCard.add(buttonPanel, BorderLayout.SOUTH);
//    }
//
//
//    private void setUpListeners(){
//        ActionListener listener = new ActionListener() {
//            @Override
//            public void actionPerformed(ActionEvent e) {
//                Object source = e.getSource();
//
//                if (source == allFilterButton) {
//                    updateFilter("ALL");
//                } else if (source == feedbackFilterButton) {
//                    updateFilter("FEEDBACK");
//                } else if (source == reminderFilterButton) {
//                    updateFilter("REMINDERS");
//                } else if (source == markAllReadButton) {
//                    if (notifications != null) {
//                        notifications.forEach(n -> n.setRead(true));
//                        renderNotifications();
//                    }
//                } else if (source == backButton) {
//                    patientActions.showMainPanelPatient();
//                }
//            }
//        };
//
//        allFilterButton.addActionListener(listener);
//        feedbackFilterButton.addActionListener(listener);
//        reminderFilterButton.addActionListener(listener);
//        markAllReadButton.addActionListener(listener);
//        backButton.addActionListener(listener);
//    }
//
//    private void updateFilter(String filter) {
//        this.currentFilter = filter.toUpperCase(); // Ensure it's always uppercase ("ALL", "FEEDBACK", "REMINDERS")
//
//        this.currentFilter = filter;
//        styleFilterButton(allFilterButton, "ALL".equals(currentFilter));
//        styleFilterButton(feedbackFilterButton, "FEEDBACK".equals(currentFilter));
//        styleFilterButton(reminderFilterButton, "REMINDERS".equals(currentFilter));
//        renderNotifications();
//    }
//
//    /**
//     * Method used for dynamically updating and displaying the notification cards on the screen based on the user's
//     * selected filter.
//     */
//    private void renderNotifications() {
//        // We remove all existing components from the listContentPanel
//        listContentPanel.removeAll();
//
//        // If there are no notifications, we throw an empty state message
//        if (notifications == null || notifications.isEmpty()) {
//            showEmptyState("No new notifications");
//            return;
//        }
//        // Now, we filter the main list of notifications according to the active category button
//        List<Notification> filtered = notifications.stream()
//                .filter(n -> {
//                    if ("FEEDBACK".equals(currentFilter)) {
//                        return n.getType() == NotificationType.DOCTOR_FEEDBACK || n.getType() == NotificationType.CLIENT_MESSAGE;
//                    } else if ("REMINDERS".equals(currentFilter)) {
//                        return n.getType() == NotificationType.SYSTEM_REMINDER || n.getType() == NotificationType.SYSTEM_ALERT;
//                    }
//                    return true;
//                })
//                .collect(Collectors.toList());
//
//        // If there are no notifications for the filter applied, we also show the empty stage message
//        if (filtered.isEmpty()) {
//            showEmptyState("No notifications match this category.");
//            return;
//        }
//
//        // We loop through the filtered notifications and create a visual car for each one.
//        for (Notification notification : filtered) {
//            listContentPanel.add(createNotificationCard(notification));
//            listContentPanel.add(Box.createVerticalStrut(10));
//        }
//        // The following 2 functions are called so that swing immediately redraws the panel on the screen.
//        listContentPanel.revalidate();
//        listContentPanel.repaint();
//    }
//
//    /**
//     * Method that sets the panel to show a received message within the String variable 'text'
//     * @param text String variable that holds the message that will be shown.
//     */
//    private void showEmptyState(String text) {
//        JLabel emptyLabel = new JLabel(text);
//        emptyLabel.setFont(new Font("Arial", Font.ITALIC, 13));
//        emptyLabel.setForeground(Color.GRAY);
//        emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
//        listContentPanel.add(Box.createVerticalStrut(40));
//        listContentPanel.add(emptyLabel);
//        listContentPanel.revalidate();
//        listContentPanel.repaint();
//    }
//
//    private JPanel createNotificationCard(Notification notification) {
//        JPanel cardPanel = new JPanel(new BorderLayout(12, 5));
//        Color borderColor;
//        Color backgroundColor;
//        String prefix;
//        if(notification.isRead()) {
//            backgroundColor = CARD_READ_BG;
//            borderColor = new Color(225, 230, 235);
//            prefix = "";
//        } else{
//            backgroundColor = CARD_UNREAD_BG;
//            borderColor = new Color(180, 220, 235);
//            prefix = "● ";
//
//        }
//        cardPanel.setBackground(backgroundColor);
//        cardPanel.setBorder(BorderFactory.createCompoundBorder(
//                BorderFactory.createLineBorder(borderColor),
//                BorderFactory.createEmptyBorder(12, 15, 12, 15)
//        ));
//        cardPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 85));
//
//        JPanel topRow = new JPanel(new BorderLayout());
//        topRow.setBackground(backgroundColor);
//
//        // We determine the notification display
//        JLabel titleLabel = new JLabel(prefix + getTypeBadge(notification.getType()) + "  " + notification.getTitle());
//        if(notification.isRead()){
//            titleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
//        } else{
//            titleLabel.setFont(new Font("Arial", Font.BOLD, 13));
//        }
//        titleLabel.setForeground(PRIMARY_BLUE);
//
//        Label timeLabel = new Label(notification.getTimestamp().format(dateFormatter));
//        timeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
//        timeLabel.setForeground(new Color(110, 120, 130));
//
//        topRow.add(titleLabel, BorderLayout.WEST);
//        topRow.add(timeLabel, BorderLayout.EAST);
//
//        JLabel messageLabel = new JLabel(notification.getMessage());
//        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
//        messageLabel.setForeground(new Color(60, 70, 80));
//
//        JPanel textContainer = new JPanel(new GridLayout(2, 1, 0, 4));
//        textContainer.setBackground(backgroundColor);
//        textContainer.add(topRow);
//        textContainer.add(messageLabel);
//
//        cardPanel.add(textContainer, BorderLayout.CENTER);
//        // If the notification is a SYSTEM_REMINDER, then we offer the patient a button that redirects them to the recording panel
//        if (notification.getType() == NotificationType.SYSTEM_REMINDER) {
//            JButton actionButton = new JButton("Record Now");
//            actionButton.setFont(new Font("Arial", Font.BOLD, 11));
//            actionButton.setForeground(Color.WHITE);
//            actionButton.setBackground(ACCENT_BLUE);
//            actionButton.setOpaque(true);
//            actionButton.setBorderPainted(false);
//            actionButton.setFocusPainted(false);
//            actionButton.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
//            // TODO SEE THIS!!!
//            actionButton.addActionListener(e -> {
//                notification.setRead(true);
//                patientActions.showRegisterSignsAndSymptomsPanel();
//            });
//
//            JPanel rightWrapper = new JPanel(new GridBagLayout());
//            rightWrapper.setBackground(backgroundColor);
//            rightWrapper.add(actionButton);
//            cardPanel.add(rightWrapper, BorderLayout.EAST);
//        }
//
//        cardPanel.addMouseListener(new MouseAdapter() {
//            @Override
//            public void mouseClicked(MouseEvent e) {
//                if (!notification.isRead()) {
//                    notification.setRead(true);
//                    renderNotifications();
//                }
//                JOptionPane.showMessageDialog(
//                        NotificationCenterPanel.this,
//                        notification.getMessage(),
//                        notification.getTitle(),
//                        JOptionPane.INFORMATION_MESSAGE
//                );
//            }
//        });
//
//        return cardPanel;
//    }
//
//    private String getTypeBadge(NotificationType type) {
//        switch (type) {
//            case DOCTOR_FEEDBACK:
//                return "[Doctor Feedback]";
//            case CLIENT_MESSAGE:
//                return "[Message]";
//            case SYSTEM_REMINDER:
//                return "[Reminder]";
//            case SYSTEM_ALERT:
//                return "[System]";
//            default:
//                return "";
//        }
//    }
//}
