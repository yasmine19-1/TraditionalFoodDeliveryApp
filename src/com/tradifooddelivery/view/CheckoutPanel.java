package com.tradifooddelivery.view;

import javax.swing.*;
import java.awt.*;
import com.tradifooddelivery.controller.CartController;

public class CheckoutPanel extends JPanel {

    private CardLayout cardLayout;
    private JPanel cardContainer;

    // Références passées depuis MainWindow
    private MainWindow mainWindow;
    private CartController cartController;

    // Constructeur ajouté pour correspondre à l'appel dans MainWindow
    public CheckoutPanel(MainWindow mainWindow, CartController cartController) {
        this.mainWindow = mainWindow;
        this.cartController = cartController;

        initUI();
    }

    // Optionnel : garder un constructeur sans paramètres si nécessaire
    public CheckoutPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Container des 3 pages
        cardLayout = new CardLayout();
        cardContainer = new JPanel(cardLayout);

        // Ajouter chaque page
        cardContainer.add(shippingPage(), "shipping");
        cardContainer.add(paymentPage(), "payment");
        cardContainer.add(confirmationPage(), "confirmation");

        add(cardContainer, BorderLayout.CENTER);

        // Page initiale
        cardLayout.show(cardContainer, "shipping");
    }

    // ------------------------- SHIPPING -------------------------
    private JPanel shippingPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(progressBar(1), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(7, 2, 15, 15));
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JTextField fn = new JTextField();
        JTextField ln = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();
        JTextField address = new JTextField();
        JTextField city = new JTextField();
        JTextField zip = new JTextField();

        form.add(new JLabel("First Name:"));
        form.add(fn);

        form.add(new JLabel("Last Name:"));
        form.add(ln);

        form.add(new JLabel("Email:"));
        form.add(email);

        form.add(new JLabel("Phone:"));
        form.add(phone);

        form.add(new JLabel("Address:"));
        form.add(address);

        form.add(new JLabel("City:"));
        form.add(city);

        form.add(new JLabel("Zip Code:"));
        form.add(zip);

        JButton next = new JButton("Continue to Payment");
        next.setBackground(new Color(70, 130, 255));
        next.setForeground(Color.WHITE);
        next.setFont(new Font("Arial", Font.BOLD, 16));

        next.addActionListener(e -> cardLayout.show(cardContainer, "payment"));

        JPanel actions = new JPanel();
        actions.add(next);

        panel.add(form, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    // ------------------------- PAYMENT -------------------------
    private JPanel paymentPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(progressBar(2), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 15, 15));
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JTextField cardName = new JTextField();
        JTextField cardNumber = new JTextField();
        JTextField exp = new JTextField();
        JTextField cvv = new JTextField();

        form.add(new JLabel("Cardholder Name:"));
        form.add(cardName);

        form.add(new JLabel("Card Number:"));
        form.add(cardNumber);

        form.add(new JLabel("Expiration (MM/YY):"));
        form.add(exp);

        form.add(new JLabel("CVV:"));
        form.add(cvv);

        JButton pay = new JButton("Confirm Payment");
        pay.setBackground(new Color(60, 180, 85));
        pay.setForeground(Color.WHITE);
        pay.setFont(new Font("Arial", Font.BOLD, 16));

        pay.addActionListener(e -> cardLayout.show(cardContainer, "confirmation"));

        JPanel actions = new JPanel();
        actions.add(pay);

        panel.add(form, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    // ------------------------- CONFIRMATION -------------------------
    private JPanel confirmationPage() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(progressBar(3), BorderLayout.NORTH);

        JLabel msg = new JLabel("Order Successfully Confirmed ✔", SwingConstants.CENTER);
        msg.setFont(new Font("Arial", Font.BOLD, 26));
        msg.setForeground(new Color(0, 150, 70));

        JLabel sub = new JLabel("Thank you for your purchase!", SwingConstants.CENTER);
        sub.setFont(new Font("Arial", Font.PLAIN, 18));
        sub.setForeground(Color.DARK_GRAY);

        JPanel content = new JPanel(new GridLayout(2, 1, 10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20));
        content.add(msg);
        content.add(sub);

        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    // ------------------------- PROGRESS BAR -------------------------
    private JPanel progressBar(int step) {
        JPanel bar = new JPanel(new GridLayout(1, 5));
        bar.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        bar.add(stepCircle(1, step >= 1, "Shipping"));
        bar.add(line(step >= 2));
        bar.add(stepCircle(2, step >= 2, "Payment"));
        bar.add(line(step == 3));
        bar.add(stepCircle(3, step == 3, "Confirmation"));

        return bar;
    }

    private JPanel stepCircle(int number, boolean active, String labelText) {
        JPanel p = new JPanel(new BorderLayout());

        JLabel circle = new JLabel(String.valueOf(number), SwingConstants.CENTER);
        circle.setOpaque(true);
        circle.setPreferredSize(new Dimension(40, 40));
        circle.setFont(new Font("Arial", Font.BOLD, 18));
        circle.setBackground(active ? new Color(70, 130, 255) : Color.LIGHT_GRAY);
        circle.setForeground(Color.WHITE);

        JLabel label = new JLabel(labelText, SwingConstants.CENTER);

        p.add(circle, BorderLayout.CENTER);
        p.add(label, BorderLayout.SOUTH);

        return p;
    }

    private JPanel line(boolean active) {
        JPanel p = new JPanel();
        p.setBackground(active ? new Color(70, 130, 255) : Color.LIGHT_GRAY);
        return p;
    }
}

