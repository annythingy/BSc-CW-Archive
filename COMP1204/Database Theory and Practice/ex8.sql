SELECT HighRated.hotelID FROM 
(SELECT hotelID FROM Hotels WHERE overallRating>3) AS HighRated
	INNER JOIN --intersection of highly rated and ultra clean hotels
--given a selection of hotels and the average value of their "cleanliness" attribute, take out only the ones that follow the condition of >=5
--values of -1 will be considered NULL
(SELECT hotelID FROM (SELECT hotelID, AVG(NULLIF(cleanliness, -1)) AS averageCleanliness FROM Reviews GROUP BY hotelID) WHERE averageCleanliness>=5) AS HighCleanliness
	ON HighRated.hotelID=HighCleanliness.hotelID;