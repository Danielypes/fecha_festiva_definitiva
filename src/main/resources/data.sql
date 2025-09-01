INSERT INTO country(id,name,code) VALUES (1,'Colombia','CO') ON CONFLICT DO NOTHING;
INSERT INTO holiday_type(id,name,mode) VALUES
 (1,'Fijo',1),
 (2,'Puente festivo',2),
 (3,'Basado en Pascua',3),
 (4,'Pascua + Puente',4)
 ON CONFLICT DO NOTHING;
-- Seed holidays for Colombia (country_id = 1)
-- Fixed (mode 1), Bridge (mode 2), Easter-based (mode 3), Easter+Bridge (mode 4)
INSERT INTO holiday(country_id, type_id, name, month, day, easter_offset) VALUES
 (1,1,'Año nuevo',1,1,NULL),
 (1,2,'Santos Reyes',1,6,NULL),
 (1,2,'San José',3,19,NULL),
 (1,3,'Jueves Santo',NULL,NULL,-3),
 (1,3,'Viernes Santo',NULL,NULL,-2),
 (1,3,'Domingo de Pascua',NULL,NULL,0),
 (1,1,'Día del Trabajo',5,1,NULL),
 (1,4,'Ascensión del Señor',NULL,NULL,40),
 (1,4,'Corpus Christi',NULL,NULL,61),
 (1,4,'Sagrado Corazón de Jesús',NULL,NULL,68),
 (1,2,'San Pedro y San Pablo',6,29,NULL),
 (1,1,'Independencia de Colombia',7,20,NULL),
 (1,1,'Batalla de Boyacá',8,7,NULL),
 (1,2,'Asunción de la Virgen',8,15,NULL),
 (1,2,'Día de la Raza',10,12,NULL),
 (1,2,'Todos los Santos',11,1,NULL),
 (1,2,'Independencia de Cartagena',11,11,NULL),
 (1,1,'Inmaculada Concepción',12,8,NULL),
 (1,1,'Navidad',12,25,NULL)
 ON CONFLICT DO NOTHING;
