CREATE DATABASE IF NOT EXISTS task_tracker;
USE task_tracker;

CREATE TABLE project(
                        id INT PRIMARY KEY AUTO_INCREMENT NOT NULL,
                        name VARCHAR(100) NULL UNIQUE,
                        description TEXT
);

CREATE TABLE task(
                     id INT PRIMARY KEY NOT NULL AUTO_INCREMENT,
                     title VARCHAR(100) NOT NULL,
                     description TEXT(500),

                     status ENUM('TODO','IN_PROGRESS','BLOCKED', 'DONE') DEFAULT 'TODO',
                     priority ENUM ('LOW' , 'MEDIUM' , 'HIGH') DEFAULT 'MEDIUM',

                     due_date DATE NULL,
                     project_id INT NOT NULL ,
                     createdAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                     updatedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                     FOREIGN KEY (project_id) REFERENCES project(id),

                     UNIQUE KEY unique_project (project_id , title),

                     CONSTRAINT check_due_date
                         CHECK (due_date >= createdAt),

                     CONSTRAINT title_char_length
                         CHECK(length(trim(BOTH ' ' FROM title)) BETWEEN 3 and 100)
);

CREATE INDEX idx_task_sorting ON task (due_date ASC, priority DESC, id ASC);

CREATE INDEX idx_task_filters ON task (status, project_id);

INSERT INTO project (name, description) VALUES
                                            ('E-Commerce Website', 'Building a full-stack retail application with Spring Boot backend'),
                                            ('Mobile Core App', 'Developing Android and iOS versions for enterprise clients'),
                                            ('DevOps e', 'Setting CI/CD pipelines, Docker networks, and monitoring');


SELECT * FROM task AS t
                  INNER JOIN project AS p
                             ON t.project_id = p.Id;

