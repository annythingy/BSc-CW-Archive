--since hotelID is the primary key, only the distinct values should be taken out
--with their corresponding other attributes
INSERT INTO Hotels 
SELECT DISTINCT hotelID, overallRating, avgPrice, hotelUrl 
FROM HotelReviews;

INSERT INTO Reviews 
SELECT reviewID, hotelID, author, content, date,img, numReaders, numHelpful, overall, value, rooms, location, cleanliness, checkIn, service, businessService 
FROM HotelReviews;
--the original table is no longer needed
DROP TABLE HotelReviews;