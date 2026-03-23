--The first step of the database normalisation is creating the new tables, derived from the original table
DROP TABLE IF EXISTS Hotels;
CREATE TABLE Hotels(
hotelID INT PRIMARY KEY,
overallRating DECIMAL(1.1),
avgPrice VARCHAR(255),
hotelUrl VARCHAR(255)
);
--SQLite doesnt use static typing, but
--in this form, the queries can be used in generic SQL engines
DROP TABLE IF EXISTS Reviews;
CREATE TABLE Reviews(
reviewID INT PRIMARY KEY,
hotelID INT, 
author VARCHAR(255),
content TEXT,
date VARCHAR(255),
img VARCHAR(255),
numReaders INT,
numHelpful INT,
overall INT,
value INT,
rooms INT,
location INT,
cleanliness INT,
checkIn INT,
service INT,
businessService INT,
FOREIGN KEY(hotelID) REFERENCES hotelID(Hotels)
);