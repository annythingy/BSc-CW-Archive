INSERT INTO Salesman(salesman_id, name, city, commission) 
	VALUES(1, "Anna Limp",      "Southampton", 0.4),
		  (2, "Edward Abraham", "Plovdiv",     0.5);
INSERT INTO Customer(customer_id, cust_name, city, grade, salesman_id) 
	VALUES(8, "George Jones",   "Plovdiv", 3, 2),
		  (9, "Victoria Smith", "Sofia",   5, 1);
INSERT INTO Orders(ord_no, purch_amt, ord_date, customer_id, salesman_id) 
	VALUES(1, 1.5, "2017-12-21", 8, 2),
		  (2, 7.0, "2017-10-03", 9, 1);