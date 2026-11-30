INSERT INTO quotes.school (id, name, country, address) VALUES
    ('school-1', 'London School', 'GB', '1 Oxford Street, London'),
    ('school-2', 'Dublin School', 'IE', '2 Grafton Street, Dublin');

INSERT INTO quotes.course (id, type, name, unit_price, school_id) VALUES
    ('course-fixed', 'FIXED_LENGTH',      'General English 4 weeks', 900.00, 'school-1'),
    ('course-flex',  'FLEXIBLE_DURATION', 'Flexible English',        100.00, 'school-1'),
    ('course-day',   'PER_DAY',           'Daily English',            30.00, 'school-1');

INSERT INTO quotes.accommodation (id, name, address, unit_price, school_id) VALUES
    ('acc-1',     'Host family',   '5 Baker Street, London',  20.00, 'school-1'),
    ('acc-other', 'Dublin hostel', '9 Temple Bar, Dublin',    25.00, 'school-2');

INSERT INTO quotes.insurance (id, name, description, unit_price, school_id) VALUES
    ('ins-1', 'Health and accident', 'Covers health and accidents', 2.50, 'school-1');

INSERT INTO quotes.transport (id, type, name, unit_price, school_id) VALUES
    ('tr-arrival',   'ARRIVAL',   'Airport to accommodation', 40.00, 'school-1'),
    ('tr-departure', 'DEPARTURE', 'Accommodation to airport', 45.00, 'school-1');
