--find the number of hotels reviewed per author
SELECT author, reviewedHotels 
--check the number of reviews by that user to apply the condition
FROM (SELECT author, COUNT(hotelID) AS reviewedHotels, COUNT(reviewID) AS entries FROM Reviews GROUP BY author) 
--only display the authors with at least 2 reviews
WHERE entries>2;