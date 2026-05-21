-- Smart Cinema — FILE DATABASE DUY NHẤT (import toàn bộ file này trong MySQL)
-- Mật khẩu mẫu: 123456 — app tự băm BCrypt khi khởi động (PasswordMigrationRunner)

DROP DATABASE IF EXISTS cinema_booking_db;
CREATE DATABASE cinema_booking_db;
USE cinema_booking_db;

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL
);

CREATE TABLE user_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    address VARCHAR(255),
    user_id BIGINT UNIQUE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE genres (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE movies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    duration INT NOT NULL,
    description TEXT,
    poster VARCHAR(512)
);

CREATE TABLE movie_genre (
    movie_id BIGINT,
    genre_id BIGINT,
    PRIMARY KEY (movie_id, genre_id),
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE,
    FOREIGN KEY (genre_id) REFERENCES genres(id) ON DELETE CASCADE
);

CREATE TABLE rooms (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_name VARCHAR(100) UNIQUE NOT NULL,
    total_seats INT NOT NULL
);

CREATE TABLE seats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    seat_name VARCHAR(20) NOT NULL,
    room_id BIGINT,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE showtimes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    movie_id BIGINT,
    room_id BIGINT,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status VARCHAR(50) DEFAULT 'ACTIVE',
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

CREATE TABLE bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    booking_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    total_price DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE tickets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    booking_id BIGINT,
    showtime_id BIGINT,
    seat_id BIGINT,
    price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    FOREIGN KEY (showtime_id) REFERENCES showtimes(id) ON DELETE CASCADE,
    FOREIGN KEY (seat_id) REFERENCES seats(id) ON DELETE CASCADE,
    CONSTRAINT unique_showtime_seat UNIQUE (showtime_id, seat_id)
);

-- USERS (mật khẩu plain — app sẽ hash khi start)
INSERT INTO users (id, username, password, role) VALUES
(1, 'admin', '123456', 'ADMIN'),
(2, 'staff', '123456', 'STAFF'),
(3, 'customer1', '123456', 'CUSTOMER'),
(4, 'customer2', '123456', 'CUSTOMER');

INSERT INTO user_profiles (id, full_name, phone, address, user_id) VALUES
(1, 'Quản Trị Viên', '0900000001', 'TP.HCM', 1),
(2, 'Nhân Viên Rạp', '0900000002', 'Đà Nẵng', 2),
(3, 'Nguyễn Văn A', '0911111111', 'Hà Nội', 3),
(4, 'Trần Thị B', '0922222222', 'Cần Thơ', 4);

INSERT INTO genres (id, name) VALUES
(1, 'Hành Động'),
(2, 'Viễn Tưởng'),
(3, 'Tình Cảm'),
(4, 'Kinh Dị'),
(5, 'Hoạt Hình'),
(6, 'Phiêu Lưu'),
(7, 'Hài'),
(8, 'Tâm Lý');

-- 30 phim — poster TMDB
INSERT INTO movies (id, title, duration, description, poster) VALUES
(1, 'Avengers: Endgame', 181, 'Trận chiến cuối cùng của các siêu anh hùng.', 'https://image.tmdb.org/t/p/w500/or06FN3Dka5tukK1e9sl16pB3iy.jpg'),
(2, 'Spider-Man: No Way Home', 148, 'Spider-Man đối mặt đa vũ trụ.', 'https://image.tmdb.org/t/p/w500/1E5baAaEse26fej7uHcjOgEE2t2.jpg'),
(3, 'Titanic', 195, 'Chuyện tình trên con tàu Titanic.', 'https://image.tmdb.org/t/p/w500/yC2waNaokYeCRHSsYMB8DJK7rGS.jpg'),
(4, 'Interstellar', 169, 'Hành trình xuyên không gian cứu nhân loại.', 'https://image.tmdb.org/t/p/w500/if4TI9LbqNIrzkoOgWjX5PZYDYe.jpg'),
(5, 'Joker', 122, 'Nguồn gốc bi kịch của Arthur Fleck.', 'https://image.tmdb.org/t/p/w500/7DIrtrRgZWWO8jXklLXkkivqpBG.jpg'),
(6, 'Doctor Strange', 115, 'Phù thủy tối thượng bảo vệ đa vũ trụ.', 'https://image.tmdb.org/t/p/w500/rkklqyyUzYrJoo3iDYiTjGbhbaw.jpg'),
(7, 'Avatar: The Way of Water', 192, 'Cuộc sống mới trên hành tinh Pandora.', 'https://image.tmdb.org/t/p/w500/luCqqHf10eQuGAYFO3U7JEqT4XC.jpg'),
(8, 'Jurassic World', 124, 'Công viên khủng long mở cửa trở lại.', 'https://image.tmdb.org/t/p/w500/g1ZJCfuSCWaCzgiUtGXkyCmvHpM.jpg'),
(9, 'The Lion King', 118, 'Vua sư tử nhí Simba trở về Pride Lands.', 'https://image.tmdb.org/t/p/w500/AsGpIREstvwExc3UqczmIPP4pay.jpg'),
(10, 'Finding Nemo', 100, 'Hành trình tìm kiếm chú cá Nemo.', 'https://image.tmdb.org/t/p/w500/scAcBk4q6g8DWt8yryWlnc006ad.jpg'),
(11, 'The Matrix', 136, 'Neo khám phá thế giới Matrix và cuộc nổi dậy.', 'https://image.tmdb.org/t/p/w500/fE7S6EwaBgRQeqKoDVFoImMmAF4.jpg'),
(12, 'Harry Potter and the Sorcerer''s Stone', 152, 'Cậu bé phù thủy bước vào Hogwarts lần đầu.', 'https://image.tmdb.org/t/p/w500/wuMc08IPKEatf9rnMNXvIDxqP4W.jpg'),
(13, 'Star Wars: A New Hope', 121, 'Luke Skywalker tham gia cuộc chiến chống Đế chế.', 'https://image.tmdb.org/t/p/w500/6FfCtAuVAW8XJjZ7eWeLibRLWTw.jpg'),
(14, 'Toy Story', 81, 'Woody và Buzz trong cuộc phiêu lưu đồ chơi.', 'https://image.tmdb.org/t/p/w500/2k5424igOcC1rjJoME8WNREEOgy.jpg'),
(15, 'Shrek', 90, 'Chú ogre Shrek cứu công chúa Fiona.', 'https://image.tmdb.org/t/p/w500/iB64vpL3dIObOtMZgX3RqdVdQDc.jpg'),
(16, 'Iron Man', 126, 'Tony Stark trở thành siêu anh hùng sắt.', 'https://image.tmdb.org/t/p/w500/qwZiKSoWFevkPSjt21zi3Mgcity.jpg'),
(17, 'Captain America: The First Avenger', 124, 'Steve Rogers trở thành Captain America.', 'https://image.tmdb.org/t/p/w500/pm662PuyCIYlifX5NR9B1fE4VDm.jpg'),
(18, 'Ant-Man', 117, 'Scott Lang sử dụng bộ giáp thu nhỏ.', 'https://image.tmdb.org/t/p/w500/oVZIVwOXZuZ28xLhsGlY0LlfP41.jpg'),
(19, 'Coco', 105, 'Miguel khám phá thế giới người chết ở Mexico.', 'https://image.tmdb.org/t/p/w500/7UZo67RI5hINBk6UfZoBZZRsDIa.jpg'),
(20, 'Inside Out', 95, 'Các cảm xúc trong đầu bé Riley.', 'https://image.tmdb.org/t/p/w500/iSPYSsRnDVyLyWhoGOQA5V4vux4.jpg'),
(21, 'Up', 96, 'Ông Carl và chuyến bay khinh khí cầu.', 'https://image.tmdb.org/t/p/w500/y8zhQBzsNt7cyLdYkOdPnzOL9Ez.jpg'),
(22, 'WALL-E', 98, 'Robot dọn rác yêu EVE trên Trái Đất.', 'https://image.tmdb.org/t/p/w500/jNPu8FFumN2gTdUn4Np4kFVobtU.jpg'),
(23, 'Pirates of the Caribbean', 143, 'Jack Sparrow và lời nguyền tàu ma.', 'https://image.tmdb.org/t/p/w500/kvDwL2gTf6yxujbsWbsGQB3Z9Wa.jpg'),
(24, 'The Godfather', 175, 'Gia đình Corleone trong giới mafia.', 'https://image.tmdb.org/t/p/w500/84MHN3JvOV4ORHgELrQM6SBlhdB.jpg'),
(25, 'Forrest Gump', 142, 'Cuộc đời phi thường của Forrest Gump.', 'https://image.tmdb.org/t/p/w500/yvEDqdIQnYUahG6oY9bKHMubqp8.jpg'),
(26, 'Gladiator', 155, 'Maximus trả thù trong đấu trường La Mã.', 'https://image.tmdb.org/t/p/w500/usBP3JEXW7iyDfpSfgYFCncg1NA.jpg'),
(27, 'Fight Club', 139, 'Câu lạc bộ đấu và bản ngã ẩn giấu.', 'https://image.tmdb.org/t/p/w500/wBxkCbNI8eDRRfUEl8w0G2rfLyu.jpg'),
(28, 'The Shawshank Redemption', 142, 'Hy vọng và tình bạn trong nhà tù.', 'https://image.tmdb.org/t/p/w500/zLyG4nquaaZKCA3CJdQCEzTwN1R.jpg'),
(29, 'Back to the Future', 116, 'Marty du hành thời gian bằng DeLorean.', 'https://image.tmdb.org/t/p/w500/d8O1txQtDobdenlyL7uArsRezdj.jpg'),
(30, 'E.T. the Extra-Terrestrial', 115, 'Cậu bé Elliott kết bạn với người ngoài hành tinh.', 'https://image.tmdb.org/t/p/w500/an0nD6uq6byfxXCfk6lQBzdL2J1.jpg');

INSERT INTO movie_genre (movie_id, genre_id) VALUES
(1, 1), (1, 2), (2, 1), (2, 2), (3, 3), (3, 8), (4, 2), (4, 8), (5, 8), (5, 1),
(6, 2), (6, 1), (7, 2), (7, 6), (8, 2), (8, 6), (9, 5), (9, 6), (10, 5), (10, 6),
(11, 2), (11, 1), (12, 6), (12, 2), (13, 2), (13, 6), (14, 5), (14, 7), (15, 5), (15, 7),
(16, 2), (16, 1), (17, 2), (17, 1), (18, 2), (18, 7), (19, 5), (19, 6), (20, 5), (20, 7),
(21, 5), (21, 6), (22, 5), (22, 2), (23, 6), (23, 1), (24, 8), (24, 1), (25, 8), (25, 3),
(26, 1), (26, 8), (27, 8), (27, 1), (28, 8), (29, 2), (29, 7), (30, 2), (30, 6);

INSERT INTO rooms (id, room_name, total_seats) VALUES
(1, 'Phòng Chiếu 1', 50),
(2, 'Phòng Chiếu 2', 16),
(3, 'Phòng VIP', 12);

-- Phòng 1: 50 ghế (5 hàng A-E, mỗi hàng 10 ghế)
INSERT INTO seats (seat_name, room_id) VALUES
('A1', 1), ('A2', 1), ('A3', 1), ('A4', 1), ('A5', 1), ('A6', 1), ('A7', 1), ('A8', 1), ('A9', 1), ('A10', 1),
('B1', 1), ('B2', 1), ('B3', 1), ('B4', 1), ('B5', 1), ('B6', 1), ('B7', 1), ('B8', 1), ('B9', 1), ('B10', 1),
('C1', 1), ('C2', 1), ('C3', 1), ('C4', 1), ('C5', 1), ('C6', 1), ('C7', 1), ('C8', 1), ('C9', 1), ('C10', 1),
('D1', 1), ('D2', 1), ('D3', 1), ('D4', 1), ('D5', 1), ('D6', 1), ('D7', 1), ('D8', 1), ('D9', 1), ('D10', 1),
('E1', 1), ('E2', 1), ('E3', 1), ('E4', 1), ('E5', 1), ('E6', 1), ('E7', 1), ('E8', 1), ('E9', 1), ('E10', 1);

INSERT INTO seats (seat_name, room_id) VALUES
('A1', 2), ('A2', 2), ('A3', 2), ('A4', 2),
('B1', 2), ('B2', 2), ('B3', 2), ('B4', 2),
('C1', 2), ('C2', 2), ('C3', 2), ('C4', 2),
('D1', 2), ('D2', 2), ('D3', 2), ('D4', 2);

INSERT INTO seats (seat_name, room_id) VALUES
('VIP1', 3), ('VIP2', 3), ('VIP3', 3), ('VIP4', 3),
('VIP5', 3), ('VIP6', 3), ('VIP7', 3), ('VIP8', 3),
('VIP9', 3), ('VIP10', 3), ('VIP11', 3), ('VIP12', 3);

INSERT INTO showtimes (id, movie_id, room_id, start_time, end_time, status) VALUES
(1, 1, 1, '2026-06-05 14:00:00', '2026-06-05 17:16:00', 'ACTIVE'),
(2, 2, 1, '2026-06-06 14:00:00', '2026-06-06 16:43:00', 'ACTIVE'),
(3, 3, 2, '2026-06-07 14:00:00', '2026-06-07 17:30:00', 'ACTIVE'),
(4, 4, 2, '2026-06-08 14:00:00', '2026-06-08 17:04:00', 'ACTIVE'),
(5, 5, 3, '2026-06-09 14:00:00', '2026-06-09 16:17:00', 'ACTIVE'),
(6, 6, 1, '2026-06-10 14:00:00', '2026-06-10 15:50:00', 'ACTIVE'),
(7, 7, 2, '2026-06-11 14:00:00', '2026-06-11 17:27:00', 'ACTIVE'),
(8, 8, 3, '2026-06-12 14:00:00', '2026-06-12 16:19:00', 'ACTIVE'),
(9, 9, 1, '2026-06-13 14:00:00', '2026-06-13 16:13:00', 'ACTIVE'),
(10, 10, 2, '2026-06-14 14:00:00', '2026-06-14 15:55:00', 'ACTIVE'),
(11, 11, 3, '2026-06-15 14:00:00', '2026-06-15 16:31:00', 'ACTIVE'),
(12, 12, 1, '2026-06-16 14:00:00', '2026-06-16 16:47:00', 'ACTIVE'),
(13, 13, 2, '2026-06-17 14:00:00', '2026-06-17 16:16:00', 'ACTIVE'),
(14, 14, 3, '2026-06-18 14:00:00', '2026-06-18 15:36:00', 'ACTIVE'),
(15, 15, 1, '2026-06-19 14:00:00', '2026-06-19 15:45:00', 'ACTIVE'),
(16, 16, 2, '2026-06-20 14:00:00', '2026-06-20 16:21:00', 'ACTIVE'),
(17, 17, 3, '2026-06-21 14:00:00', '2026-06-21 16:19:00', 'ACTIVE'),
(18, 18, 1, '2026-06-22 14:00:00', '2026-06-22 16:12:00', 'ACTIVE'),
(19, 19, 2, '2026-06-23 14:00:00', '2026-06-23 15:50:00', 'ACTIVE'),
(20, 20, 3, '2026-06-24 14:00:00', '2026-06-24 15:50:00', 'ACTIVE'),
(21, 21, 1, '2026-06-25 14:00:00', '2026-06-25 15:51:00', 'ACTIVE'),
(22, 22, 2, '2026-06-26 14:00:00', '2026-06-26 15:53:00', 'ACTIVE'),
(23, 23, 3, '2026-06-27 14:00:00', '2026-06-27 16:38:00', 'ACTIVE'),
(24, 24, 1, '2026-06-28 14:00:00', '2026-06-28 17:10:00', 'ACTIVE'),
(25, 25, 2, '2026-06-29 14:00:00', '2026-06-29 16:37:00', 'ACTIVE'),
(26, 26, 3, '2026-06-30 14:00:00', '2026-06-30 16:50:00', 'ACTIVE'),
(27, 27, 1, '2026-07-01 14:00:00', '2026-07-01 16:34:00', 'ACTIVE'),
(28, 28, 2, '2026-07-02 14:00:00', '2026-07-02 16:37:00', 'ACTIVE'),
(29, 29, 3, '2026-07-03 14:00:00', '2026-07-03 15:51:00', 'ACTIVE'),
(30, 30, 1, '2026-07-04 14:00:00', '2026-07-04 15:50:00', 'ACTIVE');

INSERT INTO bookings (id, user_id, booking_date, total_price, status) VALUES
(1, 3, '2026-05-20 10:00:00', 180000, 'SUCCESS'),
(2, 4, '2026-05-20 11:00:00', 240000, 'PENDING'),
(3, 4, '2026-05-20 12:00:00', 120000, 'CANCELLED');

INSERT INTO tickets (booking_id, showtime_id, seat_id, price) VALUES
(1, 1, 1, 90000),
(1, 1, 2, 90000),
(2, 2, 3, 120000),
(2, 2, 4, 120000),
(3, 3, 10, 120000);
