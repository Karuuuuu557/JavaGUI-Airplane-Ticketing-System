package mainPackage;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;

public class BookFlightPanel extends JPanel {

    private MainMenu mainFrame;

    private CardLayout cardLayout;
    private JPanel container;

    private String flightType      = "";
    private String selectedDestination = "";
    private String selectedSeat    = "";
    private String selectedClass   = "";
    private String selectedFlightNo  = "";
    private String selectedFlightDate = "";
    private String selectedDate    = "";
    private String returnDate = "";
    private String selectedTime    = "";
    private String bookingId      = "";
    private String passengerName = "";
    private int passengerAge = 0;
    private String passengerContact = "";
    private String passengerEmail = "";
    private int additionalBaggageCount = 0;
    private boolean travelInsurance = false;
    private String discountType = "None";
    private String discountCode = "";
    private boolean discountVerified = false;
    private String paymentMethod = "";
    private boolean bookingForToday = false;
    private boolean twoWayTrip = false;
    private double baseFare = 0.0;
    private double baggageFee = 0.0;
    private double insuranceFee = 0.0;
    private double discountAmount = 0.0;
    private double totalAmount = 0.0;
    private static final double DISCOUNT_RATE = 0.20;
    private List<String> selectedAvailableSeats = new ArrayList<String>();
    private Set<String> takenSeats = new HashSet<String>();

    private int dateAttempts = 0;
    private int seatAttempts = 0;

    private DefaultTableModel flightModel;
    private JTable flightTable;

    // =========================================
    // CONSTRUCTOR
    // =========================================
    public BookFlightPanel(MainMenu mainFrame) {
        this.mainFrame = mainFrame;

        cardLayout = new CardLayout();
        container  = new JPanel(cardLayout);

        container.add(flightTypePanel(),  "type");
        container.add(destinationPanel(), "dest");
        container.add(flightPanel(),      "flight");
        container.add(datePanel(),        "date");
        container.add(classPanel(),       "class");
        container.add(seatPanel(),        "seat");
        container.add(passengerPanel(),    "passenger");
        container.add(extrasPanel(),       "extras");
        container.add(paymentPanel(),      "payment");
        container.add(summaryPanel(),      "summary");

        setLayout(new BorderLayout());
        setBackground(UITheme.LIGHT_BG);
        add(container);

        cardLayout.show(container, "type");
    }

    // =========================================
    // HELPERS
    // =========================================
    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(220, 45));
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        UITheme.styleSecondaryButton(btn);
        return btn;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = createButton(text);
        UITheme.stylePrimaryButton(btn);
        return btn;
    }

    private JButton createGhostButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(220, 45));
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        UITheme.styleGhostButton(btn);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel makeFooter(JButton backBtn, JButton nextBtn) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 8));
        footer.setBackground(UITheme.LIGHT_BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        footer.setPreferredSize(new Dimension(0, 55));

        if (backBtn != null) footer.add(backBtn);
        if (nextBtn != null) footer.add(nextBtn);

        return footer;
    }

    private JPanel createCenterStage() {
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(UITheme.LIGHT_BG);
        center.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        return center;
    }

    private JPanel createContentCard(int width) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setMaximumSize(new Dimension(width, Integer.MAX_VALUE));
        UITheme.styleCardPanel(card, 24);
        return card;
    }

    private JLabel createStepTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(UITheme.TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        return title;
    }

    private JLabel createStepSubtitle(String text) {
        JLabel subtitle = new JLabel(text);
        subtitle.setFont(UITheme.BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        return subtitle;
    }

    private JPanel centeredRow(Component component) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        row.setBackground(UITheme.CARD_BG);
        row.add(component);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        return row;
    }

    private JButton createChoiceButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(140, 42));
        btn.setMaximumSize(new Dimension(140, 42));
        UITheme.styleSecondaryButton(btn);
        btn.setFont(new Font("Arial", Font.BOLD, 15));
        return btn;
    }

    private void setChoiceSelection(JButton yesBtn, JButton noBtn, boolean yesSelected) {
        if (yesSelected) {
            UITheme.stylePrimaryButton(yesBtn);
            UITheme.styleSecondaryButton(noBtn);
        } else {
            UITheme.styleSecondaryButton(yesBtn);
            UITheme.stylePrimaryButton(noBtn);
        }
    }

    private String getDiscountExample(String discountTypeValue) {
        if ("Student".equals(discountTypeValue)) {
            return "K12360407";
        }
        if ("Senior".equals(discountTypeValue)) {
            return "2026-1752-0004";
        }
        if ("PWD".equals(discountTypeValue)) {
            return "13-7604-000-0012345";
        }
        return "";
    }

    private String normalizeDiscountId(String discountTypeValue, String idNumber) {
        return idNumber == null ? "" : idNumber.trim();
    }

    private boolean validateDiscountId(String discountTypeValue, String idNumber, JLabel discountStatus, boolean showDialog) {
        if ("None".equals(discountTypeValue)) {
            discountVerified = true;
            discountCode = "";
            if (discountStatus != null) {
                discountStatus.setText("No discount selected.");
            }
            return true;
        }

        String normalizedId = normalizeDiscountId(discountTypeValue, idNumber);
        String example = getDiscountExample(discountTypeValue);
        boolean validId = false;

        if ("Student".equals(discountTypeValue)) {
            validId = normalizedId.matches("(?i)[a-z]\\d{8}");
        } else if ("Senior".equals(discountTypeValue)) {
            validId = normalizedId.matches("\\d{4}-\\d{4}-\\d{4}");
        } else if ("PWD".equals(discountTypeValue)) {
            validId = normalizedId.matches("\\d{2}-\\d{4}-\\d{3}-\\d{7}");
        }

        if (!validId) {
            discountVerified = false;
            if (discountStatus != null) {
                discountStatus.setText("Enter a valid " + discountTypeValue + " ID like " + example + ".");
            }
            if (showDialog) {
                JOptionPane.showMessageDialog(this, "Enter a valid " + discountTypeValue + " ID like " + example + ".");
            }
            return false;
        }

        discountVerified = true;
        discountCode = "Student".equals(discountTypeValue)
                ? normalizedId.toUpperCase(Locale.ROOT)
                : normalizedId;
        if (discountStatus != null) {
            discountStatus.setText(discountTypeValue + " ID verified.");
        }
        if (showDialog) {
            JOptionPane.showMessageDialog(this, discountTypeValue + " ID verified.");
        }
        return true;
    }

    public void startNewBooking() {
        flightType = "";
        selectedDestination = "";
        selectedSeat = "";
        selectedClass = "";
        selectedFlightNo = "";
        selectedFlightDate = "";
        selectedDate = "";
        returnDate = "";
        selectedTime = "";
        bookingId = "";
        passengerName = "";
        passengerAge = 0;
        passengerContact = "";
        passengerEmail = "";
        additionalBaggageCount = 0;
        travelInsurance = false;
        discountType = "None";
        discountCode = "";
        discountVerified = false;
        paymentMethod = "";
        bookingForToday = false;
        twoWayTrip = false;
        baseFare = 0.0;
        baggageFee = 0.0;
        insuranceFee = 0.0;
        discountAmount = 0.0;
        totalAmount = 0.0;
        selectedAvailableSeats.clear();
        takenSeats.clear();
        dateAttempts = 0;
        seatAttempts = 0;
        if (flightModel != null) {
            flightModel.setRowCount(0);
        }
        cardLayout.show(container, "type");
    }

    public void startBookingFromFlight(String flightNo, String type, String destination, String date, String time) {
        startNewBooking();
        selectedFlightNo = flightNo;
        flightType = type;
        selectedDestination = destination;
        selectedFlightDate = date;
        selectedDate = date;
        selectedTime = time;
        loadAvailableSeatsForSelectedFlight();
        cardLayout.show(container, "date");
    }

    private double getClassFare(String travelClass) {
        if ("Business".equalsIgnoreCase(travelClass)) {
            return 9800.0;
        }
        if ("First Class".equalsIgnoreCase(travelClass)) {
            return 18500.0;
        }
        return 3500.0;
    }

    private double getBaggageFee(int baggageKg) {
        switch (baggageKg) {
            case 10: return 2500.0;
            case 15: return 3000.0;
            case 20: return 3500.0;
            case 25: return 4000.0;
            case 30: return 4500.0;
            default: return 0.0;
        }
    }

    private void recomputeTotals() {
        baseFare = getClassFare(selectedClass) * (twoWayTrip ? 2 : 1);
        baggageFee = getBaggageFee(additionalBaggageCount);
        insuranceFee = travelInsurance ? 300.0 : 0.0;
        double subtotal = baseFare + baggageFee + insuranceFee;
        discountAmount = isEligibleDiscount(discountType) ? subtotal * DISCOUNT_RATE : 0.0;
        totalAmount = subtotal - discountAmount;
    }

    private boolean isEligibleDiscount(String type) {
        return "Student".equals(type) || "Senior".equals(type) || "PWD".equals(type);
    }

    private LocalDate getTodayDate() {
        return LocalDate.now(ZoneId.systemDefault());
    }

    private LocalDate getMinimumScheduledDate() {
        return getTodayDate().plusDays(7);
    }

    private LocalDate getDefaultScheduledDate() {
        LocalDate minimumScheduledDate = getMinimumScheduledDate();

        if (!selectedDate.isEmpty()) {
            LocalDate currentBookingDate = LocalDate.parse(selectedDate);
            if (!currentBookingDate.isBefore(minimumScheduledDate)) {
                return currentBookingDate;
            }
        }

        if (!selectedFlightDate.isEmpty()) {
            LocalDate flightDate = LocalDate.parse(selectedFlightDate);
            if (!flightDate.isBefore(minimumScheduledDate)) {
                return flightDate;
            }
        }

        return minimumScheduledDate;
    }

    private LocalDate getDefaultReturnDate(LocalDate departureDate) {
        LocalDate minimumReturnDate = departureDate.plusDays(1);
        if (!returnDate.isEmpty()) {
            LocalDate currentReturnDate = LocalDate.parse(returnDate);
            if (!currentReturnDate.isBefore(minimumReturnDate)) {
                return currentReturnDate;
            }
        }
        return minimumReturnDate.plusDays(6);
    }

    private boolean isSeatTaken(String seat) {
        return takenSeats.contains(seat.toUpperCase(Locale.ROOT));
    }

    private boolean isSeatTakenInDatabase(String seat) {
        if (selectedFlightNo.isEmpty() || selectedDate.isEmpty()) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM bookings " +
                "WHERE flight_no = ? AND travel_date = ? AND seat_no = ? " +
                "AND (status IS NULL OR UPPER(status) <> 'CANCELED')";
        try (Connection conn = JDBC.getConnection()) {
            if (conn == null) {
                return false;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, selectedFlightNo);
                stmt.setDate(2, java.sql.Date.valueOf(selectedDate));
                stmt.setString(3, seat);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to validate selected seat:\n" + e.getMessage());
        }
        return false;
    }

    // =========================================
    // STEP 1 : FLIGHT TYPE
    // =========================================
    private JPanel flightTypePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        JPanel center = createCenterStage();
        JPanel card = createContentCard(420);

        JLabel title = createStepTitle("Select Flight Type");
        JLabel subtitle = createStepSubtitle("Start by choosing whether this trip is domestic or international.");

        JButton domesticBtn      = createButton("🏠  Domestic");
        JButton internationalBtn = createButton("✈  International");

        domesticBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        internationalBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        domesticBtn.addActionListener(e -> {
            flightType = "Domestic";
            cardLayout.show(container, "dest");
        });

        internationalBtn.addActionListener(e -> {
            flightType = "International";
            cardLayout.show(container, "dest");
        });

        center.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));
        card.add(domesticBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(internationalBtn);
        center.add(card);
        center.add(Box.createVerticalGlue());

        JPanel footer = makeFooter(null, null);
        JButton backBtn = createGhostButton("← Back to Home");
        backBtn.addActionListener(e -> mainFrame.showPanel("home"));
        footer.add(backBtn, BorderLayout.WEST);

        panel.add(center, BorderLayout.CENTER);
        panel.add(footer,  BorderLayout.SOUTH);
        return panel;
    }

    // =========================================
    // STEP 2 : DESTINATION
    // =========================================
    private JPanel destinationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        JPanel center = createCenterStage();
        JPanel card = createContentCard(420);

        JLabel title = createStepTitle("Select Destination");
        JLabel subtitle = createStepSubtitle("Choose one of the available routes for the selected flight type.");

        JPanel buttonPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        buttonPanel.setBackground(UITheme.CARD_BG);
        buttonPanel.setMaximumSize(new Dimension(250, 280));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btn1 = createButton("Destination 1");
        JButton btn2 = createButton("Destination 2");
        JButton btn3 = createButton("Destination 3");
        JButton btn4 = createButton("Destination 4");
        JButton btn5 = createButton("Destination 5");

        JButton[] buttons = {btn1, btn2, btn3, btn4, btn5};

        for (JButton btn : buttons) {
            btn.addActionListener(e -> {
                selectedDestination = btn.getText();
                loadFlights();
                cardLayout.show(container, "flight");
            });
            buttonPanel.add(btn);
        }

        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                String[] domestic      = {"Cebu", "Davao", "Iloilo", "Palawan", "Bacolod"};
                String[] international = {"Tokyo", "Seoul", "Singapore", "Dubai", "Hong Kong"};
                String[] names = flightType.equals("Domestic") ? domestic : international;
                for (int i = 0; i < buttons.length; i++) {
                    buttons[i].setText(names[i]);
                }
            }
        });

        center.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        card.add(buttonPanel);
        center.add(card);
        center.add(Box.createVerticalGlue());

        JButton backBtn = createGhostButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(container, "type"));

        JPanel footer = makeFooter(backBtn, null);
        panel.add(center, BorderLayout.CENTER);
        panel.add(footer,  BorderLayout.SOUTH);
        return panel;
    }

    // =========================================
    // STEP 3 : FLIGHT TABLE
    // =========================================
    private JPanel flightPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);
        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                loadFlights();
            }
        });

        String[] cols = {"Flight No", "Destination", "Date", "Time", "Seats"};
        flightModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        flightTable = new JTable(flightModel);
        UITheme.styleTable(flightTable);
        flightTable.setRowHeight(32);
        flightTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(flightTable);
        UITheme.styleScrollPane(scroll);

        JPanel center = createCenterStage();
        JPanel card = createContentCard(620);
        JLabel title = createStepTitle("Available Flights");
        JLabel subtitle = createStepSubtitle("Pick a departure that matches your route, date, and seat availability.");

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(18));
        card.add(scroll);
        center.add(Box.createVerticalGlue());
        center.add(card);
        center.add(Box.createVerticalGlue());

        JButton backBtn = createGhostButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(container, "dest"));

        JButton next = createPrimaryButton("Next →");
        next.addActionListener(e -> {
            int row = flightTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a flight.");
                return;
            }
            selectedFlightNo = String.valueOf(flightModel.getValueAt(row, 0));
            selectedFlightDate = (String) flightModel.getValueAt(row, 2);
            selectedDate     = selectedFlightDate;
            selectedTime     = (String) flightModel.getValueAt(row, 3);
            loadAvailableSeatsForSelectedFlight();
            cardLayout.show(container, "date");
        });

        JPanel footer = makeFooter(backBtn, next);
        panel.add(center, BorderLayout.CENTER);
        panel.add(footer,  BorderLayout.SOUTH);
        return panel;
    }

    private void loadFlights() {
        flightModel.setRowCount(0);
        if (selectedDestination.isEmpty() || flightType.isEmpty()) {
            return;
        }

        String sql = "SELECT flight_no, destination, " +
                     "DATE_FORMAT(flight_date, '%Y-%m-%d') AS flight_date, " +
                     "TIME_FORMAT(flight_time, '%h:%i %p') AS flight_time, " +
                     "available_seats " +
                     "FROM flights " +
                     "WHERE destination = ? AND flight_type = ? AND flight_date >= CURRENT_DATE " +
                     "ORDER BY flight_date, flight_time, flight_no";

        try (Connection conn = JDBC.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this,
                        "Unable to connect to the database.\nPlease check MySQL and your credentials.");
                return;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, selectedDestination);
                stmt.setString(2, flightType);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String seatsCsv = rs.getString("available_seats");
                        int seatsCount = countSeatCapacity(seatsCsv);
                        int bookedSeats = countBookedSeats(
                                conn,
                                rs.getString("flight_no"),
                                rs.getString("flight_date")
                        );
                        int remainingSeats = Math.max(seatsCount - bookedSeats, 0);

                        if (remainingSeats <= 0) {
                            continue;
                        }

                        flightModel.addRow(new Object[]{
                                rs.getString("flight_no"),
                                rs.getString("destination"),
                                rs.getString("flight_date"),
                                rs.getString("flight_time"),
                                remainingSeats
                        });
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load flights from the database:\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    // =========================================
    // STEP 4 : DATE SELECTION
    // =========================================
    private JPanel datePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        JPanel center = createCenterStage();
        JPanel card = createContentCard(560);

        JLabel title = createStepTitle("Book For Today or Scheduled");
        JLabel subtitle = createStepSubtitle("Choose your trip type and travel date.");

        JPanel togglePanel = new JPanel(new GridLayout(1, 2, 0, 0));
        togglePanel.setMaximumSize(new Dimension(320, 40));
        togglePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        togglePanel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JButton todayBtn = new JButton("Today");
        JButton scheduledBtn = new JButton("Scheduled");

        todayBtn.setFont(UITheme.BODY);
        scheduledBtn.setFont(UITheme.BODY);
        todayBtn.setFocusPainted(false);
        scheduledBtn.setFocusPainted(false);
        todayBtn.setBackground(Color.WHITE);
        todayBtn.setForeground(UITheme.TEXT_MUTED);
        todayBtn.setBorderPainted(false);
        scheduledBtn.setBackground(UITheme.BLUE);
        scheduledBtn.setForeground(Color.WHITE);
        scheduledBtn.setBorderPainted(false);

        JPanel tripPanel = new JPanel(new GridLayout(1, 2, 0, 0));
        tripPanel.setMaximumSize(new Dimension(320, 40));
        tripPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        tripPanel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JButton oneWayBtn = new JButton("One Way");
        JButton twoWayBtn = new JButton("Two Way");
        oneWayBtn.setFont(UITheme.BODY);
        twoWayBtn.setFont(UITheme.BODY);
        oneWayBtn.setFocusPainted(false);
        twoWayBtn.setFocusPainted(false);
        oneWayBtn.setBorderPainted(false);
        twoWayBtn.setBorderPainted(false);
        tripPanel.add(oneWayBtn);
        tripPanel.add(twoWayBtn);

        togglePanel.add(todayBtn);
        togglePanel.add(scheduledBtn);

        JLabel tripLabel = new JLabel("Trip Type");
        tripLabel.setFont(UITheme.LABEL);
        tripLabel.setForeground(UITheme.TEXT_DARK);
        tripLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel dateModeLabel = new JLabel("Departure Option");
        dateModeLabel.setFont(UITheme.LABEL);
        dateModeLabel.setForeground(UITheme.TEXT_DARK);
        dateModeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel depLabel = new JLabel("Scheduled Departure Date");
        depLabel.setFont(UITheme.LABEL);
        depLabel.setForeground(UITheme.TEXT_DARK);
        depLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        SpinnerDateModel depModel = new SpinnerDateModel();
        JSpinner depSpinner = new JSpinner(depModel);
        JSpinner.DateEditor depEditor = new JSpinner.DateEditor(depSpinner, "yyyy-MM-dd");
        depSpinner.setEditor(depEditor);
        depSpinner.setMaximumSize(new Dimension(320, 40));
        depSpinner.setAlignmentX(Component.CENTER_ALIGNMENT);
        UITheme.styleSpinner(depSpinner);

        JLabel returnLabel = new JLabel("Return Date");
        returnLabel.setFont(UITheme.LABEL);
        returnLabel.setForeground(UITheme.TEXT_DARK);
        returnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        SpinnerDateModel returnModel = new SpinnerDateModel();
        JSpinner returnSpinner = new JSpinner(returnModel);
        JSpinner.DateEditor returnEditor = new JSpinner.DateEditor(returnSpinner, "yyyy-MM-dd");
        returnSpinner.setEditor(returnEditor);
        returnSpinner.setMaximumSize(new Dimension(320, 40));
        returnSpinner.setAlignmentX(Component.CENTER_ALIGNMENT);
        UITheme.styleSpinner(returnSpinner);

        final boolean[] scheduledBooking = {true};
        final boolean[] roundTrip = {false};
        final JLabel selectedFlightLabel = createStepSubtitle("");
        selectedFlightLabel.setForeground(UITheme.TEXT_DARK);
        final JLabel selectedTravelLabel = createStepSubtitle("");
        selectedTravelLabel.setForeground(UITheme.TEXT_MUTED);

        Runnable refreshTravelLabel = () -> {
            LocalDate spinnerDate = ((java.util.Date) depSpinner.getValue()).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate travelDate = scheduledBooking[0] ? spinnerDate : getTodayDate();
            LocalDate currentReturnDate = ((java.util.Date) returnSpinner.getValue()).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();

            if (scheduledBooking[0]) {
                selectedTravelLabel.setText(roundTrip[0]
                        ? "Departure: " + travelDate + " | Return: " + currentReturnDate
                        : "Scheduled travel date: " + travelDate);
            } else {
                selectedTravelLabel.setText(roundTrip[0]
                        ? "Departure: Today (" + travelDate + ") | Return: " + currentReturnDate
                        : "Travel date: Today (" + travelDate + ")");
            }
        };

        Runnable updateTripSelectionMode = () -> {
            if (roundTrip[0]) {
                UITheme.styleSecondaryButton(oneWayBtn);
                UITheme.stylePrimaryButton(twoWayBtn);
                returnLabel.setVisible(true);
                returnSpinner.setVisible(true);
            } else {
                UITheme.stylePrimaryButton(oneWayBtn);
                UITheme.styleSecondaryButton(twoWayBtn);
                returnLabel.setVisible(false);
                returnSpinner.setVisible(false);
            }
            refreshTravelLabel.run();
        };

        Runnable updateDateSelectionMode = () -> {
            if (scheduledBooking[0]) {
                scheduledBtn.setBackground(UITheme.BLUE);
                scheduledBtn.setForeground(Color.WHITE);
                todayBtn.setBackground(Color.WHITE);
                todayBtn.setForeground(UITheme.TEXT_MUTED);
                depLabel.setVisible(true);
                depSpinner.setVisible(true);
            } else {
                todayBtn.setBackground(UITheme.BLUE);
                todayBtn.setForeground(Color.WHITE);
                scheduledBtn.setBackground(Color.WHITE);
                scheduledBtn.setForeground(UITheme.TEXT_MUTED);
                depLabel.setVisible(false);
                depSpinner.setVisible(false);
            }
            refreshTravelLabel.run();
        };

        Runnable refreshDateStep = () -> {
            LocalDate displayDate = getDefaultScheduledDate();
            depSpinner.setValue(java.sql.Date.valueOf(displayDate));
            returnSpinner.setValue(java.sql.Date.valueOf(getDefaultReturnDate(displayDate)));
            scheduledBooking[0] = !bookingForToday;
            roundTrip[0] = twoWayTrip;
            updateDateSelectionMode.run();
            updateTripSelectionMode.run();

            String flightTimeText = (selectedTime == null || selectedTime.isEmpty()) ? "Not set" : selectedTime;
            String flightNoText = selectedFlightNo.isEmpty() ? "Not set" : selectedFlightNo;
            selectedFlightLabel.setText("Selected flight: " + flightNoText + " at " + flightTimeText);
            refreshTravelLabel.run();
        };

        depSpinner.addChangeListener(e -> {
            LocalDate departurePreview = ((java.util.Date) depSpinner.getValue()).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate currentReturnDate = ((java.util.Date) returnSpinner.getValue()).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            if (roundTrip[0] && !currentReturnDate.isAfter(departurePreview)) {
                returnSpinner.setValue(java.sql.Date.valueOf(getDefaultReturnDate(departurePreview)));
            }
            if (scheduledBooking[0]) {
                refreshTravelLabel.run();
            }
        });
        returnSpinner.addChangeListener(e -> refreshTravelLabel.run());

        todayBtn.addActionListener(e -> {
            scheduledBooking[0] = false;
            updateDateSelectionMode.run();
        });

        scheduledBtn.addActionListener(e -> {
            scheduledBooking[0] = true;
            updateDateSelectionMode.run();
        });
        oneWayBtn.addActionListener(e -> {
            roundTrip[0] = false;
            updateTripSelectionMode.run();
        });
        twoWayBtn.addActionListener(e -> {
            roundTrip[0] = true;
            LocalDate departurePreview = scheduledBooking[0]
                    ? ((java.util.Date) depSpinner.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                    : getTodayDate();
            LocalDate currentReturnDate = ((java.util.Date) returnSpinner.getValue()).toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            if (!currentReturnDate.isAfter(departurePreview)) {
                returnSpinner.setValue(java.sql.Date.valueOf(getDefaultReturnDate(departurePreview)));
            }
            updateTripSelectionMode.run();
        });

        JButton backBtn = createGhostButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(container, "flight"));

        JButton next = createPrimaryButton("Next →");
        next.addActionListener(e -> {
            LocalDate today = getTodayDate();
            LocalDate chosenDate = today;

            if (scheduledBooking[0]) {
                java.util.Date spinnerDate = (java.util.Date) depSpinner.getValue();
                chosenDate = spinnerDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                LocalDate minimumScheduledDate = getMinimumScheduledDate();

                if (chosenDate.isBefore(minimumScheduledDate)) {
                    dateAttempts++;
                    String msg = dateAttempts >= 3
                            ? "3 invalid attempts. Returning to start."
                            : "Date invalid. Scheduled bookings must be on or after " + minimumScheduledDate + ". (Attempt " + dateAttempts + "/3)";
                    JOptionPane.showMessageDialog(this, msg);
                    if (dateAttempts >= 3) {
                        dateAttempts = 0;
                        cardLayout.show(container, "type");
                    }
                    return;
                }
            }

            String selectedReturnDate = "";
            if (roundTrip[0]) {
                LocalDate chosenReturnDate = ((java.util.Date) returnSpinner.getValue()).toInstant()
                        .atZone(ZoneId.systemDefault()).toLocalDate();
                if (!chosenReturnDate.isAfter(chosenDate)) {
                    JOptionPane.showMessageDialog(this, "Return date must be after the departure date.");
                    return;
                }
                selectedReturnDate = chosenReturnDate.toString();
            }

            bookingForToday = !scheduledBooking[0];
            twoWayTrip = roundTrip[0];
            selectedDate = chosenDate.toString();
            returnDate = selectedReturnDate;
            loadAvailableSeatsForSelectedFlight();
            dateAttempts = 0;
            cardLayout.show(container, "class");
        });

        center.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(10));
        card.add(selectedFlightLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(selectedTravelLabel);
        card.add(Box.createVerticalStrut(22));
        card.add(tripLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(centeredRow(tripPanel));
        card.add(Box.createVerticalStrut(16));
        card.add(dateModeLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(centeredRow(togglePanel));
        card.add(Box.createVerticalStrut(18));
        card.add(depLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(depSpinner);
        card.add(Box.createVerticalStrut(12));
        card.add(returnLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(returnSpinner);
        center.add(card);
        center.add(Box.createVerticalGlue());

        JPanel footer = makeFooter(backBtn, next);
        panel.add(center, BorderLayout.CENTER);
        panel.add(footer,  BorderLayout.SOUTH);
        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                refreshDateStep.run();
            }
        });
        refreshDateStep.run();
        return panel;
    }

    // =========================================
    // STEP 5 : CLASS SELECTION
    // =========================================
    private JPanel classPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        JPanel center = createCenterStage();
        JPanel cardWrap = createContentCard(430);

        JLabel title = createStepTitle("Select Class");
        JLabel subtitle = createStepSubtitle("Choose the fare class that fits your trip and budget.");

        cardWrap.add(title);
        cardWrap.add(Box.createVerticalStrut(6));
        cardWrap.add(subtitle);
        cardWrap.add(Box.createVerticalStrut(22));

        String[][] classes = {
            {"Economy",    "PHP 3,500"},
            {"Business",   "PHP 9,800"},
            {"First Class","PHP 18,500"}
        };

        for (String[] cls : classes) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(UITheme.CARD_BG);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
            ));
            card.setMaximumSize(new Dimension(320, 56));
            card.setAlignmentX(Component.CENTER_ALIGNMENT);
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel nameLabel  = new JLabel(cls[0]);
            JLabel priceLabel = new JLabel(cls[1]);
            nameLabel.setFont(UITheme.BUTTON);
            priceLabel.setFont(UITheme.BODY);
            priceLabel.setForeground(UITheme.TEXT_MUTED);

            card.add(nameLabel,  BorderLayout.WEST);
            card.add(priceLabel, BorderLayout.EAST);

            card.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    selectedClass = cls[0];
                    cardLayout.show(container, "seat");
                }
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    card.setBackground(new Color(240, 246, 255));
                }
                public void mouseExited(java.awt.event.MouseEvent e) {
                    card.setBackground(UITheme.CARD_BG);
                }
            });

            cardWrap.add(card);
            cardWrap.add(Box.createVerticalStrut(10));
        }

        JButton backBtn = createGhostButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(container, "date"));

        JPanel footer = makeFooter(backBtn, null);

        center.add(Box.createVerticalGlue());
        center.add(cardWrap);
        center.add(Box.createVerticalGlue());

        panel.add(center, BorderLayout.CENTER);
        panel.add(footer,  BorderLayout.SOUTH);
        return panel;
    }

    // =========================================
    // STEP 6 : SEAT MAP
    // =========================================
    private JPanel seatPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        JPanel center = createCenterStage();
        JPanel card = createContentCard(500);

        JLabel title = createStepTitle("Select Your Seat");
        JLabel subtitle = createStepSubtitle("The seat map adjusts to the selected flight's available seats.");

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        legend.setBackground(UITheme.CARD_BG);
        legend.add(makeLegendItem("Available",  new Color(192, 221, 151)));
        legend.add(makeLegendItem("Taken",      new Color(247, 193, 193)));
        legend.add(makeLegendItem("Selected",   new Color(24, 95, 165)));

        JPanel seatGridHolder = new JPanel(new BorderLayout());
        seatGridHolder.setBackground(UITheme.CARD_BG);
        seatGridHolder.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                rebuildSeatGrid(seatGridHolder);
            }
        });

        JButton backBtn = createGhostButton("← Back");
        backBtn.addActionListener(e -> {
            selectedSeat = "";
            cardLayout.show(container, "class");
        });

        JButton confirmBtn = createPrimaryButton("Next →");
        confirmBtn.setPreferredSize(new Dimension(200, 45));
        confirmBtn.addActionListener(e -> {
            if (selectedSeat.isEmpty()) {
                seatAttempts++;
                String msg = seatAttempts >= 3
                        ? "3 invalid attempts. Returning to start."
                        : "Please select a seat first. (Attempt " + seatAttempts + "/3)";
                JOptionPane.showMessageDialog(this, msg);
                if (seatAttempts >= 3) { seatAttempts = 0; cardLayout.show(container, "type"); }
                return;
            }

             if (isSeatTakenInDatabase(selectedSeat)) {
                 JOptionPane.showMessageDialog(this, "Seat is already taken. Please pick another seat.");
                 selectedSeat = "";
                 loadAvailableSeatsForSelectedFlight();
                 rebuildSeatGrid(seatGridHolder);
                 return;
             }

            seatAttempts = 0;
            cardLayout.show(container, "passenger");
        });

        JPanel footer = makeFooter(backBtn, confirmBtn);
        center.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(16));
        card.add(legend);
        card.add(Box.createVerticalStrut(12));
        card.add(seatGridHolder);
        center.add(card);
        center.add(Box.createVerticalGlue());

        panel.add(center, BorderLayout.CENTER);
        panel.add(footer,   BorderLayout.SOUTH);
        return panel;
    }

    private JPanel passengerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        JPanel center = createCenterStage();
        JPanel card = createContentCard(440);

        JLabel title = createStepTitle("Passenger Details");
        JLabel subtitle = createStepSubtitle("Enter the traveler information exactly as it should appear on the booking.");

        JTextField nameField = new JTextField(18);
        JTextField ageField = new JTextField(18);
        JTextField contactField = new JTextField(18);
        UITheme.styleTextField(nameField);
        UITheme.styleTextField(ageField);
        UITheme.styleTextField(contactField);

        JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
        form.setBackground(UITheme.CARD_BG);
        form.setMaximumSize(new Dimension(340, 180));
        form.setAlignmentX(Component.CENTER_ALIGNMENT);

        form.add(labeledField("Full Name (LN,FN,MI)", nameField));
        form.add(labeledField("Age", ageField));
        form.add(labeledField("Phone Number", contactField));

        JButton backBtn = createGhostButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(container, "seat"));

        JButton nextBtn = createPrimaryButton("Next →");
        nextBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();
            String contact = contactField.getText().trim();

            if (name.isEmpty() || ageText.isEmpty() || contact.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please complete all passenger details.");
                return;
            }

            if (!ageText.matches("\\d{1,3}")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid passenger age.");
                return;
            }

            passengerName = name;
            passengerAge = Integer.parseInt(ageText);
            passengerContact = contact;
            passengerEmail = "";
            cardLayout.show(container, "extras");
        });

        center.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(22));
        card.add(form);
        center.add(card);
        center.add(Box.createVerticalGlue());

        JPanel footer = makeFooter(backBtn, nextBtn);
        panel.add(center, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel extrasPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        JPanel center = createCenterStage();
        JPanel card = createContentCard(600);

        JLabel title = createStepTitle("Additional Options");
        JLabel subtitle = createStepSubtitle("Add baggage, insurance, and discount ID details before payment.");

        JSpinner baggageSpinner = new JSpinner(new SpinnerNumberModel(10, 10, 30, 5));
        JComboBox<String> discountBox = new JComboBox<String>(new String[]{"None", "Student", "Senior", "PWD"});
        JTextField discountField = new JTextField(22);
        JLabel discountStatus = new JLabel("ID verification pending.");

        JButton baggageYesBtn = createChoiceButton("Yes");
        JButton baggageNoBtn = createChoiceButton("No");
        JButton insuranceYesBtn = createChoiceButton("Yes");
        JButton insuranceNoBtn = createChoiceButton("No");

        final boolean[] hasBaggage = {false};
        final boolean[] hasInsurance = {false};

        UITheme.styleComboBox(discountBox);
        baggageSpinner.setPreferredSize(new Dimension(360, 40));
        baggageSpinner.setMaximumSize(new Dimension(360, 40));
        discountBox.setPreferredSize(new Dimension(360, 40));
        discountBox.setMaximumSize(new Dimension(360, 40));
        discountField.setPreferredSize(new Dimension(360, 40));
        discountField.setMaximumSize(new Dimension(360, 40));
        UITheme.styleSpinner(baggageSpinner);
        UITheme.styleTextField(discountField);
        discountStatus.setFont(UITheme.BODY);
        discountStatus.setForeground(UITheme.TEXT_MUTED);
        JLabel discountExampleLabel = new JLabel();
        discountExampleLabel.setFont(UITheme.BODY);
        discountExampleLabel.setForeground(UITheme.TEXT_MUTED);
        Font defaultDiscountFont = discountField.getFont();
        Font italicDiscountFont = defaultDiscountFont.deriveFont(Font.ITALIC);
        JLabel baggageSpinnerLabel = new JLabel();
        baggageSpinnerLabel.setFont(UITheme.LABEL);
        baggageSpinnerLabel.setForeground(UITheme.TEXT_DARK);

        Runnable updateBaggageFeeLabel = () -> {
            int baggageKg = ((Integer) baggageSpinner.getValue()).intValue();
            double fee = hasBaggage[0] ? getBaggageFee(baggageKg) : 0.0;
            baggageSpinnerLabel.setText(
                    "Extra Baggage (" + baggageKg + " kg) - Additional fee: PHP " +
                    String.format("%.2f", fee)
            );
        };

        baggageSpinner.setEnabled(false);
        setChoiceSelection(baggageYesBtn, baggageNoBtn, false);
        setChoiceSelection(insuranceYesBtn, insuranceNoBtn, false);
        updateBaggageFeeLabel.run();

        baggageYesBtn.addActionListener(e -> {
            hasBaggage[0] = true;
            baggageSpinner.setEnabled(true);
            setChoiceSelection(baggageYesBtn, baggageNoBtn, true);
            updateBaggageFeeLabel.run();
        });
        baggageNoBtn.addActionListener(e -> {
            hasBaggage[0] = false;
            baggageSpinner.setEnabled(false);
            baggageSpinner.setValue(Integer.valueOf(10));
            setChoiceSelection(baggageYesBtn, baggageNoBtn, false);
            updateBaggageFeeLabel.run();
        });
        baggageSpinner.addChangeListener(e -> updateBaggageFeeLabel.run());

        insuranceYesBtn.addActionListener(e -> {
            hasInsurance[0] = true;
            setChoiceSelection(insuranceYesBtn, insuranceNoBtn, true);
        });
        insuranceNoBtn.addActionListener(e -> {
            hasInsurance[0] = false;
            setChoiceSelection(insuranceYesBtn, insuranceNoBtn, false);
        });

        JButton verifyBtn = createGhostButton("Verify ID Number");
        Runnable clearDiscountPlaceholder = () -> {
            if (Boolean.TRUE.equals(discountField.getClientProperty("placeholderActive"))) {
                discountField.setText("");
                discountField.putClientProperty("placeholderActive", Boolean.FALSE);
                discountField.setFont(defaultDiscountFont);
                discountField.setForeground(UITheme.TEXT_DARK);
            }
        };
        Runnable restoreDiscountPlaceholder = () -> {
            String selectedDiscountType = String.valueOf(discountBox.getSelectedItem());
            String example = getDiscountExample(selectedDiscountType);
            if ("None".equals(selectedDiscountType) || !discountField.getText().trim().isEmpty()) {
                return;
            }
            discountField.setText(example);
            discountField.putClientProperty("placeholderActive", Boolean.TRUE);
            discountField.setFont(italicDiscountFont);
            discountField.setForeground(UITheme.TEXT_MUTED);
        };
        Runnable updateDiscountInputMode = () -> {
            String selectedDiscountType = String.valueOf(discountBox.getSelectedItem());
            boolean requiresId = !"None".equals(selectedDiscountType);
            String example = getDiscountExample(selectedDiscountType);

            discountField.setEnabled(requiresId);
            verifyBtn.setEnabled(requiresId);
            discountVerified = "None".equals(selectedDiscountType);
            discountCode = "";

            if (!requiresId) {
                discountField.setText("");
                discountField.putClientProperty("placeholderActive", Boolean.FALSE);
                discountField.setFont(defaultDiscountFont);
                discountField.setForeground(UITheme.TEXT_DARK);
                discountExampleLabel.setText("<html><i>No ID required.</i></html>");
                discountStatus.setText("No discount selected.");
                return;
            }

            discountField.setText(example);
            discountField.putClientProperty("placeholderActive", Boolean.TRUE);
            discountField.setFont(italicDiscountFont);
            discountField.setForeground(UITheme.TEXT_MUTED);
            discountExampleLabel.setText("<html><i>e.g. " + example + "</i></html>");
            discountStatus.setText("ID verification pending.");
        };

        discountBox.addActionListener(e -> updateDiscountInputMode.run());
        discountField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                clearDiscountPlaceholder.run();
            }

            public void focusLost(FocusEvent e) {
                restoreDiscountPlaceholder.run();
            }
        });
        verifyBtn.addActionListener(e -> {
            if (Boolean.TRUE.equals(discountField.getClientProperty("placeholderActive"))) {
                String selectedDiscountType = String.valueOf(discountBox.getSelectedItem());
                discountVerified = false;
                discountCode = "";
                discountStatus.setText("Enter your " + selectedDiscountType + " ID number first.");
                JOptionPane.showMessageDialog(this, "Enter your " + selectedDiscountType + " ID number first.");
                return;
            }
            validateDiscountId(
                String.valueOf(discountBox.getSelectedItem()),
                discountField.getText().trim(),
                discountStatus,
                true
            );
        });

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UITheme.CARD_BG);
        form.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));
        form.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel baggageButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        baggageButtons.setBackground(UITheme.CARD_BG);
        baggageButtons.setMaximumSize(new Dimension(320, 42));
        baggageButtons.add(baggageYesBtn);
        baggageButtons.add(baggageNoBtn);
        JPanel insuranceButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        insuranceButtons.setBackground(UITheme.CARD_BG);
        insuranceButtons.setMaximumSize(new Dimension(320, 42));
        insuranceButtons.add(insuranceYesBtn);
        insuranceButtons.add(insuranceNoBtn);
        JPanel baggageSpinnerField = new JPanel(new BorderLayout(0, 4));
        baggageSpinnerField.setBackground(UITheme.CARD_BG);
        baggageSpinnerField.add(baggageSpinnerLabel, BorderLayout.NORTH);
        baggageSpinnerField.add(baggageSpinner, BorderLayout.CENTER);
        form.add(labeledField("Additional Baggage", baggageButtons));
        form.add(Box.createVerticalStrut(12));
        form.add(baggageSpinnerField);
        form.add(Box.createVerticalStrut(12));
        form.add(labeledField("Travel Insurance (PHP 300.00)", insuranceButtons));
        form.add(Box.createVerticalStrut(12));
        form.add(labeledField("Discount Type", discountBox));
        form.add(Box.createVerticalStrut(12));
        JPanel discountFieldWrap = new JPanel(new BorderLayout(0, 4));
        discountFieldWrap.setBackground(UITheme.CARD_BG);
        discountFieldWrap.add(discountField, BorderLayout.CENTER);
        discountFieldWrap.add(discountExampleLabel, BorderLayout.SOUTH);
        form.add(labeledField("ID Number", discountFieldWrap));
        form.add(Box.createVerticalStrut(14));
        JPanel statusWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        statusWrap.setBackground(UITheme.CARD_BG);
        statusWrap.add(discountStatus);
        statusWrap.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel verifyWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        verifyWrap.setBackground(UITheme.CARD_BG);
        verifyWrap.add(verifyBtn);
        verifyWrap.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(statusWrap);
        form.add(Box.createVerticalStrut(18));
        form.add(verifyWrap);
        updateDiscountInputMode.run();

        JButton backBtn = createGhostButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(container, "passenger"));

        JButton nextBtn = createPrimaryButton("Next →");
        nextBtn.addActionListener(e -> {
            discountType = String.valueOf(discountBox.getSelectedItem());
            travelInsurance = hasInsurance[0];
            additionalBaggageCount = hasBaggage[0]
                    ? ((Integer) baggageSpinner.getValue()).intValue()
                    : 0;

            if (Boolean.TRUE.equals(discountField.getClientProperty("placeholderActive")) && !"None".equals(discountType)) {
                discountVerified = false;
                discountCode = "";
                discountStatus.setText("Enter your " + discountType + " ID number first.");
                return;
            }

            if (!validateDiscountId(discountType, discountField.getText().trim(), discountStatus, false)) {
                return;
            }

            recomputeTotals();
            cardLayout.show(container, "payment");
        });

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));
        card.add(form);
        center.add(card);

        JScrollPane scrollPane = new JScrollPane(center);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(UITheme.LIGHT_BG);
        UITheme.styleScrollPane(scrollPane);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel footer = makeFooter(backBtn, nextBtn);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel paymentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        JPanel center = createCenterStage();
        JPanel card = createContentCard(400);

        JLabel title = createStepTitle("Payment Method");
        JLabel subtitle = createStepSubtitle("Pick how you want to complete this booking.");

        JRadioButton walletBtn = new JRadioButton("G-CASH / E-Wallet");
        JRadioButton cardBtn = new JRadioButton("Card");
        ButtonGroup group = new ButtonGroup();
        group.add(walletBtn);
        group.add(cardBtn);
        UITheme.styleRadioButton(walletBtn);
        UITheme.styleRadioButton(cardBtn);

        JPanel optionPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        optionPanel.setBackground(UITheme.CARD_BG);
        optionPanel.add(walletBtn);
        optionPanel.add(cardBtn);
        optionPanel.setMaximumSize(new Dimension(220, 90));
        optionPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton backBtn = createGhostButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(container, "extras"));

        JButton nextBtn = createPrimaryButton("Next →");
        nextBtn.addActionListener(e -> {
            if (walletBtn.isSelected()) {
                paymentMethod = "Wallet";
            } else if (cardBtn.isSelected()) {
                paymentMethod = "Card";
            } else {
                JOptionPane.showMessageDialog(this, "Please select a payment method.");
                return;
            }
            cardLayout.show(container, "summary");
        });

        center.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));
        card.add(optionPanel);
        center.add(card);
        center.add(Box.createVerticalGlue());

        JPanel footer = makeFooter(backBtn, nextBtn);
        panel.add(center, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel summaryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        JPanel center = createCenterStage();
        JPanel card = createContentCard(460);

        JLabel title = createStepTitle("Confirm & Pay");
        JLabel subtitle = createStepSubtitle("Review the details carefully before saving the booking.");

        JTextArea summaryArea = new JTextArea(11, 28);
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setFont(UITheme.BODY);
        summaryArea.setBackground(UITheme.CARD_BG);
        summaryArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scroll = new JScrollPane(summaryArea);
        scroll.setMaximumSize(new Dimension(420, 250));
        scroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        UITheme.styleScrollPane(scroll);

        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                recomputeTotals();
                summaryArea.setText(
                    "Booking ID: " + (bookingId.isEmpty() ? "Pending" : bookingId) + "\n" +
                    "Passenger: " + passengerName + "\n" +
                    "Age: " + passengerAge + "\n" +
                    "Contact: " + passengerContact + "\n" +
                    "Flight No: " + selectedFlightNo + "\n" +
                    "Destination: " + selectedDestination + "\n" +
                    "Trip Type: " + (twoWayTrip ? "Two Way" : "One Way") + "\n" +
                    "Flight Schedule Date: " + selectedFlightDate + "\n" +
                    "Departure Date: " + selectedDate + "\n" +
                    "Return Date: " + (twoWayTrip ? returnDate : "N/A") + "\n" +
                    "Time: " + selectedTime + "\n" +
                    "Booking Option: " + (bookingForToday ? "Today" : "Scheduled") + "\n" +
                    "Seat: " + selectedSeat + "\n" +
                    "Class: " + selectedClass + "\n" +
                    "Extra Baggage: " + (additionalBaggageCount == 0 ? "None" : additionalBaggageCount + " kg") + "\n" +
                    "Insurance: " + (travelInsurance ? "Yes" : "No") + "\n" +
                    "Discount: " + discountType + "\n" +
                    "ID Number: " + (discountCode.isEmpty() ? "N/A" : discountCode) + "\n" +
                    "Payment: " + paymentMethod + "\n\n" +
                    "Base Fare" + (twoWayTrip ? " (Two Way)" : "") + ": PHP " + String.format("%.2f", baseFare) + "\n" +
                    "Baggage Fee: PHP " + String.format("%.2f", baggageFee) + "\n" +
                    "Insurance Fee: PHP " + String.format("%.2f", insuranceFee) + "\n" +
                    "Discount Deduction: PHP " + String.format("%.2f", discountAmount) + "\n" +
                    "Total Amount: PHP " + String.format("%.2f", totalAmount)
                );
            }
        });

        JButton backBtn = createGhostButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(container, "payment"));

        JButton confirmBtn = createPrimaryButton("Confirm & Pay");
        confirmBtn.addActionListener(e -> {
            recomputeTotals();
            int paymentResult = JOptionPane.showOptionDialog(
                    this,
                    "Total amount to pay: PHP " + String.format("%.2f", totalAmount) + "\nWas the payment successful?",
                    "Payment Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new Object[]{"Payment Successful", "Retry Payment"},
                    "Payment Successful"
            );

            if (paymentResult != JOptionPane.YES_OPTION) {
                JOptionPane.showMessageDialog(this, "Payment failed, retry the payment method step.");
                cardLayout.show(container, "payment");
                return;
            }

            if (isSeatTakenInDatabase(selectedSeat)) {
                JOptionPane.showMessageDialog(this, "Seat was taken while booking. Please select another seat.");
                loadAvailableSeatsForSelectedFlight();
                selectedSeat = "";
                cardLayout.show(container, "seat");
                return;
            }

            bookingId = generateBookingId();
            if (!saveBookingRecord()) {
                return;
            }

            mainFrame.showConfirmation(
                bookingId,
                selectedFlightNo,
                selectedDestination,
                selectedDate,
                selectedTime,
                twoWayTrip,
                returnDate,
                selectedSeat,
                selectedClass,
                flightType,
                passengerName,
                passengerContact,
                passengerEmail,
                additionalBaggageCount,
                travelInsurance,
                discountType,
                discountCode,
                paymentMethod,
                passengerAge,
                baseFare,
                baggageFee,
                insuranceFee,
                discountAmount,
                totalAmount
            );
        });

        center.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));
        card.add(scroll);
        center.add(card);
        center.add(Box.createVerticalGlue());

        JPanel footer = makeFooter(backBtn, confirmBtn);
        panel.add(center, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel makeLegendItem(String label, Color color) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setBackground(UITheme.CARD_BG);
        JPanel swatch = new JPanel();
        swatch.setPreferredSize(new Dimension(12, 12));
        swatch.setBackground(color);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.BODY);
        lbl.setForeground(UITheme.TEXT_MUTED);
        item.add(swatch);
        item.add(lbl);
        return item;
    }

    private void loadAvailableSeatsForSelectedFlight() {
        selectedAvailableSeats.clear();
        takenSeats.clear();
        if (selectedFlightNo.isEmpty() || selectedFlightDate.isEmpty() || selectedDate.isEmpty()) {
            return;
        }

        String sql = "SELECT available_seats FROM flights WHERE flight_no = ? AND flight_date = ?";
        boolean loadedSeatTemplate = false;
        try (Connection conn = JDBC.getConnection()) {
            if (conn == null) {
                return;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, selectedFlightNo);
                stmt.setDate(2, java.sql.Date.valueOf(selectedFlightDate));
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String seatsCsv = rs.getString("available_seats");
                        populateAvailableSeats(seatsCsv);
                        loadedSeatTemplate = !selectedAvailableSeats.isEmpty();
                    }
                }
            }

            if (!loadedSeatTemplate) {
                String fallbackSql = "SELECT available_seats FROM flights WHERE flight_no = ? ORDER BY flight_date, flight_time";
                try (PreparedStatement fallbackStmt = conn.prepareStatement(fallbackSql)) {
                    fallbackStmt.setString(1, selectedFlightNo);
                    try (ResultSet fallbackRs = fallbackStmt.executeQuery()) {
                        if (fallbackRs.next()) {
                            populateAvailableSeats(fallbackRs.getString("available_seats"));
                        }
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load seat map:\n" + e.getMessage());
        }

        String bookedSeatsSql = "SELECT seat_no FROM bookings " +
                "WHERE flight_no = ? AND travel_date = ? AND seat_no IS NOT NULL " +
                "AND (status IS NULL OR UPPER(status) <> 'CANCELED')";
        try (Connection conn = JDBC.getConnection()) {
            if (conn == null) {
                return;
            }
            try (PreparedStatement stmt = conn.prepareStatement(bookedSeatsSql)) {
                stmt.setString(1, selectedFlightNo);
                stmt.setDate(2, java.sql.Date.valueOf(selectedDate));
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String seatNo = rs.getString("seat_no");
                        if (seatNo != null && !seatNo.trim().isEmpty()) {
                            takenSeats.add(seatNo.trim().toUpperCase(Locale.ROOT));
                        }
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load booked seats:\n" + e.getMessage());
        }
    }

    private int countSeatCapacity(String seatsCsv) {
        if (seatsCsv == null || seatsCsv.trim().isEmpty()) {
            return 0;
        }

        String trimmed = seatsCsv.trim();
        if (trimmed.matches("^\\d+$")) {
            return Integer.parseInt(trimmed);
        }

        String[] parts = trimmed.split("\\s*,\\s*");
        return parts.length;
    }

    private void populateAvailableSeats(String seatsCsv) {
        if (seatsCsv == null || seatsCsv.trim().isEmpty()) {
            return;
        }

        String trimmed = seatsCsv.trim();
        if (trimmed.matches("^\\d+$")) {
            int seatCount = Integer.parseInt(trimmed);
            for (int i = 1; i <= seatCount; i++) {
                selectedAvailableSeats.add(String.format("A%02d", i));
            }
            return;
        }

        String[] parts = trimmed.split("\\s*,\\s*");
        for (String seat : parts) {
            if (!seat.trim().isEmpty()) {
                selectedAvailableSeats.add(seat.trim().toUpperCase());
            }
        }
    }

    private int countBookedSeats(Connection conn, String flightNo, String travelDate) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings " +
                "WHERE flight_no = ? AND travel_date = ? " +
                "AND seat_no IS NOT NULL AND (status IS NULL OR UPPER(status) <> 'CANCELED')";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, flightNo);
            stmt.setDate(2, java.sql.Date.valueOf(travelDate));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    private void rebuildSeatGrid(JPanel seatGridHolder) {
        seatGridHolder.removeAll();

        JPanel seatGrid = new JPanel(new GridLayout(0, 5, 8, 8));
        seatGrid.setBackground(UITheme.CARD_BG);

        if (selectedAvailableSeats.isEmpty()) {
            loadAvailableSeatsForSelectedFlight();
        }

        for (String seat : selectedAvailableSeats) {
            JButton seatBtn = new JButton(seat);
            seatBtn.setFocusPainted(false);
            seatBtn.setBorderPainted(false);
            seatBtn.setOpaque(true);
            seatBtn.setFont(new Font("Arial", Font.BOLD, 11));
            if (isSeatTaken(seat)) {
                seatBtn.setBackground(new Color(247, 193, 193));
                seatBtn.setForeground(new Color(128, 45, 45));
                seatBtn.setEnabled(false);
            } else {
                seatBtn.setBackground(new Color(192, 221, 151));
                seatBtn.setForeground(new Color(59, 109, 17));
                seatBtn.addActionListener(e -> {
                    for (Component c : seatGrid.getComponents()) {
                        if (c instanceof JButton) {
                            JButton b = (JButton) c;
                            if (b.isEnabled()) {
                                b.setBackground(new Color(192, 221, 151));
                                b.setForeground(new Color(59, 109, 17));
                            }
                        }
                    }

                    selectedSeat = seat;
                    seatAttempts = 0;
                    seatBtn.setBackground(new Color(24, 95, 165));
                    seatBtn.setForeground(Color.WHITE);
                });
            }

            seatGrid.add(seatBtn);
        }

        seatGridHolder.add(seatGrid, BorderLayout.NORTH);
        seatGridHolder.revalidate();
        seatGridHolder.repaint();
    }

    private JPanel labeledField(String label, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBackground(UITheme.CARD_BG);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.LABEL);
        lbl.setForeground(UITheme.TEXT_DARK);
        panel.add(lbl, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private String generateBookingId() {
        String sql = "SELECT COALESCE(MAX(CAST(booking_id AS UNSIGNED)), 0) + 1 AS next_id FROM bookings";
        try (Connection conn = JDBC.getConnection()) {
            if (conn != null) {
                try (PreparedStatement stmt = conn.prepareStatement(sql);
                     ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return String.valueOf(rs.getInt("next_id"));
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to generate booking ID:\n" + e.getMessage());
        }
        return "1";
    }

    private boolean saveBookingRecord() {
        List<String> columns = new ArrayList<String>();
        List<Object> values = new ArrayList<Object>();

        addBookingColumn(columns, values, "booking_id", bookingId);
        addBookingColumn(columns, values, "flight_no", selectedFlightNo);
        addBookingColumn(columns, values, "passenger_name", passengerName);
        addBookingColumn(columns, values, "passenger_age", passengerAge);
        addBookingColumn(columns, values, "passenger_contact", passengerContact);
        addBookingColumn(columns, values, "passenger_email", passengerEmail);
        addBookingColumn(columns, values, "booking_type", "BOOK");
        addBookingColumn(columns, values, "flight_type", flightType);
        addBookingColumn(columns, values, "destination", selectedDestination);
        addBookingColumn(columns, values, "travel_date", java.sql.Date.valueOf(selectedDate));
        addBookingColumn(columns, values, "trip_type", twoWayTrip ? "TWO_WAY" : "ONE_WAY");
        addBookingColumn(columns, values, "return_date", twoWayTrip ? java.sql.Date.valueOf(returnDate) : null);
        addBookingColumn(columns, values, "return_destination", twoWayTrip ? "Manila" : null);
        addBookingColumn(columns, values, "seat_no", selectedSeat);
        addBookingColumn(columns, values, "travel_class", selectedClass);
        addBookingColumn(columns, values, "baggage_count", additionalBaggageCount);
        addBookingColumn(columns, values, "has_baggage", additionalBaggageCount > 0 ? 1 : 0);
        addBookingColumn(columns, values, "has_insurance", travelInsurance ? 1 : 0);
        addBookingColumn(columns, values, "discount_type", discountType);
        addBookingColumn(columns, values, "discount_code", discountCode);
        addBookingColumn(columns, values, "payment_method", paymentMethod);
        addBookingColumn(columns, values, "booking_schedule", bookingForToday ? "TODAY" : "SCHEDULED");
        addBookingColumn(columns, values, "base_fare", baseFare);
        addBookingColumn(columns, values, "baggage_fee", baggageFee);
        addBookingColumn(columns, values, "insurance_fee", insuranceFee);
        addBookingColumn(columns, values, "discount_amount", discountAmount);
        addBookingColumn(columns, values, "total_amount", totalAmount);
        addBookingColumn(columns, values, "status", "CONFIRMED");

        try (Connection conn = JDBC.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Unable to save booking.\nPlease check MySQL and your credentials.");
                return false;
            }

            DatabaseMetaData meta = conn.getMetaData();
            List<String> existingColumns = new ArrayList<String>();
            try (ResultSet rs = meta.getColumns(conn.getCatalog(), null, "bookings", null)) {
                while (rs.next()) {
                    existingColumns.add(rs.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
                }
            }

            List<String> insertColumns = new ArrayList<String>();
            List<Object> insertValues = new ArrayList<Object>();
            for (int i = 0; i < columns.size(); i++) {
                if (existingColumns.contains(columns.get(i).toLowerCase(Locale.ROOT))) {
                    insertColumns.add(columns.get(i));
                    insertValues.add(values.get(i));
                }
            }

            if (insertColumns.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Booking table is missing required columns.");
                return false;
            }

            StringBuilder sql = new StringBuilder("INSERT INTO bookings (");
            for (int i = 0; i < insertColumns.size(); i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append(insertColumns.get(i));
            }
            sql.append(") VALUES (");
            for (int i = 0; i < insertColumns.size(); i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append("?");
            }
            sql.append(")");

            try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < insertValues.size(); i++) {
                    stmt.setObject(i + 1, insertValues.get(i));
                }
                stmt.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to save booking:\n" + e.getMessage());
            return false;
        }
    }

    private void addBookingColumn(List<String> columns, List<Object> values, String column, Object value) {
        columns.add(column);
        values.add(value);
    }
}
