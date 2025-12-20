INSERT INTO doctors (id, name) VALUES
(1, 'Иван Иванов'),
(2, 'Мария Петрова'),
(3, 'Сергей Смирнов');

INSERT INTO time_slots (id, begin_time, reserved, doctor_id) VALUES
(1, '2024-04-25 09:00:00+03', false, 1),
(2, '2024-04-25 09:30:00+03', true, 1),
(3, '2024-04-25 10:00:00+03', false, 2),
(4, '2024-04-25 10:30:00+03', false, 2),
(5, '2024-04-25 11:00:00+03', false, 3);