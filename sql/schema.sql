
DROP DATABASE IF EXISTS task_tracker;
CREATE DATABASE task_tracker;
USE task_tracker;

CREATE TABLE project(
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

CREATE TABLE task(
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(500),

    status ENUM('TODO', 'IN_PROGRESS', 'BLOCKED', 'DONE') NOT NULL DEFAULT 'TODO',


    priority ENUM('LOW', 'MEDIUM', 'HIGH') NOT NULL DEFAULT 'MEDIUM',

    due_date DATE NULL,


    due_date_missing BOOLEAN GENERATED ALWAYS AS (due_date IS NULL) STORED,

    project_id INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (project_id) REFERENCES project(id),

    UNIQUE KEY unique_project (project_id, title),

    CONSTRAINT title_char_length
        CHECK (CHAR_LENGTH(TRIM(title)) BETWEEN 3 AND 100)
);


CREATE INDEX idx_task_order ON task (due_date_missing, due_date, priority DESC, id);
CREATE INDEX idx_task_status_order ON task (status, due_date_missing, due_date, priority DESC, id);
CREATE INDEX idx_task_project_order ON task (project_id, due_date_missing, due_date, priority DESC, id);

INSERT INTO project (name, description) VALUES
    ('E-Commerce Website', 'Building a full-stack retail application with Spring Boot backend'),
    ('Mobile Core App', 'Developing Android and iOS versions for enterprise clients'),
    ('DevOps e', 'Setting CI/CD pipelines, Docker networks, and monitoring');
