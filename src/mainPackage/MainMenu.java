package mainPackage;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

public class MainMenu extends JFrame implements ActionListener {

    private static final long serialVersionUID = 1L;

    JButton btnBook, btnCancel, btnView, btnExit;
    private CardLayout cardLayout;
    private JPanel container;
    private BookFlightPanel bookingPanel;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            MainMenu frame = new MainMenu();
            frame.setVisible(true);
        });
    }

    public MainMenu() {

        setTitle("Airline Ticketing System");
        setSize(750, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        // Load image resource reliably from classpath (fallbacks to source path)
        String imagePath = "/mainPackage/AirplaneLogo.jpg"; // resource path
        java.net.URL imgUrl = getClass().getResource(imagePath);
        if (imgUrl != null) {
            ImageIcon appIcon = new ImageIcon(imgUrl);
            if (appIcon.getImage() != null) {
                setIconImage(appIcon.getImage());
            }
            Image img = appIcon.getImage().getScaledInstance(72, 48, Image.SCALE_SMOOTH);
            header.add(new JLabel(new ImageIcon(img)), BorderLayout.WEST);
        } else {
            // Fallback for running from IDE where resources may be in src/
            try {
                ImageIcon appIcon = new ImageIcon("src/mainPackage/AirplaneLogo.jpg");
                if (appIcon.getImage() != null) {
                    setIconImage(appIcon.getImage());
                }
                Image img = appIcon.getImage().getScaledInstance(72, 48, Image.SCALE_SMOOTH);
                header.add(new JLabel(new ImageIcon(img)), BorderLayout.WEST);
            } catch (Exception e) {
                System.out.println("Warning: Could not load logo");
            }
        }

        JLabel title = new JLabel("AIRLINE TICKETING SYSTEM");
        title.setFont(UITheme.TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Book • Manage • Fly");
        subtitle.setFont(UITheme.BODY);
        subtitle.setForeground(new Color(200, 215, 235));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(UITheme.NAVY);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(6));
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.CENTER);

        JPanel actionsWrap = new JPanel(new GridBagLayout());
        actionsWrap.setBackground(UITheme.LIGHT_BG);
        actionsWrap.setBorder(BorderFactory.createEmptyBorder(34, 34, 34, 34));

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        UITheme.styleCardPanel(actions, 28);
        actions.setMaximumSize(new java.awt.Dimension(320, Integer.MAX_VALUE));

        JLabel actionTitle = new JLabel("Choose an Action");
        actionTitle.setFont(UITheme.SECTION);
        actionTitle.setForeground(UITheme.TEXT_DARK);
        actionTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel actionHint = new JLabel("Book flights, review bookings, or cancel a ticket.");
        actionHint.setFont(UITheme.BODY);
        actionHint.setForeground(UITheme.TEXT_MUTED);
        actionHint.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnBook = new JButton("BOOK A FLIGHT");
        UITheme.stylePrimaryButton(btnBook);
        btnBook.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBook.addActionListener(this);

        btnCancel = new JButton("CANCEL TICKET");
        UITheme.styleSecondaryButton(btnCancel);
        btnCancel.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCancel.addActionListener(this);

        btnView = new JButton("VIEW FLIGHTS");
        UITheme.styleSecondaryButton(btnView);
        btnView.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnView.addActionListener(this);

        btnExit = new JButton("EXIT");
        UITheme.styleGhostButton(btnExit);
        btnExit.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnExit.addActionListener(this);

        actions.add(actionTitle);
        actions.add(Box.createVerticalStrut(6));
        actions.add(actionHint);
        actions.add(Box.createVerticalStrut(24));
        actions.add(btnBook);
        actions.add(Box.createVerticalStrut(16));
        actions.add(btnCancel);
        actions.add(Box.createVerticalStrut(16));
        actions.add(btnView);
        actions.add(Box.createVerticalStrut(18));
        actions.add(btnExit);

        panel.add(header, BorderLayout.NORTH);
        actionsWrap.add(actions);
        panel.add(actionsWrap, BorderLayout.CENTER);

        container.add(panel, "home");
        bookingPanel = new BookFlightPanel(this);
        container.add(bookingPanel, "booking");
        setContentPane(container);
        cardLayout.show(container, "home");
    }

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnBook) {
            startNewBooking();
        }

        if (e.getSource() == btnCancel) {
            CancelTicketSystem.showInFrame(this);
        }

        if (e.getSource() == btnView) {
            ViewFlightsSystem.showInFrame(this);
        }

        if (e.getSource() == btnExit) {
            System.exit(0);
        }
    }

    public void showPanel(String panelName) {
        cardLayout.show(container, panelName);
    }

    public void startNewBooking() {
        bookingPanel.startNewBooking();
        showPanel("booking");
        setState(JFrame.NORMAL);
        toFront();
    }

    public void startBookingFromFlight(String flightNo, String type, String destination, String date, String time) {
        bookingPanel.startBookingFromFlight(flightNo, type, destination, date, time);
        showPanel("booking");
        setState(JFrame.NORMAL);
        toFront();
    }

    public void showConfirmation(
            String bookingId,
            String flightNo,
            String destination,
            String date,
            String time,
            boolean twoWayTrip,
            String returnDate,
            String seat,
            String travelClass,
            String type,
            String passengerName,
            String passengerContact,
            String passengerEmail,
            int baggageCount,
            boolean insurance,
            String discountType,
            String discountCode,
            String paymentMethod,
            int passengerAge,
            double baseFare,
            double baggageFee,
            double insuranceFee,
            double discountAmount,
            double totalAmount) {

        String message =
            "✅ Booking Confirmed!\n\n" +
            "Booking ID: " + bookingId + "\n" +
            "Flight No: " + flightNo + "\n" +
            "Type: " + type + "\n" +
            "Destination: " + destination + "\n" +
            "Trip Type: " + (twoWayTrip ? "Two Way" : "One Way") + "\n" +
            "Departure Date: " + date + "\n" +
            "Return Date: " + (twoWayTrip ? returnDate : "N/A") + "\n" +
            "Time: " + time + "\n" +
            "Class: " + travelClass + "\n" +
            "Seat: " + seat + "\n" +
            "Passenger: " + passengerName + "\n" +
            "Age: " + passengerAge + "\n" +
            "Contact: " + passengerContact + "\n" +
            "Baggage: " + baggageCount + "\n" +
            "Insurance: " + (insurance ? "Yes" : "No") + "\n" +
            "Discount: " + discountType + "\n" +
            "ID Number: " + (discountCode.isEmpty() ? "N/A" : discountCode) + "\n" +
            "Payment: " + paymentMethod + "\n" +
            "Base Fare" + (twoWayTrip ? " (Two Way)" : "") + ": PHP " + String.format("%.2f", baseFare) + "\n" +
            "Baggage Fee: PHP " + String.format("%.2f", baggageFee) + "\n" +
            "Insurance Fee: PHP " + String.format("%.2f", insuranceFee) + "\n" +
            "Discount Amount: PHP " + String.format("%.2f", discountAmount) + "\n" +
            "Total Amount: PHP " + String.format("%.2f", totalAmount);

        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
        showTicketDialog(
                bookingId,
                flightNo,
                destination,
                date,
                time,
                twoWayTrip,
                returnDate,
                seat,
                travelClass,
                type,
                passengerName,
                passengerContact,
                passengerAge,
                baggageCount,
                insurance,
                discountType,
                discountCode,
                paymentMethod,
                totalAmount
        );
        showPanel("home");
    }

    private void showTicketDialog(
            String bookingId,
            String flightNo,
            String destination,
            String date,
            String time,
            boolean twoWayTrip,
            String returnDate,
            String seat,
            String travelClass,
            String type,
            String passengerName,
            String passengerContact,
            int passengerAge,
            int baggageCount,
            boolean insurance,
            String discountType,
            String discountCode,
            String paymentMethod,
            double totalAmount) {

        JDialog dialog = new JDialog(this, "Booking Ticket", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(buildBeautifulTicket(
                dialog,
                bookingId,
                flightNo,
                destination,
                date,
                time,
                twoWayTrip,
                returnDate,
                seat,
                travelClass,
                type,
                passengerName,
                passengerContact,
                passengerAge,
                baggageCount,
                insurance,
                discountType,
                discountCode,
                paymentMethod,
                totalAmount
        ));
        dialog.pack();
        dialog.setSize(760, 470);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JPanel buildBeautifulTicket(
            JDialog dialog,
            String bookingId,
            String flightNo,
            String destination,
            String date,
            String time,
            boolean twoWayTrip,
            String returnDate,
            String seat,
            String travelClass,
            String type,
            String passengerName,
            String passengerContact,
            int passengerAge,
            int baggageCount,
            boolean insurance,
            String discountType,
            String discountCode,
            String paymentMethod,
            double totalAmount) {

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(new Color(240, 248, 255));

        JPanel ticket = new JPanel(new BorderLayout());
        ticket.setPreferredSize(new Dimension(690, 400));
        ticket.setBackground(Color.WHITE);
        ticket.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel mainTitle = new JLabel("AIRLINE TICKET");
        mainTitle.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 22));
        mainTitle.setForeground(Color.WHITE);
        JLabel subTitle = new JLabel("BOARDING PASS");
        subTitle.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
        subTitle.setForeground(Color.WHITE);
        header.add(mainTitle, BorderLayout.WEST);
        header.add(subTitle, BorderLayout.EAST);
        ticket.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);

        JPanel mainData = new JPanel(new GridLayout(7, 2, 10, 4));
        mainData.setBackground(Color.WHITE);
        mainData.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        mainData.add(createTicketField("PASSENGER", passengerName));
        mainData.add(createTicketField("CLASS", travelClass));
        mainData.add(createTicketField("AGE", String.valueOf(passengerAge)));
        mainData.add(createTicketField("TYPE", type));
        mainData.add(createTicketField("CONTACT", passengerContact));
        mainData.add(createTicketField("DESTINATION", destination));
        mainData.add(createTicketField("SEAT", seat));
        mainData.add(createTicketField("FLIGHT", flightNo));
        mainData.add(createTicketField("TRIP", twoWayTrip ? "Two Way" : "One Way"));
        mainData.add(createTicketField("DEPARTURE", date));
        mainData.add(createTicketField("RETURN", twoWayTrip ? returnDate : "N/A"));
        mainData.add(createTicketField("TIME", time));
        mainData.add(createTicketField("PAYMENT", paymentMethod));
        mainData.add(createTicketField("TOTAL", "PHP " + String.format("%.2f", totalAmount)));

        JPanel stub = new JPanel(new GridLayout(10, 1, 2, 5));
        stub.setBackground(Color.WHITE);
        stub.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 2, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        stub.setPreferredSize(new Dimension(200, 220));
        stub.add(createStubField("NAME:", passengerName));
        stub.add(createStubField("DEPART:", date));
        stub.add(createStubField("RETURN:", twoWayTrip ? returnDate : "N/A"));
        stub.add(createStubField("TIME:", time));
        stub.add(createStubField("FROM:", "MANILA"));
        stub.add(createStubField("TO:", destination));
        stub.add(createStubField("SEAT:", seat));
        stub.add(createStubField("FLIGHT:", flightNo));
        stub.add(createStubField("BAGGAGE:", baggageCount == 0 ? "None" : baggageCount + " kg"));
        stub.add(createStubField("PAID:", "PHP " + String.format("%.2f", totalAmount)));

        body.add(mainData, BorderLayout.CENTER);
        body.add(stub, BorderLayout.EAST);
        ticket.add(body, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));
        JButton finishBtn = new JButton("Finish");
        UITheme.stylePrimaryButton(finishBtn);
        finishBtn.setPreferredSize(new Dimension(100, 32));
        finishBtn.addActionListener(e -> dialog.dispose());
        bottom.add(finishBtn);
        ticket.add(bottom, BorderLayout.SOUTH);

        wrapper.add(ticket);
        return wrapper;
    }

    private JPanel createTicketField(String label, String value) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBackground(Color.WHITE);
        JLabel l = new JLabel(label);
        l.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 10));
        l.setForeground(Color.GRAY);
        JLabel v = new JLabel(value == null || value.isEmpty() ? "N/A" : value);
        v.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 13));
        v.setForeground(Color.DARK_GRAY);
        panel.add(l);
        panel.add(v);
        return panel;
    }

    private JPanel createStubField(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        JLabel l = new JLabel(label);
        l.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 10));
        l.setForeground(Color.GRAY);
        JLabel v = new JLabel(value == null || value.isEmpty() ? "N/A" : value);
        v.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        v.setForeground(Color.DARK_GRAY);
        panel.add(l, BorderLayout.NORTH);
        panel.add(v, BorderLayout.CENTER);
        return panel;
    }
}
