import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MovieBookingApp {

    private JFrame frame;
    private int userId;
    private String userName;

    private JComboBox<Movie> movieCombo;
    private JPanel seatPanel;
    private JLabel selectedSeatLabel;
    private String selectedSeat = "";

    private static final int ROWS = 5;
    private static final int COLS = 6;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MovieBookingApp().showRegistration());
    }

    // ---------------- REGISTRATION ----------------

    private void showRegistration() {
        frame = new JFrame("Movie Ticket Booking - Registration");
        frame.setSize(420, 330);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField ageField = new JTextField();

        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Age:"));
        panel.add(ageField);

        JButton registerButton = new JButton("Register");
        panel.add(new JLabel(""));
        panel.add(registerButton);

        registerButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String ageText = ageField.getText().trim();

            if (name.isEmpty() || email.isEmpty() || ageText.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill all fields.");
                return;
            }

            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(frame, "Enter a valid email address.");
                return;
            }

            try {
                int age = Integer.parseInt(ageText);
                if (age < 1 || age > 120) {
                    JOptionPane.showMessageDialog(frame, "Enter a valid age.");
                    return;
                }

                registerUser(name, email, age);
                userName = name;
                showMovieScreen();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Age must be a number.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Could not register user.\n" + ex.getMessage());
            }
        });

        frame.add(panel);
        frame.setVisible(true);
    }

    private void registerUser(String name, String email, int age) throws SQLException {
        String sql = "INSERT INTO Users(name, email, age) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    userId = rs.getInt(1);
                }
            }
        }
    }

    // ---------------- MOVIE AND SEAT SCREEN ----------------

    private void showMovieScreen() {
        frame.getContentPane().removeAll();
        frame.setTitle("Movie Ticket Booking");
        frame.setSize(650, 570);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        topPanel.add(new JLabel("Welcome, " + userName));
        topPanel.add(new JLabel("Select Movie:"));

        movieCombo = new JComboBox<>();
        topPanel.add(movieCombo);

        JButton summaryButton = new JButton("My Bookings");
        topPanel.add(summaryButton);

        frame.add(topPanel, BorderLayout.NORTH);

        seatPanel = new JPanel(new GridLayout(ROWS, COLS, 8, 8));
        seatPanel.setBorder(BorderFactory.createTitledBorder("Select Your Seat"));
        frame.add(seatPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        selectedSeatLabel = new JLabel("Selected seat: None");
        JButton bookButton = new JButton("Book Seat");
        JButton cancelButton = new JButton("Cancel My Seat");

        bottomPanel.add(selectedSeatLabel);
        bottomPanel.add(bookButton);
        bottomPanel.add(cancelButton);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        try {
            loadMovies();
        } catch (SQLException ex) {
            showError("Could not load movies", ex);
        }

        movieCombo.addActionListener(e -> {
            selectedSeat = "";
            updateSelectedSeatLabel();
            refreshSeats();
        });

        bookButton.addActionListener(e -> bookSelectedSeat());
        cancelButton.addActionListener(e -> cancelSeat());
        summaryButton.addActionListener(e -> showBookingSummary());

        if (movieCombo.getItemCount() > 0) {
            refreshSeats();
        }

        frame.revalidate();
        frame.repaint();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void loadMovies() throws SQLException {
        movieCombo.removeAllItems();

        String sql = "SELECT movie_id, movie_name, price FROM Movies ORDER BY movie_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                movieCombo.addItem(new Movie(
                        rs.getInt("movie_id"),
                        rs.getString("movie_name"),
                        rs.getDouble("price")
                ));
            }
        }
    }

    private void refreshSeats() {
        seatPanel.removeAll();

        Movie movie = (Movie) movieCombo.getSelectedItem();
        if (movie == null) {
            seatPanel.revalidate();
            seatPanel.repaint();
            return;
        }

        Set<String> bookedSeats = new HashSet<>();

        String sql = "SELECT seat_no FROM Bookings WHERE movie_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, movie.id);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookedSeats.add(rs.getString("seat_no"));
                }
            }

            for (int i = 1; i <= ROWS * COLS; i++) {
                String seatNo = String.format("S%02d", i);
                JButton seatButton = new JButton(seatNo);

                if (bookedSeats.contains(seatNo)) {
                    seatButton.setBackground(new Color(230, 100, 100));
                    seatButton.setEnabled(false);
                    seatButton.setToolTipText("Already booked");
                } else {
                    seatButton.setBackground(new Color(150, 220, 150));
                    seatButton.setOpaque(true);
                    seatButton.setToolTipText("Available");
                    seatButton.addActionListener(e -> {
                        selectedSeat = seatNo;
                        updateSelectedSeatLabel();
                        refreshSeatButtonColors(bookedSeats);
                    });
                }

                seatPanel.add(seatButton);
            }

        } catch (SQLException ex) {
            showError("Could not load seats", ex);
        }

        seatPanel.revalidate();
        seatPanel.repaint();
    }

    private void refreshSeatButtonColors(Set<String> bookedSeats) {
        for (Component component : seatPanel.getComponents()) {
            if (component instanceof JButton) {
                JButton button = (JButton) component;
                String seatNo = button.getText();

                if (!bookedSeats.contains(seatNo)) {
                    button.setBackground(seatNo.equals(selectedSeat)
                            ? new Color(100, 160, 240)
                            : new Color(150, 220, 150));
                }
            }
        }
    }

    private void updateSelectedSeatLabel() {
        selectedSeatLabel.setText("Selected seat: "
                + (selectedSeat.isEmpty() ? "None" : selectedSeat));
    }

    // ---------------- BOOKING ----------------

    private void bookSelectedSeat() {
        Movie movie = (Movie) movieCombo.getSelectedItem();

        if (movie == null) {
            JOptionPane.showMessageDialog(frame, "Please select a movie.");
            return;
        }

        if (selectedSeat.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please select a seat first.");
            return;
        }

        String sql = "INSERT INTO Bookings(user_id, movie_id, seat_no) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, movie.id);
            ps.setString(3, selectedSeat);
            ps.executeUpdate();

            double total = movie.price;
            JOptionPane.showMessageDialog(frame,
                    "Booking successful!\nMovie: " + movie.name
                            + "\nSeat: " + selectedSeat
                            + "\nTicket Price: Rs. " + total);

            selectedSeat = "";
            updateSelectedSeatLabel();
            refreshSeats();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame,
                    "Booking failed. The seat may already be booked.\n" + ex.getMessage());
            refreshSeats();
        }
    }

    // ---------------- CANCELLATION ----------------

    private void cancelSeat() {
        Movie movie = (Movie) movieCombo.getSelectedItem();

        if (movie == null) {
            return;
        }

        String seatNo = JOptionPane.showInputDialog(frame,
                "Enter your seat number to cancel (example: S01):");

        if (seatNo == null || seatNo.trim().isEmpty()) {
            return;
        }

        seatNo = seatNo.trim().toUpperCase();

        String sql = "DELETE FROM Bookings WHERE user_id = ? AND movie_id = ? AND seat_no = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, movie.id);
            ps.setString(3, seatNo);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(frame, "Booking cancelled.");
                selectedSeat = "";
                updateSelectedSeatLabel();
                refreshSeats();
            } else {
                JOptionPane.showMessageDialog(frame,
                        "No booking found for this seat under your account.");
            }

        } catch (SQLException ex) {
            showError("Could not cancel booking", ex);
        }
    }

    // ---------------- BOOKING SUMMARY ----------------

    private void showBookingSummary() {
        String sql = "SELECT m.movie_name, b.seat_no, m.price, b.booking_date "
                + "FROM Bookings b JOIN Movies m ON b.movie_id = m.movie_id "
                + "WHERE b.user_id = ? ORDER BY b.booking_date DESC";

        StringBuilder details = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    details.append("Movie: ").append(rs.getString("movie_name"))
                            .append("\nSeat: ").append(rs.getString("seat_no"))
                            .append("\nPrice: Rs. ").append(rs.getDouble("price"))
                            .append("\nBooked on: ").append(rs.getTimestamp("booking_date"))
                            .append("\n-------------------------\n");
                }
            }

            if (details.length() == 0) {
                details.append("You have not booked any tickets yet.");
            }

            JTextArea area = new JTextArea(details.toString(), 15, 35);
            area.setEditable(false);
            JOptionPane.showMessageDialog(frame, new JScrollPane(area),
                    "My Bookings", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            showError("Could not display bookings", ex);
        }
    }

    private void showError(String message, SQLException ex) {
        JOptionPane.showMessageDialog(frame, message + "\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    // ---------------- MOVIE CLASS ----------------

    private static class Movie {
        int id;
        String name;
        double price;

        Movie(int id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }

        @Override
        public String toString() {
            return name + " (Rs. " + price + ")";
        }
    }
}
