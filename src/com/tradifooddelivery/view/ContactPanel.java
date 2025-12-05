package com.tradifooddelivery.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ContactPanel extends JPanel {

    private final MainWindow parent;
    
    // Define colors based on the visual identity in the screenshots
    private final Color FORM_TEXT_COLOR = new Color(51, 51, 51);
    private final Color BORDER_COLOR = new Color(220, 220, 220);
    private final Color ORANGE = new Color(255, 102, 0);
    private final Color DARK_BLUE_HEADER = new Color(10, 30, 60); // Used for header/footer
    private final Color HEADER_GREEN_TITLE = new Color(175, 192, 169); // Used for main header text
    private final Color INFO_ICON_COLOR = new Color(175, 192, 169); // Green used for contact icons and borders
    private final Color PLACEHOLDER_COLOR = new Color(230, 230, 230); // Placeholder background color

    public ContactPanel(MainWindow parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ===========================================================
        // NORTH: HEADER (Title and Subtitle)
        // ===========================================================
        JPanel topBar = new JPanel();
        topBar.setBackground(DARK_BLUE_HEADER);
        topBar.setLayout(new BoxLayout(topBar, BoxLayout.Y_AXIS));
        topBar.setBorder(new EmptyBorder(40, 0, 40, 0));

        JLabel title = new JLabel("Contact Us", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 40));
        title.setForeground(HEADER_GREEN_TITLE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("We'd love to hear from you! Reach out with any questions about our", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle2 = new JLabel("menu, reservations, or catering services.", SwingConstants.CENTER);
        subtitle2.setFont(new Font("SansSerif", Font.PLAIN, 18));
        subtitle2.setForeground(Color.WHITE);
        subtitle2.setAlignmentX(Component.CENTER_ALIGNMENT);

        topBar.add(title);
        topBar.add(Box.createVerticalStrut(10));
        topBar.add(subtitle);
        topBar.add(subtitle2);
        
        add(topBar, BorderLayout.NORTH);

        // ===========================================================
        // CENTER: Main Content Container (Form and Info)
        // ===========================================================
        JPanel contentWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        contentWrapper.setBackground(Color.WHITE);

        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 80, 0)); // 1 row, 2 columns with horizontal gap
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setPreferredSize(new Dimension(1000, 550)); // Set preferred size for better layout control
        contentPanel.setBorder(new EmptyBorder(50, 50, 50, 50));
        
        contentPanel.add(buildFormPanel());
        contentPanel.add(buildInfoMapPanel());

        contentWrapper.add(contentPanel);
        add(contentWrapper, BorderLayout.CENTER);

        // ===========================================================
        // SOUTH: FOOTER (Fixed Layout)
        // ===========================================================
        add(buildFooter(), BorderLayout.PAGE_END);
    }
    
    // ------------------ HELPER METHODS -------------------
    private JLabel makeLabel(String text, Font f, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    // Border color is INFO_ICON_COLOR (Green)
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createLineBorder(INFO_ICON_COLOR, 1));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 40));
        return field;
    }
    
    // Border color is INFO_ICON_COLOR (Green)
    private JTextArea createStyledTextArea() {
        JTextArea area = new JTextArea(4, 20);
        area.setFont(new Font("SansSerif", Font.PLAIN, 16));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    // ------------------------------
    // LEFT FORM PANEL 
    // ------------------------------
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        Font labelFont = new Font("SansSerif", Font.PLAIN, 18);
        int verticalGap = 15;

        // Name
        panel.add(makeLabel("Your Name", labelFont, FORM_TEXT_COLOR));
        panel.add(Box.createVerticalStrut(5));
        panel.add(createStyledTextField());
        panel.add(Box.createVerticalStrut(verticalGap));

        // Email
        panel.add(makeLabel("Email Address", labelFont, FORM_TEXT_COLOR));
        panel.add(Box.createVerticalStrut(5));
        panel.add(createStyledTextField());
        panel.add(Box.createVerticalStrut(verticalGap));

        // Subject
        panel.add(makeLabel("Subject", labelFont, FORM_TEXT_COLOR));
        panel.add(Box.createVerticalStrut(5));
        panel.add(createStyledTextField());
        panel.add(Box.createVerticalStrut(verticalGap));
        
        // Message
        JTextArea msgA = createStyledTextArea();
        JScrollPane scroll = new JScrollPane(msgA);
        // Scroll border color is INFO_ICON_COLOR (Green)
        scroll.setBorder(BorderFactory.createLineBorder(INFO_ICON_COLOR, 1)); 
        
        panel.add(makeLabel("Message", labelFont, FORM_TEXT_COLOR));
        panel.add(Box.createVerticalStrut(5));
        panel.add(scroll);
        panel.add(Box.createVerticalStrut(verticalGap));
        
        // ORANGE BUTTON
        JButton send = new JButton("Send Message \u2708"); // Added plane icon
        send.setFont(new Font("SansSerif", Font.BOLD, 18));
        send.setBackground(ORANGE);
        send.setForeground(Color.WHITE);
        send.setOpaque(true);
        send.setBorderPainted(false);
        send.setFocusPainted(false);
        send.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        send.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50)); 
        send.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        send.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "Your message has been sent!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE));

        panel.add(send);

        return panel;
    }

    // ------------------------------
    // RIGHT INFO & MAP PANEL
    // ------------------------------
    private JPanel buildInfoMapPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        Font headerFont = new Font("SansSerif", Font.BOLD, 22);
        
        // 1. Contact Information Header
        JLabel header = makeLabel("Contact Information", headerFont, DARK_BLUE_HEADER);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(header);
        panel.add(Box.createVerticalStrut(20));
        
        // 2. Info Items
        Font infoFont = new Font("SansSerif", Font.PLAIN, 16);
        panel.add(makeContactItem("Our Location", "123 Algerian Street, Algiers, Algeria", "📍", infoFont));
        panel.add(makeContactItem("Phone Number", "+213 123 456 789", "📞", infoFont));
        panel.add(makeContactItem("Email Address", "info@hsrestaurant.com", "📧", infoFont));
        panel.add(makeContactItem("Opening Hours", 
                "<html>Monday - Friday: 11:00 AM - 10:00 PM<br>Saturday - Sunday: 10:00 AM - 11:00 PM</html>", 
                "🕒", infoFont));
        
        panel.add(Box.createVerticalStrut(30));

        // 3. Map Placeholder
        JLabel map = new JLabel("Map would be displayed here", SwingConstants.CENTER);
        map.setPreferredSize(new Dimension(350, 200));
        map.setMinimumSize(new Dimension(300, 180));
        map.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200)); 
        map.setOpaque(true);
        map.setBackground(INFO_ICON_COLOR.brighter().brighter()); 
        map.setFont(new Font("SansSerif", Font.ITALIC, 14));
        map.setForeground(Color.GRAY.darker());
        map.setBorder(BorderFactory.createLineBorder(INFO_ICON_COLOR)); 
        map.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        panel.add(map);

        return panel;
    }

    private JPanel makeContactItem(String title, String content, String icon, Font f) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        item.setBackground(Color.WHITE);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60)); 

        // 1. Green Circle Panel (Icon Holder)
        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(INFO_ICON_COLOR);
                g2d.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            }
        };
        circlePanel.setOpaque(false);
        circlePanel.setPreferredSize(new Dimension(30, 30));
        circlePanel.setLayout(new GridBagLayout()); 
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        iconLabel.setForeground(Color.WHITE); 
        circlePanel.add(iconLabel); 

        // 2. Text Panel
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = makeLabel(title, new Font("SansSerif", Font.BOLD, 14), FORM_TEXT_COLOR.darker());
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel contentLabel = makeLabel(content, f, FORM_TEXT_COLOR);
        contentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(titleLabel);
        textPanel.add(contentLabel);
        
        // 3. Assemble Item
        item.add(circlePanel);
        item.add(textPanel);
        
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.add(item, BorderLayout.NORTH);
        wrapper.setBorder(new EmptyBorder(0, 0, 15, 0)); 
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70)); 

        return wrapper;
    }


    // ------------------------------
    // FOOTER (Fixed Layout: H&S | Spacer | Contact Us)
    // ------------------------------
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(DARK_BLUE_HEADER);
        footer.setBorder(new EmptyBorder(30, 40, 10, 40));

        // Using 3 columns to correctly push Contact Us to the far right.
        JPanel columns = new JPanel(new GridLayout(1, 3, 50, 0)); 
        columns.setBackground(DARK_BLUE_HEADER);
        
        // Column 1 (Left Edge): H&S Restaurant Info
        columns.add(createFooterInfo("H&S Restaurant", 
            "Experience authentic Algerian cuisine with traditional recipes and the freshest ingredients."));

        // Column 2 (Middle): Spacer. This column expands and pushes the third column right.
        JPanel spacer = new JPanel();
        spacer.setBackground(DARK_BLUE_HEADER);
        columns.add(spacer);
        
        // Column 3 (Right Edge): Contact Us (Moved back to the right)
        columns.add(createFooterContact("Contact Us", 
            "123 Algerian Street, Algiers, Algeria", 
            "+213 123 456 789", 
            "info@hsrestaurant.com"));
        
        footer.add(columns, BorderLayout.CENTER);

        // Copyright
        JLabel copyright = new JLabel("© 2025 H&S Restaurant. All rights reserved to douaa Bengaoua.", SwingConstants.CENTER);
        copyright.setForeground(Color.LIGHT_GRAY);
        copyright.setFont(new Font("SansSerif", Font.PLAIN, 12));
        copyright.setBorder(new EmptyBorder(20, 0, 0, 0));
        footer.add(copyright, BorderLayout.SOUTH);

        return footer;
    }
    
    // Footer Info column 
    private JPanel createFooterInfo(String title, String content) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(DARK_BLUE_HEADER);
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
        
        return p;
    }

    // Footer Contact column
    private JPanel createFooterContact(String title, String address, String phone, String email) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(DARK_BLUE_HEADER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = makeLabel(title, new Font("Serif", Font.BOLD, 18), Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(titleLabel);
        p.add(Box.createVerticalStrut(10));
        
        // Using correct icons for these items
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
}