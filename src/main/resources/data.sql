-- Datos de ejemplo del perfil local (los ids los genera la base: tags 1-3, piezas 1-3)
INSERT INTO tags (name) VALUES ('Prensa'), ('Fotografia'), ('Historia');

INSERT INTO pieces (name, description, creation_date) VALUES
    ('Diario Clarin', 'Edicion del 17 de octubre de 1950', DATE '2026-11-01'),
    ('Foto Plaza de Mayo', 'Manifestacion en Plaza de Mayo, 1945', DATE '2026-11-15'),
    ('Revista Caras y Caretas', 'Numero de 1910 sobre el Centenario', DATE '2026-11-15');

INSERT INTO digitizations (url, description, piece_id) VALUES
    ('https://archivo.example/clarin-1950-tapa.jpg', 'Tapa',
        (SELECT id FROM pieces WHERE name = 'Diario Clarin')),
    ('https://archivo.example/clarin-1950-p2.jpg', 'Pagina 2',
        (SELECT id FROM pieces WHERE name = 'Diario Clarin')),
    ('https://archivo.example/plaza-1945.jpg', 'Foto completa',
        (SELECT id FROM pieces WHERE name = 'Foto Plaza de Mayo')),
    ('https://archivo.example/caras-caretas-1910.pdf', 'Revista escaneada',
        (SELECT id FROM pieces WHERE name = 'Revista Caras y Caretas'));

INSERT INTO digitization_tags (digitization_id, tag_id) VALUES
    ((SELECT id FROM digitizations WHERE url = 'https://archivo.example/clarin-1950-tapa.jpg'),
        (SELECT id FROM tags WHERE name = 'Prensa')),
    ((SELECT id FROM digitizations WHERE url = 'https://archivo.example/clarin-1950-tapa.jpg'),
        (SELECT id FROM tags WHERE name = 'Historia')),
    ((SELECT id FROM digitizations WHERE url = 'https://archivo.example/plaza-1945.jpg'),
        (SELECT id FROM tags WHERE name = 'Fotografia')),
    ((SELECT id FROM digitizations WHERE url = 'https://archivo.example/plaza-1945.jpg'),
        (SELECT id FROM tags WHERE name = 'Historia')),
    ((SELECT id FROM digitizations WHERE url = 'https://archivo.example/caras-caretas-1910.pdf'),
        (SELECT id FROM tags WHERE name = 'Prensa'));
