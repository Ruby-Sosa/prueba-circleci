
package com.fca.calidad.integracion;

import java.io.InputStream;
import java.util.List;

import org.dbunit.Assertion;
import org.dbunit.DBTestCase;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.filter.DefaultColumnFilter;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.ext.mysql.MySqlMetadataHandler;
import org.dbunit.operation.DatabaseOperation;

import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;
import com.fca.calidad.unitcrud.servicio.UsuarioServicio;

public class UsuarioServicioIT extends DBTestCase {

        private static final String driver = "com.mysql.cj.jdbc.Driver";
        private static final String url = "jdbc:mysql://localhost:3306/calidadSoftware2026";
        private static final String user = "root";
        private static final String pass = "Rubysosa1";
        private static final String schema = "calidadSoftware2026";

        private IDAOUsuario dao;
        private UsuarioServicio usuarioServicio;

        public UsuarioServicioIT() {
                super();
        }

        public UsuarioServicioIT(String name) {
                super(name);
        }

        // ================= CONFIGURACIÓN DBUNIT =================

        @Override
        protected org.dbunit.IDatabaseTester newDatabaseTester() throws Exception {
                return new org.dbunit.JdbcDatabaseTester(
                                driver, url, user, pass, schema);
        }

        @Override
        protected IDataSet getDataSet() throws Exception {
                return loadDataSet("dataset_usuarios.xml");
        }

        @Override
        protected void setUpDatabaseConfig(DatabaseConfig config) {
                config.setProperty(
                                DatabaseConfig.PROPERTY_DATATYPE_FACTORY,
                                new MySqlDataTypeFactory());

                config.setProperty(
                                DatabaseConfig.PROPERTY_METADATA_HANDLER,
                                new MySqlMetadataHandler());
        }

        @Override
        protected DatabaseOperation getSetUpOperation() throws Exception {
                return DatabaseOperation.CLEAN_INSERT;
        }

        @Override
        protected DatabaseOperation getTearDownOperation() throws Exception {
                return DatabaseOperation.NONE;
        }

        // ================= CARGA DE ARCHIVOS XML =================

        private IDataSet loadDataSet(String xmlFileName) throws Exception {

                InputStream inputStream = getClass()
                                .getClassLoader()
                                .getResourceAsStream(xmlFileName);

                if (inputStream == null) {
                        throw new Exception(
                                        "No se encontró el archivo XML: " + xmlFileName);
                }

                return new FlatXmlDataSetBuilder()
                                .setColumnSensing(true)
                                .build(inputStream);
        }

        private ITable getActualUsuarioTable() throws Exception {
                IDataSet databaseDataSet = getConnection().createDataSet();
                return databaseDataSet.getTable("Usuario");
        }

        private ITable getExpectedUsuarioTable(String xmlFileName) throws Exception {
                IDataSet expectedDataSet = loadDataSet(xmlFileName);
                return expectedDataSet.getTable("Usuario");
        }

        // ================= INICIALIZACIÓN =================

        @Override
        protected void setUp() throws Exception {
                super.setUp();

                dao = new DAOUsuarioMySQL();
                usuarioServicio = new UsuarioServicio(dao);
        }

        // ================= CREATE =================

        public void testCreateUser_CaminoFeliz() throws Exception {

                // Arrange
                String nombre = "Maria Garcia";
                String email = "maria@correo.com";
                String password = "password789";

                // Act
                Usuario creado = usuarioServicio.createUser(
                                nombre, email, password);

                // Assert
                assertNotNull(creado);
                assertTrue(creado.getId() > 0);
                assertEquals(nombre, creado.getNombre());
                assertEquals(email, creado.getEmail());
                assertEquals(password, creado.getPassword());

                // Compara la tabla real contra el XML esperado
                ITable actualTable = DefaultColumnFilter.excludedColumnsTable(
                                getActualUsuarioTable(), new String[] { "id" });

                ITable expectedTable = DefaultColumnFilter.excludedColumnsTable(
                                getExpectedUsuarioTable("dataset_create_esperado.xml"),
                                new String[] { "id" });

                Assertion.assertEquals(expectedTable, actualTable);
        }

        // ================= READ =================

        public void testFindAllUsers_CaminoFeliz() throws Exception {

                // Act
                List<Usuario> usuarios = usuarioServicio.findAllUsers();

                // Assert
                assertNotNull(usuarios);
                assertEquals(2, usuarios.size());

                // Compara la tabla real contra el XML esperado
                ITable actualTable = getActualUsuarioTable();
                ITable expectedTable = getExpectedUsuarioTable(
                                "dataset_usuarios.xml");

                Assertion.assertEquals(expectedTable, actualTable);

                // Comprueba que el servicio recuperó los mismos usuarios
                for (int i = 0; i < actualTable.getRowCount(); i++) {

                        assertEquals(
                                        ((Number) actualTable.getValue(i, "id")).intValue(),
                                        usuarios.get(i).getId());

                        assertEquals(
                                        actualTable.getValue(i, "nombre"),
                                        usuarios.get(i).getNombre());

                        assertEquals(
                                        actualTable.getValue(i, "email"),
                                        usuarios.get(i).getEmail());

                        assertEquals(
                                        actualTable.getValue(i, "password"),
                                        usuarios.get(i).getPassword());
                }
        }

        public void testFindUserByEmail_CaminoFeliz() throws Exception {

                // Act
                Usuario encontrado = usuarioServicio.findUserByEmail(
                                "ruby.sosa@correo.com");

                // Assert
                assertNotNull(encontrado);

                // Obtiene el registro real de la base de datos
                ITable actualTable = getConnection().createQueryTable(
                                "Usuario",
                                "SELECT id, nombre, email, password FROM Usuario "
                                                + "WHERE email = 'ruby.sosa@correo.com'");

                // Compara contra el XML esperado
                ITable expectedTable = getExpectedUsuarioTable(
                                "dataset_buscar_email_esperado.xml");

                Assertion.assertEquals(expectedTable, actualTable);

                // Comprueba el resultado del servicio
                assertEquals(
                                ((Number) actualTable.getValue(0, "id")).intValue(),
                                encontrado.getId());

                assertEquals(
                                actualTable.getValue(0, "nombre"),
                                encontrado.getNombre());

                assertEquals(
                                actualTable.getValue(0, "email"),
                                encontrado.getEmail());

                assertEquals(
                                actualTable.getValue(0, "password"),
                                encontrado.getPassword());
        }
        // ================= UPDATE =================

        public void testUpdateUser_CaminoFeliz() throws Exception {

                // Arrange
                Usuario datosNuevos = new Usuario(
                                "Carlos Mendoza",
                                "carlos.mendoza@correo.com",
                                "nuevaPass123",
                                1);

                // Act
                Usuario actualizado = usuarioServicio.updateUser(datosNuevos);

                // Assert
                assertNotNull(actualizado);
                assertEquals("Carlos Mendoza", actualizado.getNombre());
                assertEquals("carlos.mendoza@correo.com", actualizado.getEmail());
                assertEquals("nuevaPass123", actualizado.getPassword());

                // Compara la tabla real contra el XML esperado
                ITable actualTable = getActualUsuarioTable();
                ITable expectedTable = getExpectedUsuarioTable(
                                "dataset_update_esperado.xml");

                Assertion.assertEquals(expectedTable, actualTable);
        }

        // ================= DELETE =================

        public void testDeleteUser_CaminoFeliz() throws Exception {

                // Act
                boolean eliminado = usuarioServicio.deleteUser(2);

                // Assert
                assertTrue(eliminado);

                // Compara toda la tabla real contra el XML esperado
                ITable actualTable = getActualUsuarioTable();
                ITable expectedTable = getExpectedUsuarioTable(
                                "dataset_delete_esperado.xml");

                Assertion.assertEquals(expectedTable, actualTable);
        }
}
