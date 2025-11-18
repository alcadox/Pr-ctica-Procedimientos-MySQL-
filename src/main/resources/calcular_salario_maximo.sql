CREATE FUNCTION calcular_salario_maximo(p_dept INT)
    RETURNS DECIMAL(10,2)
    DETERMINISTIC
BEGIN
    DECLARE salario_max DECIMAL(10,2);

    -- Comprobar si el departamento existe
    IF (SELECT COUNT(*) FROM departamentos WHERE dept_no = p_dept) = 0 THEN
        RETURN -1;
END IF;

    -- Obtener salario máximo
SELECT MAX(salario) INTO salario_max
FROM empleados
WHERE dept_no = p_dept;

-- Si no tiene empleados
IF salario_max IS NULL THEN
        RETURN 0;
END IF;

RETURN salario_max;
END
