-- ============================================================
-- MealCraft — PostgreSQL Schema
-- All statements use IF NOT EXISTS for safe re-runs
-- ============================================================

-- LOOKUP TABLES (no FK dependencies — create first)

CREATE TABLE IF NOT EXISTS cuisine (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS diet_type (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS allergy (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS budget_tier (
    id    SERIAL PRIMARY KEY,
    code  VARCHAR(50)  NOT NULL UNIQUE,  -- e.g. "under_50k", "50k_100k"
    label VARCHAR(100) NOT NULL           -- e.g. "Dưới 50k", "50k - 100k"
);

-- ============================================================

CREATE TABLE IF NOT EXISTS "user" (
    id              SERIAL PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    display_name    VARCHAR(100) NOT NULL,
    avatar_url      VARCHAR(500),
    budget_tier_id  INT REFERENCES budget_tier(id) ON DELETE SET NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- USER PREFERENCES (many-to-many)

CREATE TABLE IF NOT EXISTS user_cuisine (
    id         SERIAL PRIMARY KEY,
    user_id    INT NOT NULL REFERENCES "user"(id) ON DELETE CASCADE,
    cuisine_id INT NOT NULL REFERENCES cuisine(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, cuisine_id)
);

CREATE TABLE IF NOT EXISTS user_diet (
    id          SERIAL PRIMARY KEY,
    user_id     INT NOT NULL REFERENCES "user"(id) ON DELETE CASCADE,
    diet_id     INT NOT NULL REFERENCES diet_type(id) ON DELETE CASCADE,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, diet_id)
);

CREATE TABLE IF NOT EXISTS user_allergy (
    id         SERIAL PRIMARY KEY,
    user_id    INT NOT NULL REFERENCES "user"(id) ON DELETE CASCADE,
    allergy_id INT NOT NULL REFERENCES allergy(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, allergy_id)
);

-- ============================================================
-- GROUP & MESSAGING

CREATE TABLE IF NOT EXISTS "group" (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    created_by  INT NOT NULL REFERENCES "user"(id) ON DELETE RESTRICT,
    grab_link   VARCHAR(500),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS group_member (
    id        SERIAL PRIMARY KEY,
    group_id  INT NOT NULL REFERENCES "group"(id) ON DELETE CASCADE,
    user_id   INT NOT NULL REFERENCES "user"(id) ON DELETE CASCADE,
    role      VARCHAR(20) NOT NULL DEFAULT 'member' CHECK (role IN ('admin', 'member')),
    joined_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (group_id, user_id)
);

CREATE TABLE IF NOT EXISTS message (
    id         SERIAL PRIMARY KEY,
    group_id   INT NOT NULL REFERENCES "group"(id) ON DELETE CASCADE,
    sender_id  INT NOT NULL REFERENCES "user"(id) ON DELETE RESTRICT,
    content    TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- AI CHAT

CREATE TABLE IF NOT EXISTS chat_message (
    id         SERIAL PRIMARY KEY,
    user_id    INT NOT NULL REFERENCES "user"(id) ON DELETE CASCADE,
    role       VARCHAR(20) NOT NULL CHECK (role IN ('user', 'assistant')),
    content    TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ============================================================
-- RECIPE

CREATE TABLE IF NOT EXISTS recipe (
    id           SERIAL PRIMARY KEY,
    title        VARCHAR(255) NOT NULL,
    description  TEXT,
    ingredients  TEXT NOT NULL,
    instructions TEXT NOT NULL,
    source_url   VARCHAR(500),
    cuisine_type VARCHAR(100),
    created_at   TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS user_saved_recipe (
    id         SERIAL PRIMARY KEY,
    user_id    INT NOT NULL REFERENCES "user"(id) ON DELETE CASCADE,
    recipe_id  INT NOT NULL REFERENCES recipe(id) ON DELETE CASCADE,
    saved_at   TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, recipe_id)
);

-- ============================================================
-- SEED DATA — Lookup tables

INSERT INTO cuisine (name) VALUES
    ('Vietnamese'), ('Japanese'), ('Korean'), ('Chinese'),
    ('Thai'), ('Italian'), ('American'), ('Indian')
ON CONFLICT (name) DO NOTHING;

INSERT INTO diet_type (name) VALUES
    ('No restriction'), ('Vegetarian'), ('Vegan'),
    ('Halal'), ('Keto'), ('Gluten-free')
ON CONFLICT (name) DO NOTHING;

INSERT INTO allergy (name) VALUES
    ('Peanuts'), ('Shellfish'), ('Dairy'), ('Eggs'),
    ('Gluten'), ('Soy'), ('Tree nuts')
ON CONFLICT (name) DO NOTHING;

INSERT INTO budget_tier (code, label) VALUES
    ('under_50k',  'Dưới 50k'),
    ('50k_100k',   '50k - 100k'),
    ('100k_200k',  '100k - 200k'),
    ('above_200k', 'Trên 200k')
ON CONFLICT (code) DO NOTHING;

-- SAMPLE RECIPES
INSERT INTO recipe (title, description, ingredients, instructions, cuisine_type) VALUES
    ('Phở Bò', 'Traditional Vietnamese Beef Noodle Soup', 'Beef, rice noodles, ginger, star anise, cinnamon', 'Boil the broth for 8 hours, serve with noodles and beef.', 'Vietnamese'),
    ('Com Tam', 'Vietnamese Broken Rice with Grilled Pork', 'Broken rice, grilled pork, egg, fish sauce', 'Steam the rice and grill the pork marinated in spices.', 'Vietnamese'),
    ('Hanoi Egg Coffee', 'Famous Hanoi specialty coffee', 'Coffee, egg yolk, condensed milk', 'Whisk egg with milk until fluffy, pour over coffee.', 'Vietnamese')
ON CONFLICT DO NOTHING;