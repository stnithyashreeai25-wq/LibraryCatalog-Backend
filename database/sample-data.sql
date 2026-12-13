
USE library_db;

-- 1. Insert sample books
INSERT INTO books
(isbn, title, author_name, publisher, category, publication_year)
SELECT '9780132350884', 'Clean Code', 'Robert C. Martin',
       'Prentice Hall', 'Programming', 2008
WHERE NOT EXISTS (
    SELECT 1 FROM books WHERE isbn = '9780132350884'
);

INSERT INTO books
(isbn, title, author_name, publisher, category, publication_year)
SELECT '9780321125217', 'Domain-Driven Design', 'Eric Evans',
       'Addison-Wesley', 'Software Engineering', 2003
WHERE NOT EXISTS (
    SELECT 1 FROM books WHERE isbn = '9780321125217'
);

-- 2. Insert sample member
INSERT INTO members
(membership_number, full_name, email, phone, join_date, member_status)
SELECT 'DEMO001', 'Demo Member', 'demo@example.com',
       '9876543210', CURRENT_DATE, 'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM members
    WHERE membership_number = 'DEMO001'
);

-- 3. Insert sample book copies
INSERT INTO book_copies
(book_id, accession_number, shelf_location, copy_status, condition_notes)
SELECT b.book_id, 'DEMO-COPY-001', 'A1', 'ISSUED', 'Good condition'
FROM books b
WHERE b.isbn = '9780132350884'
AND NOT EXISTS (
    SELECT 1 FROM book_copies
    WHERE accession_number = 'DEMO-COPY-001'
);

INSERT INTO book_copies
(book_id, accession_number, shelf_location, copy_status, condition_notes)
SELECT b.book_id, 'DEMO-COPY-002', 'A2', 'AVAILABLE', 'Good condition'
FROM books b
WHERE b.isbn = '9780132350884'
AND NOT EXISTS (
    SELECT 1 FROM book_copies
    WHERE accession_number = 'DEMO-COPY-002'
);

-- 4. Ensure copy statuses are consistent
UPDATE book_copies
SET copy_status = 'ISSUED'
WHERE accession_number = 'DEMO-COPY-001';

UPDATE book_copies
SET copy_status = 'AVAILABLE'
WHERE accession_number = 'DEMO-COPY-002';

-- 5. Insert sample active loan
INSERT INTO loans
(member_id, copy_id, issue_date, due_date, return_date)
SELECT m.member_id, c.copy_id,
       CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY), NULL
FROM members m
JOIN book_copies c
WHERE m.membership_number = 'DEMO001'
AND c.accession_number = 'DEMO-COPY-001'
AND NOT EXISTS (
    SELECT 1 FROM loans l
    WHERE l.copy_id = c.copy_id
    AND l.return_date IS NULL
);

-- 6. Insert sample waiting reservation
INSERT INTO reservations
(member_id, book_id, reservation_date, reservation_status)
SELECT m.member_id, b.book_id, CURRENT_DATE, 'WAITING'
FROM members m
JOIN books b
WHERE m.membership_number = 'DEMO001'
AND b.isbn = '9780321125217'
AND NOT EXISTS (
    SELECT 1 FROM reservations r
    WHERE r.member_id = m.member_id
    AND r.book_id = b.book_id
    AND r.reservation_status = 'WAITING'
);
