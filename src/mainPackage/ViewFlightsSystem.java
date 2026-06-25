package mainPackage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

// View flights system with 3 screens:
// 1. Menu - Choose view bookings or browse flights
// 2. Available Flights - Filter and view all flights
// 3. My Bookings - Browse saved bookings and view details
public class ViewFlightsSystem extends JPanel {

    // UI Components
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private MainMenu mainMenu;

    // Setup all screens and start at menu
    public ViewFlightsSystem() {
        this(null);
    }

    public ViewFlightsSystem(MainMenu mainMenu) {
        this.mainMenu = mainMenu;
        // Setup CardLayout for screen switching
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Add all screens
        mainPanel.add(buildMenuPanel(), "menu");
        mainPanel.add(buildAvailableFlightsPanel(), "available");
        mainPanel.add(buildBookingsPanel(), "bookings");

        // Setup this panel
        setLayout(new BorderLayout());
        setBackground(UITheme.LIGHT_BG);
        add(mainPanel);

        // Start at menu
        cardLayout.show(mainPanel, "menu");
    }

    // ===== SCREEN 1: MENU =====
    
    // Main menu - choose View Bookings or Browse Flights
    private JPanel buildMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        panel.add(buildHeader("Flights & Bookings"), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(UITheme.LIGHT_BG);
        content.setBorder(BorderFactory.createEmptyBorder(36, 36, 36, 36));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(430, Integer.MAX_VALUE));
        UITheme.styleCardPanel(card, 28);

        JLabel title = new JLabel("What would you like to do?");
        title.setFont(UITheme.SECTION);
        title.setForeground(UITheme.TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Browse flight schedules or search your saved booking details.");
        subtitle.setFont(UITheme.BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnBookings = new JButton("View My Bookings");
        JButton btnAvailable = new JButton("Browse Available Flights");
        JButton btnBack = new JButton("← Back");

        btnBookings.setPreferredSize(new Dimension(320, 54));
        btnAvailable.setPreferredSize(new Dimension(320, 54));
        btnBack.setPreferredSize(new Dimension(320, 48));
        btnBookings.setMaximumSize(new Dimension(320, 54));
        btnAvailable.setMaximumSize(new Dimension(320, 54));
        btnBack.setMaximumSize(new Dimension(320, 48));
        UITheme.styleSecondaryButton(btnBookings);
        UITheme.stylePrimaryButton(btnAvailable);
        UITheme.styleGhostButton(btnBack);
        btnBookings.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAvailable.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBack.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Navigate to booking search
        btnBookings.addActionListener(e -> cardLayout.show(mainPanel, "bookings"));

        // Navigate to available flights
        btnAvailable.addActionListener(e -> cardLayout.show(mainPanel, "available"));

        btnBack.addActionListener(e -> closeWindow());

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));
        card.add(btnAvailable);
        card.add(Box.createVerticalStrut(14));
        card.add(btnBookings);
        card.add(Box.createVerticalStrut(16));
        card.add(btnBack);

        content.add(card);

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    // ===== SCREEN 2: AVAILABLE FLIGHTS =====
    
    // Show all flights with filters for type and destination
    private JPanel buildAvailableFlightsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        String[] cols = {"Flight No", "Destination", "Type", "Date", "Time"};
        DefaultTableModel tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable flightTable = new JTable(tableModel);
        UITheme.styleTable(flightTable);

        // CREATE FILTERS
        JComboBox<String> typeBox = new JComboBox<>();
        JComboBox<String> destBox = new JComboBox<>();
        UITheme.styleComboBox(typeBox);
        UITheme.styleComboBox(destBox);

        List<Object[]> allFlights = new ArrayList<>();
        Runnable reloadFlights = () -> {
            allFlights.clear();
            allFlights.addAll(loadFlightsFromDatabase());
            updateFilterItems(typeBox, getDistinctValues(allFlights, 2));
            updateFilterItems(destBox, getDistinctValues(allFlights, 1));
            applyFlightFilter(flightTable, typeBox, destBox, allFlights, cols);
        };

        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                reloadFlights.run();
            }
        });

        // When filter changes, rebuild table with matching rows
        ActionListener filterAction = e -> {
            applyFlightFilter(flightTable, typeBox, destBox, allFlights, cols);
        };

        typeBox.addActionListener(filterAction);
        destBox.addActionListener(filterAction);

        // BUTTONS
        JButton bookBtn = new JButton("Book This Flight");
        JButton backBtn = new JButton("← Back to Menu");
        UITheme.stylePrimaryButton(bookBtn);
        UITheme.styleSecondaryButton(backBtn);

        bookBtn.addActionListener(e -> {
            int row = flightTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a flight first.");
                return;
            }
            String flightNo = flightTable.getValueAt(row, 0).toString();
            String destination = flightTable.getValueAt(row, 1).toString();
            String type = flightTable.getValueAt(row, 2).toString();
            String date = flightTable.getValueAt(row, 3).toString();
            String time = flightTable.getValueAt(row, 4).toString();

            if (mainMenu != null) {
                mainMenu.startBookingFromFlight(flightNo, type, destination, date, time);
                Window window = SwingUtilities.getWindowAncestor(this);
                if (window != null) {
                    window.dispose();
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Selected Flight: " + flightNo + "\nOpen the main menu and continue booking there.");
            }
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "menu"));

        // LAYOUT
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(UITheme.CARD_BG);
        filterPanel.add(new JLabel("Filter by Type:"));
        filterPanel.add(typeBox);
        filterPanel.add(new JLabel("Filter by Destination:"));
        filterPanel.add(destBox);
        UITheme.styleCardPanel(filterPanel, 14);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.LIGHT_BG);
        topPanel.add(buildHeader("Available Flights"), BorderLayout.NORTH);
        topPanel.add(filterPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        bottomPanel.setBackground(UITheme.LIGHT_BG);
        bottomPanel.add(bookBtn);
        bottomPanel.add(backBtn);

        JScrollPane scroll = new JScrollPane(flightTable);
        UITheme.styleScrollPane(scroll);

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setBackground(UITheme.LIGHT_BG);
        tableWrap.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        UITheme.styleCardPanel(tableWrap, 12);
        tableWrap.add(scroll, BorderLayout.CENTER);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tableWrap, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        reloadFlights.run();
        return panel;
    }

    // Filter flights by type and destination
    private void applyFlightFilter(JTable flightTable, JComboBox<String> typeBox, 
                                   JComboBox<String> destBox, List<Object[]> allFlights, String[] cols) {
        String type = (String) typeBox.getSelectedItem();
        String dest = (String) destBox.getSelectedItem();

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        // Filter rows based on selections
        for (Object[] flight : allFlights) {
            String fType = (String) flight[2];
            String fDest = (String) flight[1];

            boolean matchType = type == null || type.equals("All") || fType.equals(type);
            boolean matchDest = dest == null || dest.equals("All") || fDest.equals(dest);

            if (matchType && matchDest) {
                model.addRow(flight);
            }
        }

        flightTable.setModel(model);
    }

    private List<Object[]> loadFlightsFromDatabase() {
        List<Object[]> flights = new ArrayList<>();
        String sql = "SELECT flight_no, destination, flight_type, " +
                "DATE_FORMAT(flight_date, '%Y-%m-%d') AS flight_date, " +
                "TIME_FORMAT(flight_time, '%h:%i %p') AS flight_time, " +
                "available_seats " +
                "FROM flights " +
                "WHERE flight_date >= CURRENT_DATE " +
                "ORDER BY flight_date, flight_time, flight_no";

        try (Connection conn = JDBC.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this,
                        "Unable to connect to the database.\nPlease check MySQL and your credentials.");
                return flights;
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int totalSeats = countSeatCapacity(rs.getString("available_seats"));
                    int bookedSeats = countBookedSeats(
                            conn,
                            rs.getString("flight_no"),
                            rs.getString("flight_date")
                    );

                    if (Math.max(totalSeats - bookedSeats, 0) <= 0) {
                        continue;
                    }

                    flights.add(new Object[]{
                            rs.getString("flight_no"),
                            rs.getString("destination"),
                            rs.getString("flight_type"),
                            rs.getString("flight_date"),
                            rs.getString("flight_time")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load flights from the database:\n" + e.getMessage());
            e.printStackTrace();
        }
        return flights;
    }

    private int countSeatCapacity(String seatsCsv) {
        if (seatsCsv == null || seatsCsv.trim().isEmpty()) {
            return 0;
        }

        String trimmed = seatsCsv.trim();
        if (trimmed.matches("^\\d+$")) {
            return Integer.parseInt(trimmed);
        }

        return trimmed.split("\\s*,\\s*").length;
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

    private List<String> getDistinctValues(List<Object[]> flights, int index) {
        Set<String> values = new TreeSet<>();
        for (Object[] flight : flights) {
            if (flight[index] != null) {
                values.add(flight[index].toString());
            }
        }
        return new ArrayList<>(values);
    }

    private void updateFilterItems(JComboBox<String> box, List<String> items) {
        String current = (String) box.getSelectedItem();
        box.removeAllItems();
        box.addItem("All");
        for (String item : items) {
            box.addItem(item);
        }
        if (current != null && items.contains(current)) {
            box.setSelectedItem(current);
        } else {
            box.setSelectedIndex(0);
        }
    }

    // ===== SCREEN 3: MY BOOKINGS =====
    
    // Show booked flights in a table and preview details on selection
    private JPanel buildBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.LIGHT_BG);

        panel.add(buildHeader("My Bookings"), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.LIGHT_BG);
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel pageTitle = new JLabel("Show Booked Flights");
        pageTitle.setFont(UITheme.TITLE);
        pageTitle.setForeground(UITheme.TEXT_DARK);
        pageTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Select a booking from the list to review its details.");
        subtitle.setFont(UITheme.BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        String[] columns = {"Booking ID", "Flight No", "Destination", "Travel Date", "Status"};
        DefaultTableModel bookingsModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable bookingsTable = new JTable(bookingsModel);
        UITheme.styleTable(bookingsTable);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane tableScroll = new JScrollPane(bookingsTable);
        UITheme.styleScrollPane(tableScroll);
        JPanel tableCard = new JPanel(new BorderLayout());
        UITheme.styleCardPanel(tableCard, 14);
        tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        tableCard.add(tableScroll, BorderLayout.CENTER);

        JPanel detailsCard = new JPanel();
        detailsCard.setLayout(new BoxLayout(detailsCard, BoxLayout.Y_AXIS));
        UITheme.styleCardPanel(detailsCard, 18);
        detailsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));

        JLabel detailsHint = new JLabel("Click a booking row to load the full details.");
        detailsHint.setFont(UITheme.BODY);
        detailsHint.setForeground(UITheme.TEXT_MUTED);
        detailsHint.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea resultArea = new JTextArea(8, 38);
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(UITheme.BODY);
        resultArea.setBackground(UITheme.CARD_BG);
        resultArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        resultArea.setText("Select a booking from the table above to view its details.");
        JScrollPane resultScroll = new JScrollPane(resultArea);
        UITheme.styleScrollPane(resultScroll);

        JButton refreshBtn = new JButton("Refresh List");
        JButton backBtn = new JButton("← Back to Menu");
        UITheme.stylePrimaryButton(refreshBtn);
        UITheme.styleSecondaryButton(backBtn);

        bookingsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && bookingsTable.getSelectedRow() != -1) {
                String bookingId = String.valueOf(bookingsTable.getValueAt(bookingsTable.getSelectedRow(), 0));
                loadBookingDetails(bookingId, resultArea);
            }
        });

        refreshBtn.addActionListener(e -> {
            loadBookingsTable(bookingsModel);
            resultArea.setText("Select a booking from the table above to view its details.");
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "menu"));

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        actionRow.setBackground(UITheme.CARD_BG);
        actionRow.add(refreshBtn);
        actionRow.add(backBtn);

        detailsCard.add(detailsHint);
        detailsCard.add(Box.createVerticalStrut(14));
        detailsCard.add(resultScroll);
        detailsCard.add(Box.createVerticalStrut(14));
        detailsCard.add(actionRow);

        content.add(pageTitle);
        content.add(Box.createVerticalStrut(6));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(18));
        content.add(tableCard);
        content.add(Box.createVerticalStrut(18));
        content.add(detailsCard);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(UITheme.LIGHT_BG);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                loadBookingsTable(bookingsModel);
                resultArea.setText("Select a booking from the table above to view its details.");
            }
        });
        loadBookingsTable(bookingsModel);

        return panel;
    }

    private void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
        if (mainMenu != null) {
            mainMenu.setState(JFrame.NORMAL);
            mainMenu.toFront();
        }
    }

    private JPanel buildHeader(String titleText) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel title = new JLabel(titleText);
        title.setFont(UITheme.SECTION);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        return header;
    }

    private void loadBookingsTable(DefaultTableModel bookingsModel) {
        bookingsModel.setRowCount(0);
        String sql = "SELECT booking_id, flight_no, destination, " +
                "DATE_FORMAT(travel_date, '%Y-%m-%d') AS travel_date, " +
                "COALESCE(status, 'CONFIRMED') AS status " +
                "FROM bookings " +
                "ORDER BY CAST(booking_id AS UNSIGNED) DESC";

        try (Connection conn = JDBC.getConnection()) {
            if (conn == null) {
                return;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookingsModel.addRow(new Object[]{
                            rs.getString("booking_id"),
                            rs.getString("flight_no"),
                            rs.getString("destination"),
                            rs.getString("travel_date"),
                            rs.getString("status")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load booked flights:\n" + e.getMessage());
        }
    }

    private void loadBookingDetails(String input, JTextArea resultArea) {
        String sql = "SELECT b.*, " +
                     "DATE_FORMAT(b.travel_date, '%Y-%m-%d') AS formatted_travel_date, " +
                     "COALESCE(b.status, 'CONFIRMED') AS formatted_status, " +
                     "DATE_FORMAT(b.travel_date, '%Y-%m-%d') AS flight_date, " +
                     "COALESCE((" +
                     "SELECT TIME_FORMAT(f2.flight_time, '%h:%i %p') FROM flights f2 " +
                     "WHERE f2.flight_no = b.flight_no AND f2.flight_date = b.travel_date LIMIT 1" +
                     "), (" +
                     "SELECT TIME_FORMAT(f3.flight_time, '%h:%i %p') FROM flights f3 " +
                     "WHERE f3.flight_no = b.flight_no ORDER BY f3.flight_date, f3.flight_time LIMIT 1" +
                     "), 'N/A') AS flight_time " +
                     "FROM bookings b " +
                     "WHERE b.booking_id = ?";

        try (Connection conn = JDBC.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this,
                        "Unable to connect to the database.\nPlease check MySQL and your credentials.");
                return;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, input);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        Set<String> columnNames = getColumnNames(rs.getMetaData());
                        String bookingId = getStringValue(rs, columnNames, "booking_id", "N/A");
                        String flightNo = getStringValue(rs, columnNames, "flight_no", "N/A");
                        String destination = getStringValue(rs, columnNames, "destination", "N/A");
                        String travelDate = getStringValue(rs, columnNames, "formatted_travel_date", "N/A");
                        String returnDateValue = getStringValue(rs, columnNames, "return_date", "");
                        String tripType = formatTripType(getStringValue(rs, columnNames, "trip_type", "ONE_WAY"));
                        String seatNo = getStringValue(rs, columnNames, "seat_no", "N/A");
                        String passengerName = getStringValue(rs, columnNames, "passenger_name", "N/A");
                        String travelClass = getStringValue(rs, columnNames, "travel_class", "N/A");
                        String status = getStringValue(rs, columnNames, "formatted_status", "CONFIRMED");
                        String flightDate = getStringValue(rs, columnNames, "flight_date", "N/A");
                        String flightTime = getStringValue(rs, columnNames, "flight_time", "N/A");

                        resultArea.setText(
                                "BOOKING FOUND\n\n" +
                                "Booking ID: " + bookingId + "\n" +
                                "Flight No: " + flightNo + "\n" +
                                "Destination: " + destination + "\n" +
                                "Trip Type: " + tripType + "\n" +
                                "Travel Date: " + travelDate + "\n" +
                                "Return Date: " + (returnDateValue.isEmpty() ? "N/A" : returnDateValue) + "\n" +
                                "Flight Date: " + flightDate + "\n" +
                                "Flight Time: " + flightTime + "\n" +
                                "Seat: " + seatNo + "\n" +
                                "Passenger: " + passengerName + "\n" +
                                "Class: " + travelClass + "\n" +
                                "Status: " + status
                        );
                        resultArea.setCaretPosition(0);
                        return;
                    }
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load booking details:\n" + e.getMessage());
            e.printStackTrace();
        }

        resultArea.setText("Booking not found.");
    }

    private Set<String> getColumnNames(ResultSetMetaData metaData) throws SQLException {
        Set<String> columns = new HashSet<>();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            columns.add(metaData.getColumnLabel(i).toLowerCase());
        }
        return columns;
    }

    private String getStringValue(ResultSet rs, Set<String> columns, String column, String fallback) throws SQLException {
        if (!columns.contains(column.toLowerCase())) {
            return fallback;
        }
        Object value = rs.getObject(column);
        return value == null ? fallback : value.toString();
    }

    private String formatTripType(String tripType) {
        return "TWO_WAY".equalsIgnoreCase(tripType) ? "Two Way" : "One Way";
    }

    // =========================================
    // MAIN METHOD (for testing as standalone frame)
    // =========================================
    public static void showInFrame() {
        showInFrame(null);
    }

    public static void showInFrame(MainMenu mainMenu) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("View Flights System");
            String imagePath = "src/mainPackage/AirplaneLogo.jpg";
            try {
                ImageIcon appIcon = new ImageIcon(imagePath);
                if (appIcon.getImage() != null) {
                    frame.setIconImage(appIcon.getImage());
                }
            } catch (Exception e) {
                System.out.println("⚠️  Warning: Could not load app icon");
            }
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(700, 500);
            frame.setLocationRelativeTo(null);
            frame.add(new ViewFlightsSystem(mainMenu));
            frame.setVisible(true);
        });
    }

    public static void main(String[] args) {
        showInFrame();
    }
}
