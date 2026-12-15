
CREATE DATABASE cinematch_db;
USE cinematch_db;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE movies (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    genre VARCHAR(50),
    language VARCHAR(50),
    rating DOUBLE
);

CREATE TABLE preferences (
    user_id INT PRIMARY KEY,
    genre VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

CREATE TABLE ratings (
    user_id INT,
    movie_id INT,
    rating INT CHECK (rating BETWEEN 1 AND 5),
    PRIMARY KEY (user_id, movie_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (movie_id) REFERENCES movies(id)
);

INSERT INTO movies(title, genre, language, rating)
VALUES
('Vikram', 'Action', 'Tamil', 8.3),
('Leo', 'Action', 'Tamil', 7.2),
('96', 'Romance', 'Tamil', 8.5),
('Premam', 'Romance', 'Malayalam', 8.3),
('Inception', 'Sci-Fi', 'English', 8.8),
('Interstellar', 'Sci-Fi', 'English', 8.7),
('Ratsasan', 'Thriller', 'Tamil', 8.4),
('Drishyam', 'Thriller', 'Malayalam', 8.3),
('Jai Bhim', 'Drama', 'Tamil', 8.7),
('The Conjuring', 'Horror', 'English', 7.5);
