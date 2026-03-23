SELECT ord_no, cust_name, purch_amt, Salesman.name, commission, ord_date 
FROM Orders 
INNER JOIN Salesman 
	ON Salesman.salesman_id=Orders.salesman_id
INNER JOIN Customer 
	ON Customer.customer_id=Orders.customer_id;