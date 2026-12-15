CREATE DATABASE IF NOT EXISTS movie_booking;
USE movie_booking;

CREATE TABLE IF NOT EXISTS Users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    age INT NOT NULL
);

CREATE TABLE IF NOT EXISTS Movies (
    movie_id INT AUTO_INCREMENT PRIMARY KEY,
    movie_name VARCHAR(100) NOT NULL,
    price DOUBLE NOT NULL
);

CREATE TABLE IF NOT EXISTS Bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    movie_id INT NOT NULL,
    seat_no VARCHAR(10) NOT NULL,
    booking_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES Users(user_id),
    FOREIGN KEY (movie_id) REFERENCES Movies(movie_id),
    UNIQUE (movie_id, seat_no)
);

INSERT INTO Movies (movie_name, price)
SELECT 'Inception', 150
WHERE NOT EXISTS (SELECT 1 FROM Movies WHERE movie_name = 'Inception');

INSERT INTO Movies (movie_name, price)
SELECT 'Interstellar', 180
WHERE NOT EXISTS (SELECT 1 FROM Movies WHERE movie_name = 'Interstellar');

INSERT INTO Movies (movie_name, price)
SELECT 'Avatar', 200
WHERE NOT EXISTS (SELECT 1 FROM Movies WHERE movie_name = 'Avatar');

INSERT INTO Movies (movie_name, price)
SELECT 'Jawan', 150
WHERE NOT EXISTS (SELECT 1 FROM Movies WHERE movie_name = 'Jawan');

INSERT INTO Movies (movie_name, price)
SELECT 'Pushpa 2', 180
WHERE NOT EXISTS (SELECT 1 FROM Movies WHERE movie_name = 'Pushpa 2');
