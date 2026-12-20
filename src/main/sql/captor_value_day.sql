CREATE OR REPLACE VIEW captor_value_day AS
SELECT cv.captor, c.name, CONVERT ('max' USING utf8mb4) AS type, MAX(CAST(cv.value AS DECIMAL(20,6))) AS value, DATE(cv.date) AS date_c
	FROM captor_value AS cv
	LEFT JOIN captor AS c ON c.id = cv.captor
	GROUP BY date_c, captor
UNION
SELECT cv.captor, c.name, CONVERT ('min' USING utf8mb4) AS type, MIN(CAST(cv.value AS DECIMAL(20,6))) AS value, DATE(cv.date) AS date_c
	FROM captor_value AS cv
	LEFT JOIN captor AS c ON c.id = cv.captor
	WHERE cv.value != 'nan' 
	GROUP BY date_c, captor;