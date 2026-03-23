SELECT make_name, model_name, Showroom.Price 
FROM Showroom 
INNER JOIN 
(
	SELECT make.Name AS make_name, 
		   model.Name AS model_name, 
		   model.Id AS model_id 
	FROM Car model, Car make 
	WHERE model.ParentCarId = make.Id
) 
	ON Showroom.CarId = model_id;
