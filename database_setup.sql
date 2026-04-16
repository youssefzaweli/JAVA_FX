-- MindForge Community Module Database Setup
-- MariaDB/MySQL Script

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS mindforge_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mindforge_db;

-- Cleanup old table name (legacy)
DROP TABLE IF EXISTS shared_tasks;

-- Users table
CREATE TABLE IF NOT EXISTS `user` (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
);

-- Virtual rooms table
CREATE TABLE IF NOT EXISTS virtual_rooms (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    room_type VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_active (is_active)
);

-- Virtual room participants table
CREATE TABLE IF NOT EXISTS virtual_room_participants (
    id INT AUTO_INCREMENT PRIMARY KEY,
    virtual_room_id INT NOT NULL,
    user_id INT NOT NULL,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (virtual_room_id) REFERENCES virtual_rooms(id) ON DELETE CASCADE,
    -- MindForge Community Module Database Setup
    -- MariaDB/MySQL Script

    -- Create database if it doesn't exist
    CREATE DATABASE IF NOT EXISTS mindforge_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
    USE mindforge_db;

    -- Cleanup duplicate table names created by earlier desktop builds
    DROP TABLE IF EXISTS users;
    DROP TABLE IF EXISTS shared_tasks;
    DROP TABLE IF EXISTS claims;
    DROP TABLE IF EXISTS chat_messages;
    DROP TABLE IF EXISTS virtual_rooms;

    -- Original user table
    CREATE TABLE IF NOT EXISTS `user` (
        id INT AUTO_INCREMENT PRIMARY KEY,
        username VARCHAR(50) NOT NULL UNIQUE,
        email VARCHAR(100) NOT NULL,
        password VARCHAR(255) NOT NULL,
        first_name VARCHAR(50),
        last_name VARCHAR(50),
        role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        INDEX idx_username (username),
        INDEX idx_email (email),
        INDEX idx_role (role)
    );

    -- Original virtual room table
    CREATE TABLE IF NOT EXISTS virtual_room (
        id INT AUTO_INCREMENT PRIMARY KEY,
        name VARCHAR(100) NOT NULL,
        description TEXT,
        room_type VARCHAR(50),
        is_active BOOLEAN DEFAULT TRUE,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        INDEX idx_name (name),
        INDEX idx_active (is_active)
    );

    -- Participants table (kept as existing name)
    CREATE TABLE IF NOT EXISTS virtual_room_participants (
        id INT AUTO_INCREMENT PRIMARY KEY,
        virtual_room_id INT NOT NULL,
        user_id INT NOT NULL,
        joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        is_active BOOLEAN DEFAULT TRUE,
        FOREIGN KEY (virtual_room_id) REFERENCES virtual_room(id) ON DELETE CASCADE,
        FOREIGN KEY (user_id) REFERENCES `user`(id) ON DELETE CASCADE,
        UNIQUE KEY unique_room_user (virtual_room_id, user_id),
        INDEX idx_room_active (virtual_room_id, is_active),
        INDEX idx_user_active (user_id, is_active)
    );

    -- Original chat message table
    CREATE TABLE IF NOT EXISTS chat_message (
        id INT AUTO_INCREMENT PRIMARY KEY,
        content TEXT NOT NULL,
        is_edited BOOLEAN DEFAULT FALSE,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        edited_at TIMESTAMP NULL,
        sender_id INT NOT NULL,
        virtual_room_id INT NOT NULL,
        FOREIGN KEY (sender_id) REFERENCES `user`(id) ON DELETE CASCADE,
        FOREIGN KEY (virtual_room_id) REFERENCES virtual_room(id) ON DELETE CASCADE,
        INDEX idx_room_created (virtual_room_id, created_at),
        INDEX idx_sender (sender_id)
    );

    -- Original shared task table
    CREATE TABLE IF NOT EXISTS shared_task (
        id INT AUTO_INCREMENT PRIMARY KEY,
        title VARCHAR(150) NOT NULL,
        description TEXT,
        status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
        category ENUM('TECH_SKILLS', 'SOFT_SKILLS', 'PHYSICAL', 'CREATIVE') NOT NULL,
        difficulty ENUM('EASY', 'MEDIUM', 'HARD'),
        attachment VARCHAR(500),
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        responded_at TIMESTAMP NULL,
        updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
        shared_by_id INT NOT NULL,
        shared_with_id INT NOT NULL,
        FOREIGN KEY (shared_by_id) REFERENCES `user`(id) ON DELETE CASCADE,
        FOREIGN KEY (shared_with_id) REFERENCES `user`(id) ON DELETE CASCADE,
        INDEX idx_shared_by (shared_by_id),
        INDEX idx_shared_with (shared_with_id),
        INDEX idx_status (status),
        INDEX idx_category (category),
        INDEX idx_created (created_at)
    );

    -- Original claim table
    CREATE TABLE IF NOT EXISTS claim (
        id INT AUTO_INCREMENT PRIMARY KEY,
        title VARCHAR(150) NOT NULL,
        description TEXT NOT NULL,
        status ENUM('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED') NOT NULL DEFAULT 'OPEN',
        priority ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') NOT NULL DEFAULT 'MEDIUM',
        admin_notes TEXT,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
        resolved_at TIMESTAMP NULL,
        created_by_id INT NOT NULL,
        assigned_to_id INT NULL,
        FOREIGN KEY (created_by_id) REFERENCES `user`(id) ON DELETE CASCADE,
        FOREIGN KEY (assigned_to_id) REFERENCES `user`(id) ON DELETE SET NULL,
        INDEX idx_created_by (created_by_id),
        INDEX idx_assigned_to (assigned_to_id),
        INDEX idx_status (status),
        INDEX idx_priority (priority),
        INDEX idx_created (created_at)
    );

    -- Seed users
    INSERT IGNORE INTO `user` (username, email, password, first_name, last_name, role) VALUES
    ('admin', 'admin@mindforge.com', 'admin123', 'Admin', 'User', 'ROLE_ADMIN'),
    ('alice', 'alice@mindforge.com', 'alice123', 'Alice', 'Johnson', 'ROLE_USER'),
    ('bob', 'bob@mindforge.com', 'bob123', 'Bob', 'Smith', 'ROLE_USER'),
    ('charlie', 'charlie@mindforge.com', 'charlie123', 'Charlie', 'Brown', 'ROLE_USER'),
    ('diana', 'diana@mindforge.com', 'diana123', 'Diana', 'Wilson', 'ROLE_USER');

    -- Seed rooms
    INSERT IGNORE INTO virtual_room (name, description, room_type) VALUES
    ('General', 'General discussion room for all topics', 'public'),
    ('Tech Talk', 'Technical discussions and programming help', 'public'),
    ('Random', 'Random conversations and off-topic discussions', 'public'),
    ('Help Desk', 'Get help and support from the community', 'support'),
    ('Project Ideas', 'Share and discuss project ideas', 'public');

    -- Add all users as participants to General room
    INSERT IGNORE INTO virtual_room_participants (virtual_room_id, user_id)
    SELECT r.id, u.id
    FROM virtual_room r, `user` u
    WHERE r.name = 'General';

    -- Seed challenges
    INSERT IGNORE INTO shared_task (title, description, category, difficulty, shared_by_id, shared_with_id) VALUES
    ('Learn React Hooks', 'Complete a tutorial on React Hooks and build a small project', 'TECH_SKILLS', 'MEDIUM',
     (SELECT id FROM `user` WHERE username = 'alice'),
     (SELECT id FROM `user` WHERE username = 'bob')),
    ('Public Speaking Challenge', 'Give a 5-minute presentation on any topic', 'SOFT_SKILLS', 'HARD',
     (SELECT id FROM `user` WHERE username = 'bob'),
     (SELECT id FROM `user` WHERE username = 'charlie')),
    ('Daily Exercise', 'Exercise for 30 minutes daily for a week', 'PHYSICAL', 'EASY',
     (SELECT id FROM `user` WHERE username = 'charlie'),
     (SELECT id FROM `user` WHERE username = 'diana'));

    -- Seed claims
    INSERT IGNORE INTO claim (title, description, priority, created_by_id) VALUES
    ('Cannot access virtual rooms', 'I am unable to join any virtual rooms. Getting permission denied error.', 'HIGH',
     (SELECT id FROM `user` WHERE username = 'bob')),
    ('Feature request: Dark mode', 'Would love to have a dark mode option for the application interface.', 'LOW',
     (SELECT id FROM `user` WHERE username = 'alice')),
    ('Bug: Messages not loading', 'Chat messages are not loading properly in the Tech Talk room.', 'MEDIUM',
     (SELECT id FROM `user` WHERE username = 'charlie'));

    COMMIT;

    -- Setup summary
    SELECT 'Database setup completed!' as Status;
    SELECT COUNT(*) as 'Total Users' FROM `user`;
    SELECT COUNT(*) as 'Total Rooms' FROM virtual_room;
    SELECT COUNT(*) as 'Total Participants' FROM virtual_room_participants;
    SELECT COUNT(*) as 'Total Challenges' FROM shared_task;
    SELECT COUNT(*) as 'Total Tickets' FROM claim;