package com.tradifooddelivery.view;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class ReservationPanel extends JPanel {

    // Define colors
    private final Color FORM_TEXT_COLOR = new Color(51, 51, 51);
    private final Color BORDER_COLOR = new Color(220, 220, 220);
    private final Color ORANGE = new Color(255, 102, 0);
    private final Color DARK_BLUE_FOOTER = new Color(10, 30, 60); 
    private final Color HEADER_GREEN_TITLE = new Color(175, 192, 169); 
    private final Color DATE_PICKER_BACKGROUND = new Color(240, 240, 240); 

    // Form fields
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JFormattedTextField dateField; // Field to hold the selected date
    private JComboBox<String> timeDropdown;
    private JComboBox<String> occasionDropdown;
    private JTextArea requestsArea;
    
    // CHANGED: Removed guestsLabel and guestCount since we now use a JComboBox
    private JComboBox<String> guestsDropdown; 
    

    // MainWindow reference for navigation
    private MainWindow parent;

    // Helper class to simulate placeholder text for standard JTextFields
    private class PlaceholderTextField extends JTextField {
        private String placeholder;
        public PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            setText(placeholder);
            setForeground(Color.GRAY);
            setFont(new Font("SansSerif", Font.PLAIN, 16));
            setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
            setPreferredSize(new Dimension(getPreferredSize().width, 40));

            this.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    if (getText().equals(placeholder)) {
                        setText("");
                        setForeground(FORM_TEXT_COLOR);
                    }
                }

                @Override
                public void focusLost(FocusEvent e) {
                    if (getText().isEmpty() || getText().equals("  /  /    ")) {
                        setText(placeholder);
                        setForeground(Color.GRAY);
                    }
                }
            });
        }
    }

    // ===================================================================
    // INNER CLASS: CUSTOM DATE PICKER 
    // ===================================================================
    private class StandardDatePicker extends JDialog {
        private JFormattedTextField targetField;
        private Calendar currentCalendar;
        private JLabel monthLabel;
        private JPanel calendarPanel;

        public StandardDatePicker(JFrame owner, JFormattedTextField target) {
            super(owner, "Select Date", true);
            this.targetField = target;
            this.currentCalendar = Calendar.getInstance();
            
            setLayout(new BorderLayout());
            setSize(300, 300);
            setResizable(false);
            setLocationRelativeTo(target);
            
            // Header for Month/Year and navigation
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(DARK_BLUE_FOOTER);
            header.setBorder(new EmptyBorder(5, 5, 5, 5));
            
            JButton prev = createNavButton(" < ", e -> changeMonth(-1));
            monthLabel = makeLabel("", new Font("SansSerif", Font.BOLD, 16), Color.WHITE);
            monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
            JButton next = createNavButton(" > ", e -> changeMonth(1));

            header.add(prev, BorderLayout.WEST);
            header.add(monthLabel, BorderLayout.CENTER);
            header.add(next, BorderLayout.EAST);
            add(header, BorderLayout.NORTH);

            // Calendar Day names
            String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            JPanel dayNames = new JPanel(new GridLayout(1, 7));
            dayNames.setBackground(DATE_PICKER_BACKGROUND);
            for (String day : days) {
                JLabel dayLabel = makeLabel(day, new Font("SansSerif", Font.BOLD, 12), FORM_TEXT_COLOR);
                dayLabel.setHorizontalAlignment(SwingConstants.CENTER);
                dayNames.add(dayLabel);
            }
            add(dayNames, BorderLayout.CENTER);

            // Main calendar grid
            calendarPanel = new JPanel(new GridLayout(0, 7));
            calendarPanel.setBackground(Color.WHITE);
            JPanel calendarWrapper = new JPanel(new BorderLayout());
            calendarWrapper.add(calendarPanel, BorderLayout.NORTH); 
            add(calendarWrapper, BorderLayout.CENTER); 

            updateCalendar();
        }

        private JButton createNavButton(String text, ActionListener listener) {
            JButton button = new JButton(text);
            button.setFont(new Font("SansSerif", Font.BOLD, 12));
            button.setBackground(DARK_BLUE_FOOTER);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.addActionListener(listener);
            return button;
        }

        private void changeMonth(int delta) {
            currentCalendar.add(Calendar.MONTH, delta);
            updateCalendar();
        }

        private void updateCalendar() {
            calendarPanel.removeAll();
            
            // Set month label
            monthLabel.setText(String.format("%tB %tY", currentCalendar, currentCalendar));
            
            Calendar monthStart = (Calendar) currentCalendar.clone();
            monthStart.set(Calendar.DAY_OF_MONTH, 1);
            int firstDayOfWeek = monthStart.get(Calendar.DAY_OF_WEEK); 
            int maxDays = monthStart.getActualMaximum(Calendar.DAY_OF_MONTH);

            // Add empty labels for the padding before the 1st of the month
            for (int i = 1; i < firstDayOfWeek; i++) {
                calendarPanel.add(new JLabel());
            }

            // Add day buttons
            for (int day = 1; day <= maxDays; day++) {
                JButton dayButton = new JButton(String.valueOf(day));
                dayButton.setFont(new Font("SansSerif", Font.PLAIN, 12));
                dayButton.setMargin(new Insets(2, 2, 2, 2));
                dayButton.setBackground(Color.WHITE);
                dayButton.setForeground(FORM_TEXT_COLOR);
                dayButton.setFocusPainted(false);
                dayButton.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5)); 
                dayButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                final int selectedDay = day;
                dayButton.addActionListener(e -> {
                    selectDate(selectedDay);
                    dispose();
                });
                
                // Highlight today's date
                if (isToday(day)) {
                    dayButton.setBorder(BorderFactory.createLineBorder(ORANGE, 2));
                }
                
                // Add hover effect
                dayButton.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        dayButton.setBackground(DATE_PICKER_BACKGROUND);
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        dayButton.setBackground(Color.WHITE);
                    }
                });

                calendarPanel.add(dayButton);
            }
            
            calendarPanel.revalidate();
            calendarPanel.repaint();
        }
        
        private boolean isToday(int day) {
            Calendar today = Calendar.getInstance();
            return today.get(Calendar.YEAR) == currentCalendar.get(Calendar.YEAR) &&
                   today.get(Calendar.MONTH) == currentCalendar.get(Calendar.MONTH) &&
                   today.get(Calendar.DAY_OF_MONTH) == day;
        }

        private void selectDate(int day) {
            currentCalendar.set(Calendar.DAY_OF_MONTH, day);
            int month = currentCalendar.get(Calendar.MONTH) + 1;
            int year = currentCalendar.get(Calendar.YEAR);
            
            String dateString = String.format("%02d/%02d/%d", day, month, year);
            targetField.setText(dateString);
            targetField.setForeground(FORM_TEXT_COLOR);
            
            try {
                targetField.getFormatter().valueToString(dateString.replace("/", ""));
                targetField.setText(dateString);
            } catch (Exception ex) {
                targetField.setText(dateString);
            }
        }
    }
    // ===================================================================

    public ReservationPanel(MainWindow parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ===========================================================
        // NORTH: HEADER (Title Removed)
        // ===========================================================
        JPanel topNav = new JPanel(new BorderLayout());
        topNav.setBackground(DARK_BLUE_FOOTER); 
        topNav.setBorder(new EmptyBorder(15, 40, 15, 40));

        // Logo/Title space removed as requested
        JLabel logoSpacer = new JLabel(" "); 
        logoSpacer.setFont(new Font("Serif", Font.BOLD, 22));
        topNav.add(logoSpacer, BorderLayout.WEST);

        add(topNav, BorderLayout.NORTH);

        // ===========================================================
        // CENTER: Main Content Container (for Scrolling)
        // ===========================================================
        
        JPanel contentContainer = new JPanel();
        contentContainer.setLayout(new BoxLayout(contentContainer, BoxLayout.Y_AXIS));
        contentContainer.setBackground(Color.WHITE);
        
        // ------------------ Dark Blue Banner (Title Section) - Unified Color -------------------
        JPanel darkBanner = new JPanel();
        darkBanner.setLayout(new BoxLayout(darkBanner, BoxLayout.Y_AXIS));
        darkBanner.setBackground(DARK_BLUE_FOOTER); 
        darkBanner.setBorder(new EmptyBorder(40, 0, 40, 0));
        darkBanner.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel reserveTitle = new JLabel("Reserve a Table");
        reserveTitle.setFont(new Font("Serif", Font.BOLD, 40));
        reserveTitle.setForeground(HEADER_GREEN_TITLE);
        reserveTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel reserveSubtitle = new JLabel("Book your table in advance to ensure the perfect dining experience for");
        reserveSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 18));
        reserveSubtitle.setForeground(Color.WHITE);
        reserveSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel reserveSubtitle2 = new JLabel("you and your guests");
        reserveSubtitle2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        reserveSubtitle2.setForeground(Color.WHITE);
        reserveSubtitle2.setAlignmentX(Component.CENTER_ALIGNMENT);

        darkBanner.add(reserveTitle);
        darkBanner.add(Box.createVerticalStrut(10));
        darkBanner.add(reserveSubtitle);
        darkBanner.add(reserveSubtitle2);

        contentContainer.add(darkBanner);
        
        // ------------------ Form Wrapper -------------------
        JPanel formWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        formWrapper.setBackground(Color.WHITE);
        
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS)); 
        formContainer.setBackground(Color.WHITE);
        formContainer.setBorder(new EmptyBorder(40, 40, 40, 40));
        formContainer.setPreferredSize(new Dimension(800, 750)); 

        // ------------------ Back Arrow & Title -------------------
        JPanel topSection = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        topSection.setBackground(Color.WHITE);
        topSection.setBorder(new EmptyBorder(0, 0, 30, 0));
        
        JLabel backLink = new JLabel("← Make a Reservation");
        backLink.setFont(new Font("SansSerif", Font.BOLD, 24));
        backLink.setForeground(DARK_BLUE_FOOTER);
        backLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        backLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (parent != null) parent.showPanel("home");
            }
        });

        topSection.add(backLink);
        formContainer.add(topSection);
        
        // ------------------ Grid Fields -------------------
        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        gridPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        gridPanel.setBackground(Color.WHITE);
        gridPanel.setBorder(new EmptyBorder(0, 0, 30, 0));

        nameField = new PlaceholderTextField("Your full name");
        gridPanel.add(createFieldPanel("Full Name", nameField));

        emailField = new PlaceholderTextField("Your email address");
        gridPanel.add(createFieldPanel("Email Address", emailField));

        phoneField = new PlaceholderTextField("Your phone number");
        gridPanel.add(createFieldPanel("Phone Number", phoneField));

        // UPDATED: Use the new dropdown for guests
        gridPanel.add(createGuestsPanelDropdown("Number of Guests"));

        formContainer.add(gridPanel);

        // ------------------ Grid Fields (Date, Time) -------------------
        JPanel dateTimePanel = new JPanel(new GridLayout(1, 2, 30, 30));
        dateTimePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateTimePanel.setBackground(Color.WHITE);
        dateTimePanel.setBorder(new EmptyBorder(0, 0, 30, 0));

        // Date Field using the new custom date picker
        dateTimePanel.add(createDateFieldWithPicker("Date"));
        
        // UPDATED: Use new time slots from 11 AM to 9 PM
        timeDropdown = createTimeDropdown();
        dateTimePanel.add(createFieldPanel("Time", timeDropdown));

        formContainer.add(dateTimePanel);

        // ------------------ Occasion (Single Row) -------------------
        occasionDropdown = createStyledDropdown("Select occasion", new String[]{"Birthday", "Anniversary", "Business Meeting", "Date Night", "Other"});
        JPanel occasionPanel = createFieldPanel("Occasion (Optional)", occasionDropdown);
        occasionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        occasionPanel.setBorder(new EmptyBorder(0, 0, 30, 0));
        formContainer.add(occasionPanel);
        
        // ------------------ Special Requests (Single Row) -------------------
        JPanel requestsPanel = new JPanel(new BorderLayout(0, 5));
        requestsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        requestsPanel.setBackground(Color.WHITE);
        requestsPanel.setBorder(new EmptyBorder(0, 0, 30, 0));
        
        JLabel requestsLabel = makeLabel("Special Requests (Optional)", new Font("SansSerif", Font.PLAIN, 18), FORM_TEXT_COLOR);
        requestsPanel.add(requestsLabel, BorderLayout.NORTH);

        requestsArea = createRequestsArea("Any special requests or dietary requirements?");
        
        JScrollPane scroll = new JScrollPane(requestsArea);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        requestsPanel.add(scroll, BorderLayout.CENTER);
        formContainer.add(requestsPanel);
        
        // ------------------ Confirm Button and Policy Text -------------------
        JButton confirm = new JButton("Confirm Reservation");
        confirm.setBackground(ORANGE);
        confirm.setForeground(Color.WHITE);
        confirm.setFont(new Font("SansSerif", Font.BOLD, 18));
        confirm.setFocusPainted(false);
        confirm.setOpaque(true);
        confirm.setBorderPainted(false);
        confirm.setPreferredSize(new Dimension(800, 55));
        confirm.setMaximumSize(new Dimension(800, 55));
        confirm.addActionListener(e -> handleReservationConfirmation());
        confirm.setAlignmentX(Component.LEFT_ALIGNMENT);
        formContainer.add(confirm);
        
        // Policy Text
        JLabel policyText = new JLabel(
            "<html><div style='text-align: center; width: 100%;'>" +
            "By making a reservation, you agree to our reservation policy. We'll hold your table for 15 minutes after the reserved time." +
            "</div></html>", SwingConstants.CENTER
        );
        policyText.setFont(new Font("SansSerif", Font.PLAIN, 14));
        policyText.setForeground(Color.GRAY.darker());
        policyText.setBorder(new EmptyBorder(15, 0, 0, 0));
        policyText.setAlignmentX(Component.CENTER_ALIGNMENT);
        formContainer.add(policyText);


        formWrapper.add(formContainer);
        contentContainer.add(formWrapper);
        
        contentContainer.add(Box.createVerticalStrut(20));

        // Add the content container to a JScrollPane for scrolling
        JScrollPane scrollPane = new JScrollPane(contentContainer);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);

        // ===========================================================
        // SOUTH: FOOTER (Dark Blue)
        // ===========================================================
        JPanel footer = new JPanel();
        footer.setBackground(DARK_BLUE_FOOTER);
        footer.setLayout(new BorderLayout());
        footer.setBorder(new EmptyBorder(30, 40, 10, 40));

        // Footer Content Panel (Grid)
        JPanel footerGrid = new JPanel(new GridLayout(1, 3, 50, 0));
        footerGrid.setBackground(DARK_BLUE_FOOTER);
        
        // Left: H&S Restaurant Info
        footerGrid.add(createFooterInfo("H&S Restaurant", 
            "Experience authentic Algerian cuisine with traditional recipes and the freshest ingredients."));

        // Center: Placeholder
        footerGrid.add(new JPanel() {{ setBackground(DARK_BLUE_FOOTER); }}); 

        // Right: Contact Us
        footerGrid.add(createFooterContact("Contact Us", 
            "123 Algerian Street, Algiers, Algeria", 
            "+213 123 456 789", 
            "info@hsrestaurant.com"));

        footer.add(footerGrid, BorderLayout.CENTER);

        // Copyright
        JLabel copyright = new JLabel("© 2025 H&S Restaurant. All rights reserved to douaa Bengaoua.", SwingConstants.CENTER);
        copyright.setForeground(Color.LIGHT_GRAY);
        copyright.setFont(new Font("SansSerif", Font.PLAIN, 12));
        copyright.setBorder(new EmptyBorder(20, 0, 0, 0));
        footer.add(copyright, BorderLayout.SOUTH);

        add(footer, BorderLayout.SOUTH);
    }

    // ------------------ ACTION HANDLERS -------------------
    private void handleReservationConfirmation() {
        // Validation: Check if the date field is empty or incomplete
        String dateDisplay = dateField.getText().trim();
        
        if (dateDisplay.contains(" ") || dateDisplay.contains("_")) {
             JOptionPane.showMessageDialog(this, "Please select or complete the date (dd/mm/yyyy).", "Input Error", JOptionPane.ERROR_MESSAGE);
             return;
        }
        
        // Get guest count from dropdown
        String guests = (String) guestsDropdown.getSelectedItem();

        JOptionPane.showMessageDialog(this, getReservationDetails(dateDisplay, guests), "Reservation Confirmed (Simulated)", JOptionPane.INFORMATION_MESSAGE);
        
        // Reset fields
        nameField.setText("Your full name"); nameField.setForeground(Color.GRAY);
        emailField.setText("Your email address"); emailField.setForeground(Color.GRAY);
        phoneField.setText("Your phone number"); phoneField.setForeground(Color.GRAY);
        dateField.setText(""); // Clear date field
        dateField.setValue(null);
        requestsArea.setText("Any special requests or dietary requirements?"); requestsArea.setForeground(Color.GRAY);
        
        // Reset dropdowns
        timeDropdown.setSelectedIndex(0);
        guestsDropdown.setSelectedIndex(0); 
        occasionDropdown.setSelectedIndex(0);
    }

    // ------------------ HELPER METHODS -------------------
    
    private JLabel makeLabel(String text, Font f, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }
    
    /**
     * Creates a date field that triggers the custom StandardDatePicker dialog.
     */
    private JPanel createDateFieldWithPicker(String labelText) {
        JPanel p = new JPanel();
        p.setLayout(new BorderLayout(0, 5));
        p.setBackground(Color.WHITE);
        
        JLabel label = makeLabel(labelText, new Font("SansSerif", Font.PLAIN, 18), FORM_TEXT_COLOR);
        p.add(label, BorderLayout.NORTH);
        
        // Create the JFormattedTextField with mask
        try {
            MaskFormatter dateMask = new MaskFormatter("##/##/####");
            dateField = new JFormattedTextField(dateMask);
        } catch (ParseException e) {
            dateField = new JFormattedTextField();
            dateField.setText("dd/mm/yyyy");
        }
        
        dateField.setFont(new Font("SansSansSerif", Font.PLAIN, 16));
        dateField.setColumns(10); 
        dateField.setFocusLostBehavior(JFormattedTextField.COMMIT);

        // Wrapper to hold the field and the icon
        JPanel fieldWrapper = new JPanel(new BorderLayout());
        fieldWrapper.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        // Calendar Icon (Unicode)
        JLabel calendarIcon = new JLabel("📅"); 
        calendarIcon.setFont(new Font("SansSerif", Font.PLAIN, 20));
        calendarIcon.setBorder(new EmptyBorder(0, 5, 0, 5));
        calendarIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Action to show the custom date picker
        MouseAdapter showDatePicker = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Find the top-level JFrame parent
                JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(ReservationPanel.this);
                StandardDatePicker picker = new StandardDatePicker(owner, dateField);
                picker.setVisible(true);
            }
        };

        calendarIcon.addMouseListener(showDatePicker);
        dateField.addMouseListener(showDatePicker);
        
        fieldWrapper.add(dateField, BorderLayout.CENTER);
        fieldWrapper.add(calendarIcon, BorderLayout.EAST);
        fieldWrapper.setPreferredSize(new Dimension(fieldWrapper.getPreferredSize().width, 40));
        
        p.add(fieldWrapper, BorderLayout.CENTER);
        return p;
    }


    // Creates a label and a field (JTextField or JComboBox), stacked vertically
    private JPanel createFieldPanel(String labelText, JComponent field) {
        JPanel p = new JPanel();
        p.setLayout(new BorderLayout(0, 5));
        p.setBackground(Color.WHITE);
        
        JLabel label = makeLabel(labelText, new Font("SansSerif", Font.PLAIN, 18), FORM_TEXT_COLOR);
        p.add(label, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        
        return p;
    }
    
    /**
     * UPDATED METHOD: Creates the Guests selector panel as a JComboBox.
     */
    private JPanel createGuestsPanelDropdown(String labelText) {
        JPanel p = new JPanel();
        p.setLayout(new BorderLayout(0, 5));
        p.setBackground(Color.WHITE);

        JLabel label = makeLabel(labelText, new Font("SansSerif", Font.PLAIN, 18), FORM_TEXT_COLOR);
        p.add(label, BorderLayout.NORTH);

        // Options: 1, 2, 3, 4, 5, 6, 7+
        String[] guestOptions = {"Select guests", "1 Guest", "2 Guests", "3 Guests", "4 Guests", "5 Guests", "6 Guests", "7+ Guests"};
        guestsDropdown = createStyledDropdown(guestOptions[0], guestOptions);
        
        p.add(guestsDropdown, BorderLayout.CENTER);
        return p;
    }

    /**
     * UPDATED METHOD: Creates the Time dropdown with slots from 11 AM to 9 PM in 30-minute intervals.
     */
    private JComboBox<String> createTimeDropdown() {
        // Generate time slots from 11:00 AM to 9:00 PM (21:00)
        String[] times = generateTimeSlots(11, 21, 30);
        String[] timeOptions = new String[times.length + 1];
        timeOptions[0] = "Select time";
        System.arraycopy(times, 0, timeOptions, 1, times.length);

        return createStyledDropdown(timeOptions[0], timeOptions);
    }
    
    private String[] generateTimeSlots(int startHour, int endHour, int intervalMinutes) {
        java.util.List<String> timeList = new java.util.ArrayList<>();
        Calendar calendar = new GregorianCalendar();
        calendar.set(Calendar.HOUR_OF_DAY, startHour);
        calendar.set(Calendar.MINUTE, 0);

        Calendar endCalendar = (Calendar) calendar.clone();
        endCalendar.set(Calendar.HOUR_OF_DAY, endHour);
        endCalendar.set(Calendar.MINUTE, 0);
        
        // Loop until we pass the end time (9:00 PM / 21:00)
        while (calendar.compareTo(endCalendar) <= 0) {
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);
            String ampm = hour < 12 ? "AM" : "PM";
            
            // Format 24-hour time to 12-hour format
            int displayHour = hour % 12;
            if (displayHour == 0) displayHour = 12; // Handle 12 AM/PM correctly

            String timeSlot = String.format("%d:%02d %s", displayHour, minute, ampm);
            timeList.add(timeSlot);
            
            calendar.add(Calendar.MINUTE, intervalMinutes);
        }
        return timeList.toArray(new String[0]);
    }

    // Creates a stylized JComboBox with placeholder logic
    private JComboBox<String> createStyledDropdown(String placeholderText, String[] items) {
        JComboBox<String> dropdown = new JComboBox<>(items);
        dropdown.setFont(new Font("SansSerif", Font.PLAIN, 16));
        dropdown.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        dropdown.setPreferredSize(new Dimension(dropdown.getPreferredSize().width, 40));
        
        JTextField editor = (JTextField) dropdown.getEditor().getEditorComponent();
        editor.setText(placeholderText);
        editor.setForeground(Color.GRAY);
        dropdown.setEditable(true);

        dropdown.addActionListener(e -> {
            if (dropdown.getSelectedIndex() != 0) { // Check if something other than placeholder is selected
                editor.setForeground(FORM_TEXT_COLOR);
            }
        });

        editor.addFocusListener(new FocusAdapter() {
             @Override
             public void focusLost(FocusEvent e) {
                 if (dropdown.getSelectedIndex() == 0 || editor.getText().isEmpty()) {
                     editor.setText(placeholderText);
                     editor.setForeground(Color.GRAY);
                 } else {
                     editor.setForeground(FORM_TEXT_COLOR);
                 }
             }
        });
        
        return dropdown;
    }
    
    // Creates a styled JTextArea with placeholder logic
    private JTextArea createRequestsArea(String placeholderText) {
        JTextArea area = new JTextArea(3, 20);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 16));

        area.setText(placeholderText);
        area.setForeground(Color.GRAY);

        area.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (area.getText().equals(placeholderText)) {
                    area.setText("");
                    area.setForeground(FORM_TEXT_COLOR);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (area.getText().isEmpty()) {
                    area.setText(placeholderText);
                    area.setForeground(Color.GRAY);
                }
            }
        });
        return area;
    }


    // Footer Info column
    private JPanel createFooterInfo(String title, String content) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(DARK_BLUE_FOOTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = makeLabel(title, new Font("Serif", Font.BOLD, 18), Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(titleLabel);
        p.add(Box.createVerticalStrut(10));
        
        JLabel contentLabel = new JLabel("<html>" + content + "</html>");
        contentLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        contentLabel.setForeground(Color.LIGHT_GRAY);
        contentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(contentLabel);
        
        p.add(Box.createVerticalStrut(10));
        
        JPanel social = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        social.setBackground(DARK_BLUE_FOOTER);
        social.add(makeLabel("f", new Font("SansSerif", Font.BOLD, 16), Color.WHITE)); 
        social.add(makeLabel("t", new Font("SansSerif", Font.BOLD, 16), Color.WHITE)); 
        social.add(makeLabel("ig", new Font("SansSerif", Font.BOLD, 16), Color.WHITE)); 
        p.add(social);

        return p;
    }

    // Footer Contact column
    private JPanel createFooterContact(String title, String address, String phone, String email) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(DARK_BLUE_FOOTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = makeLabel(title, new Font("Serif", Font.BOLD, 18), Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(titleLabel);
        p.add(Box.createVerticalStrut(10));
        
        JLabel addressLabel = makeLabel("<html>&#x1F4CD; " + address + "</html>", new Font("SansSerif", Font.PLAIN, 14), Color.LIGHT_GRAY);
        addressLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(addressLabel);
        
        JLabel phoneLabel = makeLabel("<html>&#x2B09; " + phone + "</html>", new Font("SansSerif", Font.PLAIN, 14), Color.LIGHT_GRAY);
        phoneLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(phoneLabel);
        
        JLabel emailLabel = makeLabel("<html>&#x2709; " + email + "</html>", new Font("SansSerif", Font.PLAIN, 14), Color.LIGHT_GRAY);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(emailLabel);
        
        return p;
    }

    // Method to collect and return form data
    private String getReservationDetails(String dateDisplay, String guests) {
        return "<html><b>Name:</b> " + nameField.getText() + 
               "<br><b>Email:</b> " + emailField.getText() + 
               "<br><b>Phone:</b> " + phoneField.getText() + 
               "<br><b>Guests:</b> " + guests + 
               "<br><b>Date:</b> " + dateDisplay + 
               "<br><b>Time:</b> " + timeDropdown.getSelectedItem() + 
               "<br><b>Occasion:</b> " + occasionDropdown.getSelectedItem() + 
               "<br><b>Requests:</b> " + requestsArea.getText() + "</html>";
    }
}