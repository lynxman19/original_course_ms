-- Создание таблицы doctors
CREATE TABLE doctors (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         name VARCHAR(100) NOT NULL
);

-- Создание таблицы timeSlots
CREATE TABLE time_slots (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           begin_time TIMESTAMP WITH TIME ZONE NOT NULL,
                           reserved BOOLEAN NOT NULL DEFAULT FALSE,
                           doctor_id BIGINT NOT NULL,
                           FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
);