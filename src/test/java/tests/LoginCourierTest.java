package tests;

import client.CourierClient;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import io.restassured.response.Response;
import model.Courier;
import model.CourierCredentials;
import model.CourierResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тесты авторизации курьера")
public class LoginCourierTest {
    private CourierClient courierClient;
    private Courier courier;
    private int createdCourierId;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();

        // Создаем курьера для тестов авторизации
        String login = "testlogin" + System.currentTimeMillis();
        String password = "password123";
        String firstName = "testname";

        courier = new Courier(login, password, firstName);

        Response createResponse = courierClient.createCourier(courier);
        assertEquals(201, createResponse.statusCode());

        // Получаем id курьера для удаления после тестов
        Response loginResponse = courierClient.loginCourier(new CourierCredentials(login, password));
        createdCourierId = loginResponse.jsonPath().getInt("id");
    }

    @AfterEach
    public void cleanUp() {
        if (createdCourierId > 0) {
            courierClient.deleteCourier(createdCourierId);
        }
    }

    private static Stream<Arguments> provideInvalidCredentials() {
        return Stream.of(
                Arguments.of(new CourierCredentials("wronglogin", "password123"),
                        "Учетная запись не найдена"),
                Arguments.of(new CourierCredentials("testlogin", "wrongpassword"),
                        "Учетная запись не найдена")
        );
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    @Description("Проверка, что курьер может авторизоваться и получает id")
    public void testLoginCourierSuccess() {
        CourierCredentials credentials = new CourierCredentials(
                courier.getLogin(),
                courier.getPassword()
        );

        Response response = courierClient.loginCourier(credentials);

        assertEquals(200, response.statusCode());

        int id = response.jsonPath().getInt("id");
        assertTrue(id > 0);
    }

    @ParameterizedTest
    @MethodSource("provideInvalidCredentials")
    @DisplayName("Авторизация с неверными учетными данными")
    @Description("Проверка, что с неверным логином или паролем авторизация невозможна")
    public void testLoginCourierInvalidCredentials(CourierCredentials invalidCredentials,
                                                   String expectedMessage) {
        Response response = courierClient.loginCourier(invalidCredentials);

        assertEquals(404, response.statusCode());

        CourierResponse errorResponse = response.as(CourierResponse.class);
        assertEquals(expectedMessage, errorResponse.getMessage());
    }

    @Test
    @DisplayName("Авторизация без пароля")
    @Description("Проверка, что без пароля авторизация невозможна")
    public void testLoginCourierWithoutPassword() {
        CourierCredentials credentialsWithoutPassword = new CourierCredentials(
                courier.getLogin(),
                null
        );

        Response response = courierClient.loginCourier(credentialsWithoutPassword);

        assertEquals(400, response.statusCode());

        CourierResponse errorResponse = response.as(CourierResponse.class);
        assertEquals("Недостаточно данных для входа", errorResponse.getMessage());
    }

    @Test
    @DisplayName("Авторизация без логина")
    @Description("Проверка, что без логина авторизация невозможна")
    public void testLoginCourierWithoutLogin() {
        CourierCredentials credentialsWithoutLogin = new CourierCredentials(
                null,
                courier.getPassword()
        );

        Response response = courierClient.loginCourier(credentialsWithoutLogin);

        assertEquals(400, response.statusCode());

        CourierResponse errorResponse = response.as(CourierResponse.class);
        assertEquals("Недостаточно данных для входа", errorResponse.getMessage());
    }

    @Test
    @DisplayName("Авторизация несуществующего курьера")
    @Description("Проверка, что нельзя авторизоваться под несуществующим пользователем")
    public void testLoginNonExistentCourier() {
        CourierCredentials nonExistentCredentials = new CourierCredentials(
                "nonexistentlogin" + System.currentTimeMillis(),
                "somepassword"
        );

        Response response = courierClient.loginCourier(nonExistentCredentials);

        assertEquals(404, response.statusCode());

        CourierResponse errorResponse = response.as(CourierResponse.class);
        assertEquals("Учетная запись не найдена", errorResponse.getMessage());
    }
}