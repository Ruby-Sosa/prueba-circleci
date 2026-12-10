package com.fca.calidad.funcionales;

import static org.junit.Assert.assertTrue;

import java.time.Duration;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.bonigarcia.wdm.WebDriverManager;
import static org.junit.Assert.assertFalse;

/**
 * Pruebas funcionales con Selenium WebDriver (Chrome) para:
 * https://mern-crud-mpfr.onrender.com/
 *
 * IMPORTANTE: Verifica los selectores (By.xpath / By.cssSelector / By.name)
 * inspeccionando la página real con F12 en Chrome antes de ejecutar.
 */
public class MernCrudTest {

        private static final String BASE_URL = "https://mern-crud-mpfr.onrender.com/";

        private WebDriver driver;
        private WebDriverWait wait;

        @Before
        public void setUp() {
                WebDriverManager.chromedriver().setup();

                ChromeOptions options = new ChromeOptions();

                // Configuración para ejecutar Chrome en CircleCI
                options.addArguments("--headless=new");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--disable-gpu");
                options.addArguments("--window-size=1920,1080");
                options.addArguments("--remote-allow-origins=*");

                driver = new ChromeDriver(options);

                wait = new WebDriverWait(driver, Duration.ofSeconds(45));
                driver.get(BASE_URL);
        }

        @After
        public void tearDown() {
                if (driver != null) {
                        driver.quit();
                }
        }

        /**
         * Abre el modal y llena todos los campos del formulario de creación de usuario
         * (incluido Gender).
         * Verifica con F12 en Chrome que los selectores coincidan con la interfaz
         * actual.
         */
        private void abrirFormularioYLlenar(String nombre, String email, String edad, String gender) {
                // TODO: confirmar texto/selector exacto del botón para abrir el modal
                WebElement btnAddNew = wait.until(
                                ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(., 'Add New')]")));
                btnAddNew.click();

                // TODO: confirmar atributos name exactos de los campos del formulario
                WebElement inputNombre = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(By.name("name")));
                WebElement inputEmail = driver.findElement(By.name("email"));
                WebElement inputEdad = driver.findElement(By.name("age"));

                inputNombre.clear();
                inputNombre.sendKeys(nombre);
                inputEmail.clear();
                inputEmail.sendKeys(email);
                inputEdad.clear();
                inputEdad.sendKeys(edad);

                // Seleccionar el combo (dropdown) de Gender
                WebElement dropdownGender = wait.until(
                                ExpectedConditions.elementToBeClickable(
                                                By.cssSelector("div.ui.modal div.ui.selection.dropdown, div.ui.modal div[role='listbox']")));
                dropdownGender.click();

                WebElement opcionGender = wait.until(
                                ExpectedConditions.elementToBeClickable(
                                                By.xpath(
                                                                "//div[contains(@class,'menu') and contains(@class,'visible')]//div[@role='option' and contains(., '"
                                                                                + gender + "')]")));
                opcionGender.click();

                // TODO: confirmar botón de envío dentro del modal
                WebElement btnGuardar = driver
                                .findElement(By.xpath(
                                                "//div[contains(@class,'modal')]//button[@type='submit' or contains(., 'Add')]"));
                btnGuardar.click();
        }

        /**
         * Camino feliz: crear un usuario nuevo con correo único y verificar mensaje de
         * éxito y presencia en la tabla.
         */
        @Test
        public void testCrearUsuario_CaminoFeliz() {
                // Arrange: correo único usando timestamp para evitar colisiones con ejecuciones
                // previas
                String nombre = "Usuario Prueba";
                String emailUnico = "prueba_" + System.currentTimeMillis() + "@correo.com";
                String edad = "25";
                String gender = "Male";

                // Act
                abrirFormularioYLlenar(nombre, emailUnico, edad, gender);

                // Assert: verificar mensaje de éxito en el modal / alerta (ajustar clase o
                // texto si difiere en F12)
                WebElement alertaExito = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.cssSelector("div.ui.green.message, div.ui.success.message")));
                assertTrue(alertaExito.isDisplayed());

                // Verificar que el nuevo correo aparezca en la tabla de usuarios
                WebElement filaNueva = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath("//table//td[contains(., '" + emailUnico + "')]")));
                assertTrue(filaNueva.isDisplayed());
        }

        /**
         * Caso correo repetido: intentar registrar un usuario con un correo que ya
         * existe en la tabla
         * y verificar que se muestre el mensaje de error correspondiente.
         */
        @Test
        public void testCrearUsuario_CorreoRepetido() {
                // Arrange: tomamos el correo de la primera fila existente en la tabla
                WebElement celdaEmailExistente = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath("//table/tbody/tr[1]/td[2]"))); // TODO: confirmar índice de
                                                                                         // columna de Email en F12
                String emailExistente = celdaEmailExistente.getText().trim();

                // Act
                abrirFormularioYLlenar("Usuario Duplicado", emailExistente, "30", "Female");

                // Assert: verificar que aparezca el mensaje de error por correo repetido
                WebElement alertaError = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.cssSelector("div.ui.yellow.message, div.ui.red.message, div.ui.error.message")));
                assertTrue(alertaError.isDisplayed());
        }

        /**
         * Actualizar usuario - camino feliz.
         */
        @Test
        public void testActualizarUsuario_CaminoFeliz() {
                WebElement botonEditar = wait.until(
                                ExpectedConditions.elementToBeClickable(
                                                By.xpath("//table/tbody/tr[1]//button[contains(., 'Edit')]")));
                botonEditar.click();

                WebElement inputNombre = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(By.name("name")));
                WebElement inputEmail = driver.findElement(By.name("email"));
                WebElement inputEdad = driver.findElement(By.name("age"));

                String nuevoNombre = "Usuario Actualizado";
                String nuevoEmail = "actualizado_" + System.currentTimeMillis() + "@correo.com";

                inputNombre.clear();
                inputNombre.sendKeys(nuevoNombre);

                inputEmail.clear();
                inputEmail.sendKeys(nuevoEmail);

                inputEdad.clear();
                inputEdad.sendKeys("31");

                WebElement botonGuardar = wait.until(
                                ExpectedConditions.elementToBeClickable(
                                                By.xpath("//div[contains(@class,'modal')]//button[contains(., 'Save')]")));
                botonGuardar.click();

                WebElement mensaje = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath("//*[contains(., 'Successfully updated!')]")));

                assertTrue(mensaje.isDisplayed());

                // Cerrar el formulario mediante la X.
                WebElement botonCerrar = wait.until(
                                ExpectedConditions.elementToBeClickable(
                                                By.cssSelector("button.close, .modal .close, [aria-label='Close']")));
                botonCerrar.click();

                WebElement usuarioActualizado = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath("//table//td[normalize-space()='" + nuevoEmail + "']")));

                assertTrue(usuarioActualizado.isDisplayed());
        }

        /**
         * Actualizar usuario - camino no feliz (correo inválido).
         */
        @Test
        public void testActualizarUsuario_CorreoInvalido() {
                WebElement botonEditar = wait.until(
                                ExpectedConditions.elementToBeClickable(
                                                By.xpath("//table/tbody/tr[1]//button[contains(., 'Edit')]")));
                botonEditar.click();

                WebElement inputEmail = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(By.name("email")));

                inputEmail.clear();
                inputEmail.sendKeys("correo_invalido");

                // Comprobar que el navegador reconoce el formato como inválido.
                Boolean correoValido = (Boolean) ((org.openqa.selenium.JavascriptExecutor) driver)
                                .executeScript("return arguments[0].checkValidity();", inputEmail);

                assertFalse(correoValido);
        }

        /**
         * Eliminar usuario.
         */

        @Test
        public void testEliminarUsuario() {
                // Obtener el primer usuario de la tabla.
                WebElement primeraFila = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath("//div[@id='root']/div/div[2]/table/tbody/tr[1]")));

                String nombreUsuario = primeraFila.findElement(
                                By.xpath("./td[1]")).getText().trim();

                // Hacer clic en Delete, segunda opción de Actions.
                WebElement botonEliminar = primeraFila.findElement(
                                By.xpath("./td[5]/button[2]"));

                botonEliminar.click();

                // Esperar la confirmación.
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                                By.xpath("//*[contains(text(), 'Are you sure you want to delete')]")));

                // Presionar Yes, primer botón de la confirmación.
                WebElement botonSi = wait.until(
                                ExpectedConditions.elementToBeClickable(
                                                By.xpath("//button[normalize-space()='Yes']")));

                botonSi.click();

                // Comprobar que el usuario desaparezca.
                wait.until(ExpectedConditions.invisibilityOfElementLocated(
                                By.xpath("//table//td[normalize-space()='" + nombreUsuario + "']")));

                assertTrue(
                                "El usuario todavía aparece en la tabla",
                                driver.findElements(
                                                By.xpath("//table//td[normalize-space()='" + nombreUsuario + "']"))
                                                .isEmpty());
        }

        /**
         * Buscar usuario en la tabla.
         */
        @Test
        public void testBuscarUsuario_Tabla() {
                WebElement usuario = wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                                By.xpath("//table//tr[.//td[normalize-space()='Usuario Para Buscar']]")));

                assertTrue(usuario.isDisplayed());
                assertTrue(usuario.getText().contains("Usuario Para Buscar"));
        }

}
