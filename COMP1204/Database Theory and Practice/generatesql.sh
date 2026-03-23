#!/bin/bash
awk '
BEGIN {
#creation of the table based on the original relation schema
	print "DROP TABLE IF EXISTS HotelReviews;"
	print "CREATE TABLE HotelReviews (reviewID INT PRIMARY KEY, hotelID INT, overallRating DECIMAL (1.1), avgPrice INT, hotelUrl VARCHAR(255), author VARCHAR(255) NOT NULL, content TEXT, date VARCHAR(255) NOT NULL, numReaders INT, numHelpful INT, overall INT, value INT, rooms INT, location INT, cleanliness INT, checkIn INT, service INT, businessService INT);\n"
	#all tags are wrapped in angle brackets - the field separator uses the closing one to differentiate between the two columns
	FS = ">"
	#record separator marking every line break as end of the record
	#used it to avoid the "^M" endings of strings
	RS = "\r\n"
}

{
	#doubling all the single and double quotes to avoid errors while inserting string values
	gsub(/\047/, "\047\047", $0)
	gsub(/\042/, "\042\042", $0)
	
	#to get the hotel ID number
	#split the filename by the underscore, then take the last element of the array and remove the file extention
	arr = split(FILENAME, fn, "_")
	split (fn[arr], hotID, ".")
	hotelID=hotID[1]

	#for every record awk checks which tag is being inspected, acquiring the needed values
	
	#getting information about the hotel
	#those values get overwritten only after the whole .dat file has been gone through, since they only appear in its beginning
	if($1=="<Overall Rating"){overallRating=$2}
	else if($1=="<Avg. Price"){avgPrice=$2}
	else if($1=="<URL"){hotelUrl=$2}
	#getting information about the reviews
	else if($1=="<Author"){author=$2}
	else if($1=="<Content"){content=$2}
	else if($1=="<Date"){date=$2}
	#the img tag is an exception and its value is collected differently
	#the record is split at the quotes - the middle element is the link in question
	else if($2==""){
		split($0, link, "\"\"")
		img = link[2]   
	}
	else if($1=="<No. Reader"){numReaders=$2}
	else if($1=="<No. Helpful"){numHelpful=$2}
	else if($1=="<Overall"){overall=$2}
	else if($1=="<Value"){value=$2}
	else if($1=="<Rooms"){rooms=$2}
	else if($1=="<Location"){location=$2}
	else if($1=="<Cleanliness"){cleanliness=$2}
	else if($1=="<Check in / front desk"){checkIn=$2}
	else if($1=="<Service"){service=$2}
	#the last tag marks the end of a review
	#all the values needed for the current row have been stored
	else if($1=="<Business service"){
		businessService=$2

		#every review gets a unique identifying number
		reviewID += 1
		#all rows are created and inserted
		printf "\nINSERT INTO HotelReviews (reviewID, hotelID, overallRating, avgPrice, hotelUrl, author, content, date, numReaders, numHelpful, overall, value, rooms, location, cleanliness, checkIn, service, businessService) \nVALUES "
		printf "( %06d, %d, %.1f, '\''%s'\'', '\''%s'\'', '\''%s'\'', '\''%s'\'', '\''%s'\'', %d, %d, %d, %d, %d, %d, %d, %d, %d, %d );\n", reviewID, hotelID, overallRating, avgPrice, hotelUrl, author, content, date, numReaders, numHelpful, overall, value, rooms, location, cleanliness, checkIn, service, businessService
	}
}
#all hotel .dat files in the parameter folder are inspected
#the result is output in the sql file
#if a file with the same name exists, it gets overwritten
' $1/hotel_*.dat > hotelreviews.sql
