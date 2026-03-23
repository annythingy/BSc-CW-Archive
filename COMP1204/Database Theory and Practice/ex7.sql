SELECT hotelID
--count the occurences of reviewID regarding the same hotelID
FROM (SELECT hotelID, COUNT(reviewID) AS numReviews FROM Reviews GROUP BY hotelID)
--find hotels with more than 10 reviews
WHERE numReviews>10;