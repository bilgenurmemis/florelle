-- Flower catalog. Runs on every start-up, so the rows are upserted
-- instead of inserted: changing a price here updates the database too.

INSERT INTO flowers (id, name, seed_price, sell_price, growth_time, rarity, required_level, xp_reward, shape, petal_color, center_color, description)
VALUES
    (1, 'Tulip',              10,  25,  30, 'COMMON',    1,  25, 'tulip',   '#e0524f', '#f3c14b', 'A cheerful cup of red petals. Hard to get wrong.'),
    (2, 'Lilium',             25,  60,  60, 'UNCOMMON',  1,  35, 'lily',    '#f4a6b7', '#c9463d', 'Six freckled petals that open wide in the sun.'),
    (3, 'Mimosa',             15,  35,  45, 'UNCOMMON',  1,  30, 'pompom',  '#f6d243', '#e3a92b', 'Fluffy little yellow puffs. Smells like spring.'),
    (4, 'Higanbana',          50, 120, 120, 'RARE',      3,  60, 'spider',  '#d93a3a', '#8e1f2a', 'Red spider lily. Blooms with no leaves around it.'),
    (5, 'Daisy',               8,  18,  20, 'COMMON',    1,  15, 'daisy',   '#fbf7ec', '#f2b632', 'Loves me, loves me not.'),
    (6, 'Lavender',           35,  85,  90, 'UNCOMMON',  2,  45, 'spike',   '#9b7fd1', '#6c55a3', 'Bees will visit. Good for sleepy evenings.'),
    (7, 'Orchid',            100, 250, 180, 'EPIC',      4, 100, 'orchid',  '#d98fd6', '#f7e26b', 'Fussy, elegant and worth the wait.'),
    (8, 'Queen of the Night', 200, 550, 300, 'LEGENDARY', 5, 150, 'star',    '#fffdf4', '#f3e3a1', 'Opens only once, late at night.')
ON DUPLICATE KEY UPDATE
    name           = VALUES(name),
    seed_price     = VALUES(seed_price),
    sell_price     = VALUES(sell_price),
    growth_time    = VALUES(growth_time),
    rarity         = VALUES(rarity),
    required_level = VALUES(required_level),
    xp_reward      = VALUES(xp_reward),
    shape          = VALUES(shape),
    petal_color    = VALUES(petal_color),
    center_color   = VALUES(center_color),
    description    = VALUES(description);
