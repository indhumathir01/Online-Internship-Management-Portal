-- =====================================================================
--  Online Internship Management Portal  -  SAMPLE (DEMO) DATA
--  Run this AFTER schema.sql.
--
--  Demo logins
--  -----------------------------------------------------------
--   Admin    admin@portal.com        Admin@123
--   Company  hr@technova.com         Password@123
--   Company  careers@greenleaf.com   Password@123
--   Company  talent@finedge.com      Password@123
--   Student  aarav@student.com       Password@123
--   Student  priya@student.com       Password@123
--   Student  rohan@student.com       Password@123
--   Student  sneha@student.com       Password@123
--  -----------------------------------------------------------
--  (Passwords are stored as PBKDF2 hashes, never as plain text.)
-- =====================================================================

USE internship_portal;

-- ---------- USERS (ids are fixed so the rows below can refer to them) ----------
INSERT INTO users (id, full_name, email, password_hash, role, phone) VALUES
(1, 'System Admin',   'admin@portal.com',      '65536:5NRzPmEy4V7JnAXj4Aodqw==:IxAGtSG+Q88WOA6645DwI/ccV+aeE+g8/9fB4Ikijc4=', 'ADMIN',   NULL),
(2, 'Neha Kapoor',    'hr@technova.com',       '65536:0RPbfCND1iYBBFg7LF9K1A==:Lm7DrHdeq+PjK2Gz80IDaVcMRV65iMCq1sWpBcRvwug=', 'COMPANY', '9876500001'),
(3, 'Rahul Menon',    'careers@greenleaf.com', '65536:0RPbfCND1iYBBFg7LF9K1A==:Lm7DrHdeq+PjK2Gz80IDaVcMRV65iMCq1sWpBcRvwug=', 'COMPANY', '9876500002'),
(4, 'Anita Desai',    'talent@finedge.com',    '65536:0RPbfCND1iYBBFg7LF9K1A==:Lm7DrHdeq+PjK2Gz80IDaVcMRV65iMCq1sWpBcRvwug=', 'COMPANY', '9876500003'),
(5, 'Aarav Sharma',   'aarav@student.com',     '65536:0RPbfCND1iYBBFg7LF9K1A==:Lm7DrHdeq+PjK2Gz80IDaVcMRV65iMCq1sWpBcRvwug=', 'STUDENT', '9123400001'),
(6, 'Priya Nair',     'priya@student.com',     '65536:0RPbfCND1iYBBFg7LF9K1A==:Lm7DrHdeq+PjK2Gz80IDaVcMRV65iMCq1sWpBcRvwug=', 'STUDENT', '9123400002'),
(7, 'Rohan Verma',    'rohan@student.com',     '65536:0RPbfCND1iYBBFg7LF9K1A==:Lm7DrHdeq+PjK2Gz80IDaVcMRV65iMCq1sWpBcRvwug=', 'STUDENT', '9123400003'),
(8, 'Sneha Iyer',     'sneha@student.com',     '65536:0RPbfCND1iYBBFg7LF9K1A==:Lm7DrHdeq+PjK2Gz80IDaVcMRV65iMCq1sWpBcRvwug=', 'STUDENT', '9123400004');

-- ---------- COMPANY PROFILES ----------
INSERT INTO company_profiles (user_id, company_name, industry, website, location, description) VALUES
(2, 'TechNova Solutions', 'Information Technology', 'https://technova.example.com',  'Bengaluru', 'Product engineering company building cloud and AI software for global clients.'),
(3, 'GreenLeaf Energy',   'Renewable Energy',       'https://greenleaf.example.com', 'Pune',      'Solar and wind energy company working on sustainable power for small cities.'),
(4, 'FinEdge Capital',    'Finance & Banking',      'https://finedge.example.com',   'Mumbai',    'Fintech firm offering investment analytics and digital banking tools.');

-- ---------- STUDENT PROFILES ----------
INSERT INTO student_profiles (user_id, college, course, year_of_study, skills, resume_link, about) VALUES
(5, 'National Institute of Technology', 'B.Tech Computer Science', 3, 'Java, SQL, HTML, CSS, JavaScript', 'https://drive.example.com/aarav-resume', 'Curious about backend development and databases.'),
(6, 'St. Xavier''s College',            'B.Sc Data Science',       2, 'Python, Pandas, Excel, Statistics', 'https://drive.example.com/priya-resume', 'Enjoys turning raw data into useful insights.'),
(7, 'City Engineering College',         'B.E Electrical',          4, 'MATLAB, AutoCAD, Solar PV basics', NULL,                                    'Interested in renewable energy projects.'),
(8, 'University School of Management',  'BBA Finance',             3, 'Excel, Financial Modelling, Communication', NULL,                          'Aspiring financial analyst.');

-- ---------- INTERNSHIPS (deadlines are relative to today, so they never expire) ----------
INSERT INTO internships (id, company_id, title, description, location, work_mode, duration_months, stipend, skills_required, openings, deadline, status) VALUES
(1, 2, 'Java Backend Developer Intern',
 'Work with our backend team to build REST APIs using Java and MySQL. You will write clean code, fix bugs and take part in code reviews.',
 'Bengaluru', 'Hybrid', 6, 20000, 'Java, SQL, REST, Git', 3, DATE_ADD(CURDATE(), INTERVAL 30 DAY), 'OPEN'),
(2, 2, 'Frontend Web Developer Intern',
 'Build responsive web pages and dashboards using HTML, CSS and JavaScript. Work closely with designers to bring ideas to life.',
 'Remote', 'Remote', 3, 15000, 'HTML, CSS, JavaScript', 2, DATE_ADD(CURDATE(), INTERVAL 20 DAY), 'OPEN'),
(3, 2, 'AI / Machine Learning Intern',
 'Assist the data science team in cleaning data, training simple models and presenting results.',
 'Bengaluru', 'On-site', 4, 25000, 'Python, Pandas, Scikit-learn', 2, DATE_ADD(CURDATE(), INTERVAL 45 DAY), 'OPEN'),
(4, 3, 'Solar Project Engineering Intern',
 'Support site surveys, design calculations and performance monitoring of rooftop solar installations.',
 'Pune', 'On-site', 6, 12000, 'AutoCAD, MATLAB, Electrical basics', 4, DATE_ADD(CURDATE(), INTERVAL 25 DAY), 'OPEN'),
(5, 3, 'Sustainability Research Intern',
 'Research energy policies and prepare short reports on emerging green technologies. Fully flexible schedule.',
 'Remote', 'Remote', 2, 0, 'Research, Writing, Excel', 2, DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'OPEN'),
(6, 4, 'Financial Analyst Intern',
 'Analyse company financials, build Excel models and prepare weekly market summaries for the investment team.',
 'Mumbai', 'On-site', 6, 18000, 'Excel, Financial Modelling, Communication', 3, DATE_ADD(CURDATE(), INTERVAL 35 DAY), 'OPEN'),
(7, 4, 'Data Analyst Intern',
 'Use SQL and Python to analyse customer data and create dashboards that help product decisions.',
 'Mumbai', 'Hybrid', 3, 16000, 'SQL, Python, Excel', 2, DATE_ADD(CURDATE(), INTERVAL 28 DAY), 'OPEN'),
(8, 4, 'Digital Marketing Intern (Closed)',
 'This posting is closed and no longer accepts applications - it demonstrates the CLOSED status.',
 'Mumbai', 'Remote', 2, 8000, 'Social Media, Writing', 1, DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'CLOSED');

-- ---------- APPLICATIONS ----------
INSERT INTO applications (internship_id, student_id, cover_letter, status) VALUES
(1, 5, 'I have built several Java and MySQL projects in college and would love to learn from your backend team.', 'SHORTLISTED'),
(2, 5, 'I enjoy building clean, responsive interfaces and have made many small web projects.',                    'APPLIED'),
(3, 6, 'My coursework in data science and Python projects match this role well.',                                'APPLIED'),
(7, 6, 'I am comfortable with SQL queries and love finding patterns in data.',                                   'ACCEPTED'),
(4, 7, 'I have completed a mini project on rooftop solar sizing using MATLAB.',                                  'APPLIED'),
(6, 8, 'I am keen to apply my Excel and financial modelling skills in a real finance team.',                     'REJECTED'),
(7, 8, 'Data-driven decision making interests me and I am learning SQL.',                                        'APPLIED'),
(1, 6, 'I would like to explore backend development alongside my data skills.',                                  'WITHDRAWN');
