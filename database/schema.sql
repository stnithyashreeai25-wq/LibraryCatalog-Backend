
CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- 1. Books table
CREATE TABLE IF NOT EXISTS books (
    book_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    author_name VARCHAR(150) NOT NULL,
    publisher VARCHAR(150),
    category VARCHAR(80),
    publication_year INT,
    CONSTRAINT chk_publication_year
        CHECK (publication_year IS NULL OR publication_year BETWEEN 1000 AND 9999)
) ENGINE=InnoDB;

-- 2. Book Copies table
CREATE TABLE IF NOT EXISTS book_copies (
    copy_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    book_id BIGINT NOT NULL,
    accession_number VARCHAR(40) NOT NULL UNIQUE,
    shelf_location VARCHAR(100),
    copy_status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    condition_notes VARCHAR(500),
    CONSTRAINT fk_book_copies_book FOREIGN KEY (book_id)
        REFERENCES books(book_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_copy_status
        CHECK (copy_status IN ('AVAILABLE', 'ISSUED', 'MAINTENANCE'))
) ENGINE=InnoDB;

-- 3. Members table
CREATE TABLE IF NOT EXISTS members (
    member_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    membership_number VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    join_date DATE NOT NULL,
    member_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT chk_member_status
        CHECK (member_status IN ('ACTIVE', 'INACTIVE'))
) ENGINE=InnoDB;

-- 4. Loans table
CREATE TABLE IF NOT EXISTS loans (
    loan_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL,
    copy_id BIGINT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    CONSTRAINT fk_loans_member FOREIGN KEY (member_id)
        REFERENCES members(member_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_loans_copy FOREIGN KEY (copy_id)
        REFERENCES book_copies(copy_id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5. Reservations table
CREATE TABLE IF NOT EXISTS reservations (
    reservation_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    member_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    reservation_date DATE NOT NULL,
    reservation_status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    CONSTRAINT fk_reservations_member FOREIGN KEY (member_id)
        REFERENCES members(member_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_reservations_book FOREIGN KEY (book_id)
        REFERENCES books(book_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_reservation_status
        CHECK (reservation_status IN ('WAITING', 'FULFILLED', 'CANCELLED'))
) ENGINE=InnoDB;
