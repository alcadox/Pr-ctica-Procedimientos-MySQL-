import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;

public class Main {
    public static void main(String[] args) {

        /*
        Statement → para ejecutar SQL normal (SELECT, CREATE FUNCTION…)

        CallableStatement → para llamar funciones y procedimientos

        Función:
        {? = call nombre_funcion(?)}
        → registerOutParameter(1, tipo)

        Procedimiento:
        {call nombre_procedimiento(?, ?, ?)}

        ResultSet → recorrer filas de una consulta

        try-with-resources → cierra solo conexión y statements
        */

        // Datos de conexión a la base de datos MySQL
        String url = "jdbc:mysql://localhost:3306/practica?useSSL=false";
        String usuario = "root";
        String contrasena = "practica";

        // try-with-resources: cierra conexión y Statement automáticamente
        try (Connection conexion = DriverManager.getConnection(url, usuario, contrasena);
             Statement st = conexion.createStatement()) {

            // (comentado porque ya la cree antes)
            /*
            String funcion = new String(Files.readAllBytes(
                    Paths.get("src/main/resources/calcular_salario_maximo.sql")
            ));
            st.execute(funcion);
            */

            System.out.println("===== SALARIOS MÁXIMOS POR DEPARTAMENTO =====");

            // Consultamos todos los departamentos de la tabla
            ResultSet departamentos = st.executeQuery("SELECT dept_no, dnombre FROM departamentos");

            // Recorremos cada departamento uno a uno
            while (departamentos.next()) {

                // Obtenemos número y nombre del departamento
                int deptNo = departamentos.getInt("dept_no");
                String nombreDept = departamentos.getString("dnombre");

                // Preparar llamada a la función almacenada
                // ? = valor devuelto por la función
                // ? = parámetro de entrada
                CallableStatement cs = conexion.prepareCall("{? = call calcular_salario_maximo(?)}");

                // Indicamos que el primer parámetro es de salida (DECIMAL)
                cs.registerOutParameter(1, Types.DECIMAL);

                // Pasamos el número de departamento a la función
                cs.setInt(2, deptNo);

                // Ejecutamos la función
                cs.execute();

                // Recuperamos el salario máximo devuelto
                double salarioMax = cs.getDouble(1);

                // Mostramos el resultado
                System.out.printf("Dept %d (%s) → Salario máximo: %.2f\n",
                        deptNo, nombreDept, salarioMax);

                // Cerramos el CallableStatement
                cs.close();
            }

            // Igual que la función, cargamos el SQL del procedimiento

            /*
            String procedimiento = new String(Files.readAllBytes(
                    Paths.get("src/main/resources/calcular_estadisticas_departamento.sql")
            ));
            st.execute(procedimiento);
            */

            System.out.println("\n===== ESTADÍSTICAS DEPARTAMENTOS =====");

            // Volvemos a consultar todos los departamentos
            departamentos = st.executeQuery("SELECT dept_no, dnombre FROM departamentos");

            while (departamentos.next()) {

                int deptNo = departamentos.getInt("dept_no");
                String nombreDept = departamentos.getString("dnombre");

                // Llamada al procedimiento almacenado
                CallableStatement cs = conexion.prepareCall(
                        "{call calcular_estadisticas_departamento(?, ?, ?)}"
                );

                // Primer parámetro: entrada -> número de departamento
                cs.setInt(1, deptNo);

                // Segundo parámetro: salida -> número de empleados
                cs.registerOutParameter(2, Types.INTEGER);

                // Tercer parámetro: salida -> salario medio
                cs.registerOutParameter(3, Types.DECIMAL);

                // Ejecutamos el procedimiento
                cs.execute();

                // Recuperamos los valores de salida
                int numEmpleados = cs.getInt(2);
                double salarioMedio = cs.getDouble(3);

                // Mostramos la información
                System.out.printf("Dept %d (%s) → Empleados: %d | Salario medio: %.2f\n",
                        deptNo, nombreDept, numEmpleados, salarioMedio);

                cs.close();
            }
        } catch (SQLException e) {
            // Captura de errores SQL
            System.out.println("Error: " + e.getMessage());
        }
    }
}