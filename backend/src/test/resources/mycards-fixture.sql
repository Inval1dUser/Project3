-- Minimal test schema for the joins, the entity mapping and the local login lookup.
CREATE TABLE users (
    id uuid PRIMARY KEY, username varchar NOT NULL UNIQUE, password_hash varchar
);
CREATE TABLE cards (
    id bigint PRIMARY KEY, name varchar NOT NULL, image_url varchar,
    rarity varchar NOT NULL, card_type varchar NOT NULL, sell_value integer NOT NULL
);
CREATE TABLE owned_cards (
    id uuid PRIMARY KEY, user_id uuid NOT NULL REFERENCES users(id),
    card_id bigint NOT NULL REFERENCES cards(id), session_id uuid NOT NULL,
    pick_index integer NOT NULL, acquired_at timestamp with time zone NOT NULL,
    sold_at timestamp with time zone
);

-- test1, sold and empty use password123. test2 uses otherPassword.
INSERT INTO users (id, username, password_hash) VALUES
('10000000-0000-4000-8000-000000000001', 'test1', '$2a$10$XxdN.M1SXth6n3V/VeYMcO12ExYkb4PRyL3gEBTXL81s.YK1AH8H6'),
('10000000-0000-4000-8000-000000000002', 'test2', '$2a$10$CdbZD5h4HE0fAZCUUsW4peHcmqCFiGsjko.RLWPxpGEhCOL3mSf9a'),
('10000000-0000-4000-8000-000000000003', 'sold',  '$2a$10$PzA0EFgbKq/L0yh0Kch8ZeY9EuFMTYf3DslYcB5fBVobThUJx5xIq'),
('10000000-0000-4000-8000-000000000004', 'empty', '$2a$10$A6ytiBpXYWi19Y0ViFICbeh/SdYlvemdbtDrNyj7DZdbv0G315gbC'),
('10000000-0000-4000-8000-000000000005', 'nohash', NULL);

INSERT INTO cards (id, name, image_url, rarity, card_type, sell_value) VALUES
(11, 'Shock', 'https://example.com/shock.jpg', 'common', 'Instant', 5),
(12, 'Fabled Passage', NULL, 'rare', 'Land', 40),
(13, 'Opt', 'https://example.com/opt.jpg', 'common', 'Instant', 5);

-- Test1 kept two copies of Shock and Fabled Passage, and sold Opt.
-- Test2 still owns an Opt. Both users share the catalog row for that card.
INSERT INTO owned_cards (id, user_id, card_id, session_id, pick_index, acquired_at, sold_at) VALUES
('20000000-0000-4000-8000-000000000001', '10000000-0000-4000-8000-000000000001',
 11, '30000000-0000-4000-8000-000000000001', 0, '2026-04-04 12:00:00+00', NULL),
('20000000-0000-4000-8000-000000000002', '10000000-0000-4000-8000-000000000001',
 11, '30000000-0000-4000-8000-000000000001', 1, '2026-04-04 12:00:00+00', NULL),
('20000000-0000-4000-8000-000000000003', '10000000-0000-4000-8000-000000000001',
 12, '30000000-0000-4000-8000-000000000002', 0, '2026-04-02 12:00:00+00', NULL),
('20000000-0000-4000-8000-000000000004', '10000000-0000-4000-8000-000000000001',
 13, '30000000-0000-4000-8000-000000000002', 1, '2026-04-02 12:00:00+00', '2026-04-03 12:00:00+00'),
('20000000-0000-4000-8000-000000000005', '10000000-0000-4000-8000-000000000002',
 13, '30000000-0000-4000-8000-000000000003', 0, '2026-04-05 12:00:00+00', NULL),
('20000000-0000-4000-8000-000000000006', '10000000-0000-4000-8000-000000000003',
 11, '30000000-0000-4000-8000-000000000004', 0, '2026-04-01 12:00:00+00', '2026-04-02 12:00:00+00');
