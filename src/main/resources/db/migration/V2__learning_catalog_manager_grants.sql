CREATE TABLE learning_catalog_manager_grants (
    username VARCHAR(254) NOT NULL PRIMARY KEY,
    modules JSON NOT NULL
) CHARACTER SET utf8mb4;
