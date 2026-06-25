package mainPackage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class CancelTicketSystem extends JPanel {

    private final MainMenu mainMenu;
    private final DefaultTableModel bookingsModel;
    private final JTable bookingsTable;
    private final JTextField bookingIdField;
    private final JTextArea detailsArea;
    private final JButton cancelBtn;
    private BookingDetails currentBooking;

    public CancelTicketSystem(MainMenu mainMenu) {
        this.mainMenu = mainMenu;
        setLayout(new BorderLayout());
        setBackground(UITheme.LIGHT_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        
        // Load airplane logo icon
        String imagePath = "/mainPackage/AirplaneLogo.jpg";
        java.net.URL imgUrl = getClass().getResource(imagePath);
        if (imgUrl != null) {
            ImageIcon appIcon = new ImageIcon(imgUrl);
            if (appIcon.getImage() != null) {
                Image img = appIcon.getImage().getScaledInstance(72, 48, Image.SCALE_SMOOTH);
                header.add(new JLabel(new ImageIcon(img)), BorderLayout.WEST);
            }
        } else {
            try {
                ImageIcon appIcon = new ImageIcon("src/mainPackage/AirplaneLogo.jpg");
                if (appIcon.getImage() != null) {
                    Image img = appIcon.getImage().getScaledInstance(72, 48, Image.SCALE_SMOOTH);
                    header.add(new JLabel(new ImageIcon(img)), BorderLayout.WEST);
                }
            } catch (Exception e) {
                System.out.println("Warning: Could not load logo");
            }
        }
        
        JLabel title = new JLabel("Cancel Ticket");
        title.setFont(UITheme.SECTION);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.LIGHT_BG);
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel pageTitle = new JLabel("Show Booked Flights");
        pageTitle.setFont(UITheme.TITLE);
        pageTitle.setForeground(UITheme.TEXT_DARK);
        pageTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Select a booking from the list, review the details, and confirm cancellation.");
        subtitle.setFont(UITheme.BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        String[] columns = {"Booking ID", "Flight No", "Destination", "Travel Date", "Status"};
        bookingsModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingsTable = new JTable(bookingsModel);
        UITheme.styleTable(bookingsTable);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane tableScroll = new JScrollPane(bookingsTable);
        UITheme.styleScrollPane(tableScroll);
        JPanel tableCard = new JPanel(new BorderLayout());
        UITheme.styleCardPanel(tableCard, 14);
        tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        tableCard.add(tableScroll, BorderLayout.CENTER);

        JPanel detailsCard = new JPanel();
        detailsCard.setLayout(new BoxLayout(detailsCard, BoxLayout.Y_AXIS));
        UITheme.styleCardPanel(detailsCard, 20);
        detailsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));

        JLabel selectionHint = new JLabel("Selected Booking ID");
        selectionHint.setFont(UITheme.LABEL);
        selectionHint.setForeground(UITheme.TEXT_DARK);
        selectionHint.setAlignmentX(Component.CENTER_ALIGNMENT);

        bookingIdField = new JTextField(18);
        UITheme.styleTextField(bookingIdField);
        bookingIdField.setEditable(false);
        bookingIdField.setMaximumSize(new Dimension(220, 40));
        bookingIdField.setHorizontalAlignment(JTextField.CENTER);

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        inputRow.setBackground(UITheme.CARD_BG);
        inputRow.add(bookingIdField);

        bookingsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && bookingsTable.getSelectedRow() != -1) {
                String bookingId = String.valueOf(bookingsTable.getValueAt(bookingsTable.getSelectedRow(), 0));
                bookingIdField.setText(bookingId);
                loadBookingDetails();
            }
        });

        detailsArea = new JTextArea(12, 52);
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setFont(UITheme.BODY);
        detailsArea.setBackground(UITheme.CARD_BG);
        detailsArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        detailsArea.setText("Select a booking from the table above to preview its details.");
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        UITheme.styleScrollPane(detailsScroll);
        detailsScroll.setPreferredSize(new Dimension(0, 180));
        detailsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        cancelBtn = new JButton("Cancel Ticket");
        UITheme.stylePrimaryButton(cancelBtn);
        cancelBtn.setEnabled(false);
        cancelBtn.addActionListener(e -> cancelCurrentBooking());

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        actionRow.setBackground(UITheme.CARD_BG);
        actionRow.add(cancelBtn);

        detailsCard.add(selectionHint);
        detailsCard.add(Box.createVerticalStrut(8));
        detailsCard.add(inputRow);
        detailsCard.add(Box.createVerticalStrut(14));
        detailsCard.add(detailsScroll);
        detailsCard.add(Box.createVerticalStrut(16));
        detailsCard.add(actionRow);

        JButton backBtn = new JButton("← Back to Menu");
        UITheme.styleGhostButton(backBtn);
        backBtn.addActionListener(e -> closeWindow());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        footer.setBackground(UITheme.LIGHT_BG);
        footer.add(backBtn);

        content.add(pageTitle);
        content.add(Box.createVerticalStrut(6));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(18));
        content.add(tableCard);
        content.add(Box.createVerticalStrut(18));
        content.add(detailsCard);

        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        loadActiveBookings();
    }

    private void loadActiveBookings() {
        bookingsModel.setRowCount(0);
        String sql = "SELECT booking_id, flight_no, destination, " +
                "DATE_FORMAT(travel_date, '%Y-%m-%d') AS travel_date, " +
                "COALESCE(status, 'CONFIRMED') AS status " +
                "FROM bookings WHERE status IS NULL OR UPPER(status) <> 'CANCELED' " +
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
            JOptionPane.showMessageDialog(this, "Failed to load booked flights:\n" + e.getMessage());
        }
    }

    private void loadBookingDetails() {
        String bookingId = bookingIdField.getText().trim();
        if (bookingId.isEmpty()) {
            detailsArea.setText("Select a booking from the table above to preview its details.");
            cancelBtn.setEnabled(false);
            currentBooking = null;
            return;
        }

        String sql = "SELECT b.*, COALESCE((" +
                "SELECT TIME_FORMAT(f2.flight_time, '%h:%i %p') FROM flights f2 " +
                "WHERE f2.flight_no = b.flight_no AND f2.flight_date = b.travel_date LIMIT 1" +
                "), (" +
                "SELECT TIME_FORMAT(f3.flight_time, '%h:%i %p') FROM flights f3 " +
                "WHERE f3.flight_no = b.flight_no ORDER BY f3.flight_date, f3.flight_time LIMIT 1" +
                "), 'N/A') AS flight_time " +
                "FROM bookings b " +
                "WHERE b.booking_id = ? AND (b.status IS NULL OR UPPER(b.status) <> 'CANCELED')";

        try (Connection conn = JDBC.getConnection()) {
            if (conn == null) {
                return;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, bookingId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        detailsArea.setText("Booking invalid, try again.");
                        cancelBtn.setEnabled(false);
                        currentBooking = null;
                        return;
                    }

                    Set<String> columnNames = getColumnNames(rs.getMetaData());
                    currentBooking = new BookingDetails();
                    currentBooking.bookingId = bookingId;
                    currentBooking.flightNo = getStringValue(rs, columnNames, "flight_no", "N/A");
                    currentBooking.destination = getStringValue(rs, columnNames, "destination", "N/A");
                    currentBooking.travelDate = getStringValue(rs, columnNames, "travel_date", "N/A");
                    currentBooking.returnDate = getStringValue(rs, columnNames, "return_date", "");
                    currentBooking.tripType = formatTripType(getStringValue(rs, columnNames, "trip_type", "ONE_WAY"));
                    currentBooking.flightTime = getStringValue(rs, columnNames, "flight_time", "N/A");
                    currentBooking.passengerName = getStringValue(rs, columnNames, "passenger_name", "N/A");
                    currentBooking.seatNo = getStringValue(rs, columnNames, "seat_no", "N/A");
                    currentBooking.travelClass = getStringValue(rs, columnNames, "travel_class", "N/A");
                    currentBooking.status = getStringValue(rs, columnNames, "status", "CONFIRMED");
                    currentBooking.totalAmount = getDoubleValue(rs, columnNames, "total_amount");

                    detailsArea.setText(
                            "Booking ID: " + currentBooking.bookingId + "\n" +
                            "Flight No: " + currentBooking.flightNo + "\n" +
                            "Destination: " + currentBooking.destination + "\n" +
                            "Trip Type: " + currentBooking.tripType + "\n" +
                            "Travel Date: " + currentBooking.travelDate + "\n" +
                            "Return Date: " + (currentBooking.returnDate.isEmpty() ? "N/A" : currentBooking.returnDate) + "\n" +
                            "Flight Time: " + currentBooking.flightTime + "\n" +
                            "Passenger: " + currentBooking.passengerName + "\n" +
                            "Class: " + currentBooking.travelClass + "\n" +
                            "Seat: " + currentBooking.seatNo + "\n" +
                            "Status: " + currentBooking.status + "\n" +
                            "Total Paid: PHP " + String.format("%.2f", currentBooking.totalAmount)
                    );
                    cancelBtn.setEnabled(true);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load booking details:\n" + e.getMessage());
        }
    }

    private void cancelCurrentBooking() {
        if (currentBooking == null) {
            JOptionPane.showMessageDialog(this, "Load a booking first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Confirm flight cancellation for booking ID " + currentBooking.bookingId + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "UPDATE bookings SET status = 'CANCELED' WHERE booking_id = ?";
        try (Connection conn = JDBC.getConnection()) {
            if (conn == null) {
                return;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, currentBooking.bookingId);
                int updated = stmt.executeUpdate();
                if (updated == 0) {
                    JOptionPane.showMessageDialog(this, "Booking invalid, try again.");
                    return;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to cancel booking:\n" + e.getMessage());
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Refund Receipt\n\n" +
                        "Booking ID: " + currentBooking.bookingId + "\n" +
                        "Flight No: " + currentBooking.flightNo + "\n" +
                        "Passenger: " + currentBooking.passengerName + "\n" +
                        "Refund Amount: PHP " + String.format("%.2f", currentBooking.totalAmount) + "\n" +
                        "Status: CANCELED",
                "Refund Receipt",
                JOptionPane.INFORMATION_MESSAGE
        );

        bookingIdField.setText("");
        detailsArea.setText("Booking cancelled successfully.");
        cancelBtn.setEnabled(false);
        currentBooking = null;
        loadActiveBookings();

        if (mainMenu != null) {
            mainMenu.toFront();
        }
    }

    private Set<String> getColumnNames(ResultSetMetaData metaData) throws SQLException {
        Set<String> columns = new HashSet<String>();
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

    private double getDoubleValue(ResultSet rs, Set<String> columns, String column) throws SQLException {
        if (!columns.contains(column.toLowerCase())) {
            return 0.0;
        }
        Object value = rs.getObject(column);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        if (value == null) {
            return 0.0;
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private String formatTripType(String tripType) {
        return "TWO_WAY".equalsIgnoreCase(tripType) ? "Two Way" : "One Way";
    }

    private void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
    }

    public static void showInFrame(MainMenu mainMenu) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Cancel Ticket");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(840, 620);
            frame.setLocationRelativeTo(null);
            frame.add(new CancelTicketSystem(mainMenu));
            frame.setVisible(true);
        });
    }

    private static class BookingDetails {
        String bookingId;
        String flightNo;
        String destination;
        String travelDate;
        String returnDate;
        String tripType;
        String flightTime;
        String passengerName;
        String seatNo;
        String travelClass;
        String status;
        double totalAmount;
    }
}
