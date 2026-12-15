# Movie Ticket Booking System

A simple Java desktop application for booking movie tickets. This is a student-level project made using Java Swing, JDBC and MySQL.

## Features

- User registration
- Movie selection
- 30 seats for each movie
- Seat availability display
- Book a seat
- Cancel your own booking
- View booking history
- Store user, movie and booking details in MySQL
- Prevent two users from booking the same seat for the same movie

## Technologies Used

- Java
- Java Swing
- JDBC
- MySQL

## Project Structure

```text
MovieTicketBooking/
├── database/
│   └── movie_booking.sql
├── src/
│   ├── DBConnection.java
│   └── MovieBookingApp.java
├── .gitignore
└── README.md
```

## Requirements

1. JDK 8 or later
2. MySQL Server
3. MySQL Workbench (recommended)
4. MySQL Connector/J
5. VS Code, Eclipse or IntelliJ IDEA

## Step 1: Create the database

1. Open MySQL Workbench.
2. Connect to your local MySQL server.
3. Open `database/movie_booking.sql`.
4. Execute the complete SQL script.
5. Check that the `movie_booking` database has the `Users`, `Movies` and `Bookings` tables.

## Step 2: Add MySQL Connector/J

Download MySQL Connector/J from the official MySQL website:

https://dev.mysql.com/downloads/connector/j/

Add the downloaded `.jar` file to your project's classpath.

- In VS Code, add the JAR to the Java project's referenced libraries.
- In Eclipse, right-click the project and select **Build Path > Add External Archives**.
- In IntelliJ IDEA, add it under **Project Structure > Libraries**.

## Step 3: Set database login details

The application uses these default settings:

- Database: `movie_booking`
- Username: `root`
- Password: blank

If your MySQL username or password is different, set these environment variables before running the application:

- `DB_URL` (optional; default URL is already provided)
- `DB_USER`
- `DB_PASSWORD`

Do not commit your actual database password to GitHub.

## Step 4: Run the application

Make sure the MySQL server is running.

Compile and run the Java files with the MySQL Connector/J JAR on the classpath.

Example for Windows Command Prompt (replace the JAR path with your downloaded file):

```bat
javac -cp ".;mysql-connector-j-<version>.jar" -d out src\DBConnection.java src\MovieBookingApp.java
java -cp "out;mysql-connector-j-<version>.jar" MovieBookingApp
```

For macOS/Linux, use `:` instead of `;` in the classpath.

## Step 5: Test the application

1. Register using a name, email and age.
2. Select a movie.
3. Choose an available green seat.
4. Click **Book Seat**.
5. Open **My Bookings** to view your booking.
6. Use **Cancel My Seat** to cancel your own seat.
7. Try registering with another email and check that the booked seat is unavailable.

## Database Design

- `Users`: stores registered users.
- `Movies`: stores available movies and ticket prices.
- `Bookings`: stores the user, movie, seat and booking date.

The unique constraint on `(movie_id, seat_no)` prevents duplicate bookings for the same movie seat.

## Limitations

- This is a basic academic project.
- Each registration creates a new user; login and returning-user support are not included.
- There is no online payment gateway.
- Each movie has a fixed set of 30 seats.
- Movie shows and dates are not managed separately.

## Future Improvements

- Add user login.
- Add theatre and show-time selection.
- Add an admin section to manage movies.
- Add ticket receipt generation.
- Add payment status.

## Author

Add your name and details here.
