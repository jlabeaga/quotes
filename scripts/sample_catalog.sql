-- Sample catalog for DEVELOPMENT only. Not a Flyway migration: load it manually, e.g.
--   psql -h localhost -U quotes -d quotes -f scripts/sample_catalog.sql
-- Run it after the application has applied the migrations (the quotes schema must exist).
-- It is idempotent: the upserts can be re-run to keep the data in sync.

INSERT INTO quotes.school (id, name, country, address) VALUES
    ('sch-london',   'London Language Centre',  'GB', '14 Oxford Street, London'),
    ('sch-dublin',   'Dublin English Academy',  'IE', '27 Grafton Street, Dublin'),
    ('sch-valletta', 'Valletta Sea School',     'MT', '8 Republic Street, Valletta')
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name, country = EXCLUDED.country, address = EXCLUDED.address;

-- Courses: FIXED_LENGTH = price of the whole course, FLEXIBLE_DURATION = price per week, PER_DAY = price per day
INSERT INTO quotes.course (id, type, name, unit_price, school_id) VALUES
    ('course-london-general-4w', 'FIXED_LENGTH',      'General English - 4 weeks',     1100.00, 'sch-london'),
    ('course-london-flex',       'FLEXIBLE_DURATION', 'General English - flexible',     260.00, 'sch-london'),
    ('course-london-intensive',  'PER_DAY',           'Intensive English - per day',     65.00, 'sch-london'),
    ('course-dublin-general-2w', 'FIXED_LENGTH',      'General English - 2 weeks',       640.00, 'sch-dublin'),
    ('course-dublin-flex',       'FLEXIBLE_DURATION', 'General English - flexible',     235.00, 'sch-dublin'),
    ('course-valletta-general-4w','FIXED_LENGTH',     'General English - 4 weeks',       780.00, 'sch-valletta'),
    ('course-valletta-flex',     'FLEXIBLE_DURATION', 'General English - flexible',     190.00, 'sch-valletta'),
    ('course-valletta-day',      'PER_DAY',           'Conversation English - per day',  40.00, 'sch-valletta')
ON CONFLICT (id) DO UPDATE SET
    type = EXCLUDED.type, name = EXCLUDED.name, unit_price = EXCLUDED.unit_price, school_id = EXCLUDED.school_id;

-- Accommodations: price per day (the end day is not charged)
INSERT INTO quotes.accommodation (id, name, address, unit_price, school_id) VALUES
    ('acc-london-host',       'Host family',        '12 Elm Road, London',        38.00, 'sch-london'),
    ('acc-london-residence',  'Student residence',  '3 Camden High Street, London', 55.00, 'sch-london'),
    ('acc-dublin-host',       'Host family',        '41 Clontarf Road, Dublin',   35.00, 'sch-dublin'),
    ('acc-valletta-apartment','Shared apartment',   '19 St Paul Street, Valletta', 30.00, 'sch-valletta')
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name, address = EXCLUDED.address, unit_price = EXCLUDED.unit_price, school_id = EXCLUDED.school_id;

-- Insurances: price per day (the end day is charged)
INSERT INTO quotes.insurance (id, name, description, unit_price, school_id) VALUES
    ('ins-london-basic',    'Basic health and accident',   'Covers medical expenses and accidents', 1.80, 'sch-london'),
    ('ins-london-premium',  'Premium health and accident', NULL,                                    3.20, 'sch-london'),
    ('ins-dublin-basic',    'Basic health and accident',   'Covers medical expenses and accidents', 1.80, 'sch-dublin'),
    ('ins-valletta-basic',  'Basic health and accident',   'Covers medical expenses and accidents', 1.50, 'sch-valletta')
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name, description = EXCLUDED.description, unit_price = EXCLUDED.unit_price, school_id = EXCLUDED.school_id;

-- Transports: fixed price per trip
INSERT INTO quotes.transport (id, type, name, unit_price, school_id) VALUES
    ('tr-london-arrival',     'ARRIVAL',   'Heathrow airport to accommodation', 55.00, 'sch-london'),
    ('tr-london-departure',   'DEPARTURE', 'Accommodation to Heathrow airport', 55.00, 'sch-london'),
    ('tr-dublin-arrival',     'ARRIVAL',   'Dublin airport to accommodation',   40.00, 'sch-dublin'),
    ('tr-dublin-departure',   'DEPARTURE', 'Accommodation to Dublin airport',   40.00, 'sch-dublin'),
    ('tr-valletta-arrival',   'ARRIVAL',   'Malta airport to accommodation',    25.00, 'sch-valletta'),
    ('tr-valletta-departure', 'DEPARTURE', 'Accommodation to Malta airport',    25.00, 'sch-valletta')
ON CONFLICT (id) DO UPDATE SET
    type = EXCLUDED.type, name = EXCLUDED.name, unit_price = EXCLUDED.unit_price, school_id = EXCLUDED.school_id;
