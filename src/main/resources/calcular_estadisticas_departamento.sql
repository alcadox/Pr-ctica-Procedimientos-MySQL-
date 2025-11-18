CREATE PROCEDURE calcular_estadisticas_departamento(
    IN p_dept INT,
    OUT num_empleados INT,
    OUT salario_medio DECIMAL(10,2)
)
    BEGIN
        DECLARE existe INT;

        -- Comprobar si existe el departamento
        SELECT COUNT(*) INTO existe
        FROM departamentos
        WHERE dept_no = p_dept;

        IF existe = 0 THEN
                SET num_empleados = -1;
                SET salario_medio = -1;
        ELSE
                -- Contar empleados
            SELECT COUNT(*) INTO num_empleados
            FROM empleados
            WHERE dept_no = p_dept;

            IF num_empleados = 0 THEN
                SET salario_medio = 0;
            ELSE
                SELECT AVG(salario) INTO salario_medio
                FROM empleados
                WHERE dept_no = p_dept;
            END IF;
        END IF;
    END