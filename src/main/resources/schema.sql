DROP TABLE IF EXISTS work_logs;
DROP TABLE IF EXISTS projects;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE projects (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    client_name VARCHAR(150)
);

CREATE TABLE work_logs (
    id         SERIAL PRIMARY KEY,
    work_date  DATE NOT NULL,
    hours      NUMERIC(5,2) NOT NULL,
    category   VARCHAR(50),
    note       VARCHAR(255),
    user_id    INT NOT NULL REFERENCES users(id),
    project_id INT NOT NULL REFERENCES projects(id)
);
