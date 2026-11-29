-- Sample seed data for local development.
-- All document numbers, emails and passwords are fictional and non-functional.
-- Never commit real credentials. Copy this file, replace the values and keep
-- that copy outside version control.

-- STUDENTS  (login: firstName, password: document_number)
IF NOT EXISTS (SELECT 1 FROM dbo.student WHERE document_number = '00000001')
  INSERT INTO dbo.student (student_code, document_type, document_number, first_name, last_name, status)
  VALUES ('EST-INI-01', 'DNI', '00000001', 'Sample', 'StudentA', 1);

IF NOT EXISTS (SELECT 1 FROM dbo.student WHERE document_number = '00000002')
  INSERT INTO dbo.student (student_code, document_type, document_number, first_name, last_name, status)
  VALUES ('EST-PRI-01', 'DNI', '00000002', 'Sample', 'StudentB', 1);

IF NOT EXISTS (SELECT 1 FROM dbo.student WHERE document_number = '00000003')
  INSERT INTO dbo.student (student_code, document_type, document_number, first_name, last_name, status)
  VALUES ('EST-SEC-01', 'DNI', '00000003', 'Sample', 'StudentC', 1);

-- TEACHERS  (login: email, password: document_number)
IF NOT EXISTS (SELECT 1 FROM dbo.teacher WHERE email = 'sample.teachera@example.com')
  INSERT INTO dbo.teacher (document_type, document_number, first_name, last_name, specialty, phone, email, hire_date, status)
  VALUES ('DNI', '00000011', 'Sample', 'TeacherA', 'Initial Education', '900000001', 'sample.teachera@example.com', '2024-03-01', 1);

IF NOT EXISTS (SELECT 1 FROM dbo.teacher WHERE email = 'sample.teacherb@example.com')
  INSERT INTO dbo.teacher (document_type, document_number, first_name, last_name, specialty, phone, email, hire_date, status)
  VALUES ('DNI', '00000012', 'Sample', 'TeacherB', 'Primary Education', '900000002', 'sample.teacherb@example.com', '2024-03-01', 1);

IF NOT EXISTS (SELECT 1 FROM dbo.teacher WHERE email = 'sample.teacherc@example.com')
  INSERT INTO dbo.teacher (document_type, document_number, first_name, last_name, specialty, phone, email, hire_date, status)
  VALUES ('DNI', '00000013', 'Sample', 'TeacherC', 'Secondary Education', '900000003', 'sample.teacherc@example.com', '2024-03-01', 1);

-- ADMINISTRATOR
-- Replace <ADMIN_PASSWORD> with the actual password before running this script.
IF OBJECT_ID('dbo.administrator', 'U') IS NULL
  CREATE TABLE dbo.administrator (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'ADMINISTRADOR'
  );

IF NOT EXISTS (SELECT 1 FROM dbo.administrator WHERE correo = 'admin@example.com')
  INSERT INTO dbo.administrator (nombre, correo, password, rol)
  VALUES ('Administrator', 'admin@example.com', '<ADMIN_PASSWORD>', 'ADMINISTRADOR');
