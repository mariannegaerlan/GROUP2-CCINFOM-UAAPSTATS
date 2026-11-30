
DROP DATABASE IF EXISTS uaapstats;

SELECT * from team_record_management;

CREATE DATABASE uaapstats;
USE uaapstats;
CREATE TABLE team_record_management(
    schoolCode VARCHAR(4) PRIMARY KEY,
    team_name VARCHAR(35) NOT NULL DEFAULT '',
    year INT(6) NOT NULL,
    coach_ID INT NOT NULL DEFAULT 0,
    team_championships INT DEFAULT 0

);

INSERT INTO team_record_management(schoolCode, team_name, year, coach_ID, team_championships)
VALUES
    ('ADU', 'SOARING FALCONS', 1954, 1011, 1),
    ('ADMU', 'Blue Eagles', 1974, 1012, 12),
    ('DLSU', 'Green Archers', 1986, 1013, 11),
    ('FEU', 'Tamaraws', 1938, 1014, 20),
    ('NU', 'Bulldogs', 1938, 1015, 2),
    ('UE', 'Red Warriors', 1954, 1016, 18),
    ('UPD', 'Fighting Maroons', 1938, 1017, 4),
    ('UST', 'Growling Tigers', 1938, 1018, 18);

CREATE TABLE coach_record_management(
    coach_ID INT PRIMARY KEY, 
    schoolCode VARCHAR(4) NOT NULL,
    last_name VARCHAR(35) NOT NULL,
    first_name VARCHAR(35) NOT NULL,
    contract_start DATE,
    contract_end DATE,
    monthly_salary DOUBLE DEFAULT 0.0, 
    career_championships INT DEFAULT 0,
    coach_status Enum('Active', 'Suspended', 'Retired') NOT NULL DEFAULT 'Active',
 
    CONSTRAINT fk_schoolCode FOREIGN KEY (schoolCode) REFERENCES team_record_management(schoolCode)

);

INSERT INTO coach_record_management(coach_ID,schoolCode, last_name, first_name, contract_start, contract_end,
monthly_salary, career_championships, coach_status) VALUES

(1011,'ADU', 'Racela', 'Nash', '2021-12-01', '9999-12-31', 50000.0, 0, 'Active' ),-- ADU
(1012,'ADMU', 'Alas', 'Louie', '2026-07-10', '9999-12-31', 70000.0, 0, 'Active' ),-- ADMU
(1013, 'DLSU', 'Robinson', 'Topex', '2023-01-19', '9999-12-31', 100000.0, 2, 'Active' ),-- DLSU
(1014, 'FEU', 'Chambers', 'Sean', '2024-03-18', '9999-12-31', 60000.0, 0, 'Active' ),-- FEU
(1015,'NU', 'Napa', 'Jeff', '2020-10-09', '9999-12-31', 80000.0, 0, 'Active' ),-- NU
(1016,'UE', 'Hubalde', 'Paulo', '2026-09-29', '9999-12-31', 40000.0, 0, 'Active' ),-- UE
(1017,'UPD', 'Monteverde', 'Goldwin', '2021-08-13', '9999-12-31', 70000.0, 2, 'Active' ),-- UPD
( 1018,'UST', 'Jarencio', 'Pido', '2006-02-03', '9999-12-31', 90000.0, 1, 'Active' ),-- UST

(1019,'ADMU','Baldwin', 'Thomas', '2020-03-10', '9999-12-31', 90000, 2, 'Suspended' ), -- ADMU
( 1020,'ADMU','Black', 'Norman', '2008-05-14', '2012-12-31', 150000, 5, 'Retired' ), -- ADMU
( 1021,'DLSU', 'Pumaren', 'Franz', '1998-02-21', '2001-12-31', 100000, 3, 'Retired' ); -- DLSU

ALTER TABLE team_record_management ADD CONSTRAINT fk_team_coach
FOREIGN KEY (coach_ID) REFERENCES coach_record_management(coach_ID);

CREATE TABLE player_record_management(
    playerID INT PRIMARY KEY,
    jersey_num INT(2),
    schoolCode VARCHAR(4),
    last_name VARCHAR(16),
    first_name VARCHAR(14),
    age INT(2),
    total_points INT(2),
    total_rebounds INT(2),
    total_assists INT(2),
    total_blocks INT(2),
    total_steals INT(2),
    minutes_played TIME,
    player_status Enum('Bench', 'Active', 'Injured', 'Suspended'),
    CONSTRAINT fk_player_school FOREIGN KEY (schoolCode) REFERENCES team_record_management(schoolCode)
);

INSERT INTO player_record_management(playerID, jersey_num, schoolCode, last_name, first_name, age, total_points, total_rebounds, total_assists, total_blocks, total_steals, minutes_played, player_status)
VALUES
    (1, 9, 'DLSU', 'Pablo', 'Luis', 25, 10, 2, 5, 3, 4, '00:34:10', 'Active'),
    (2, 11, 'DLSU', 'Cortez', 'Jacob', 24, 13, 4, 5, 1, 3, '00:28:39', 'Active');


CREATE TABLE match_record_management(
	match_ID INT PRIMARY KEY NOT NULL AUTO_INCREMENT, 
    match_date DATE DEFAULT NULL, 
    home_teamcode VARCHAR(4) NOT NULL DEFAULT '', 
    away_teamcode VARCHAR(4) NOT NULL DEFAULT '',
    away_score INT NOT NULL DEFAULT 0, 
    home_score INT NOT NULL DEFAULT 0,
    top_scorer INT DEFAULT NULL, 
    venue ENUM( 'Smart Araneta Coliseum', 'Mall of Asia Arena' ) NOT NULL DEFAULT 'Smart Araneta Coliseum',
	match_round Enum('Round 1','Round 2','Semi-Finals','Battle for third','Championship') NOT NULL DEFAULT 'Round 1', 
    season INT DEFAULT 0,
	CONSTRAINT fk_top_scorer FOREIGN KEY (top_scorer) REFERENCES player_record_management(playerID),
	CONSTRAINT fk_home_teamcode FOREIGN KEY (home_teamcode) REFERENCES team_record_management(schoolCode), 
	CONSTRAINT fk_away_teamcode FOREIGN KEY (away_teamcode) REFERENCES team_record_management(schoolCode)
	);

	
    INSERT INTO match_record_management(match_ID, match_date, home_teamcode, away_teamcode, away_score, home_score, 
    top_scorer, venue, match_round, season) VALUES 
    
    (1,'2026-10-31','ADMU','DLSU',76,73,NULL,'Smart Araneta Coliseum','Round 2',89),
    (2,'2026-10-31','NU','UST',71,75,NULL,'Smart Araneta Coliseum','Round 2',89),
    (3,'2026-10-28','ADU','FEU',73,66,NULL,'Smart Araneta Coliseum','Round 2',89),
    (4,'2026-10-28','NU','ADMU',69,65,1,'Smart Araneta Coliseum','Round 2',89),
    (5,'2026-10-25','UST','DLSU',92,80,1,'Smart Araneta Coliseum','Round 2',89);
