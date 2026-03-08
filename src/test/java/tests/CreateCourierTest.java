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

@DisplayName("Тесты создания курьера")
public class CreateCourierTest {
    private CourierClient courierClient;
    private Courier courier;
    private int createdCourierId;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
    }

    @AfterEach
    public void cleanUp() {
        if (createdCourierId > 0) {
            courierClient.deleteCourier(createdCourierId);
        }
    }

    private static Stream<Arguments> provideInvalidCouriers() {
        return Stream.of(
                Arguments.of(new Courier(null, "password1", "name1"), "Недостаточно данных для создания учетной записи"),
                Arguments.of(new Courier("login1", null, "name1"), "Недостаточно данных для создания учетной записи"),
                Arguments.of(new Courier(null, null, "name1"), "Недостаточно данных для создания учетной записи")
        );
    }

    @Test
    @DisplayName("Успешное создание курьера")
    @Description("Проверка, что курьера можно создать и возвращается правильный ответ")
    public void testCreateCourierSuccess() {
        courier = new Courier("testlogin" + System.currentTimeMillis(),
                "password123",
                "testname");

        Response response = courierClient.createCourier(courier);

        assertEquals(201, response.statusCode());

        CourierResponse courierResponse = response.as(CourierResponse.class);
        assertTrue(courierResponse.isOk());

        // Получаем id курьера для удаления
        Response loginResponse = courierClient.loginCourier(CourierCredentials.from(courier));
        createdCourierId = loginResponse.jsonPath().getInt("id");
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Description("Проверка, что система не позволяет создать курьера с уже существующим логином")
    public void testCreateDuplicateCourier() {
        String login = "testlogin" + System.currentTimeMillis();
        courier = new Courier(login, "password123", "testname");

        Response firstResponse = courierClient.createCourier(courier);
        assertEquals(201, firstResponse.statusCode());

        Response loginResponse = courierClient.loginCourier(CourierCredentials.from(courier));
        createdCourierId = loginResponse.jsonPath().getInt("id");

        Courier duplicateCourier = new Courier(login, "password456", "anothername");
        Response secondResponse = courierClient.createCourier(duplicateCourier);

        assertEquals(409, secondResponse.statusCode());

        CourierResponse errorResponse = secondResponse.as(CourierResponse.class);
        assertEquals("Этот логин уже используется. Попробуйте другой.", errorResponse.getMessage());
    }

    @ParameterizedTest
    @MethodSource("provideInvalidCouriers")
    @DisplayName("Создание курьера с пропущенными обязательными полями")
    @Description("Проверка, что без обязательных полей создание невозможно")
    public void testCreateCourierMissingFields(Courier invalidCourier, String expectedMessage) {
        Response response = courierClient.createCourier(invalidCourier);

        assertEquals(400, response.statusCode());

        CourierResponse errorResponse = response.as(CourierResponse.class);
        assertEquals(expectedMessage, errorResponse.getMessage());
    }

    @Test
    @DisplayName("Создание курьера с уже существующим логином возвращает ошибку")
    @Description("Проверка сообщения об ошибке при создании курьера с существующим логином")
    public void testCreateCourierWithExistingLoginErrorMessage() {
        String login = "testlogin" + System.currentTimeMillis();
        courier = new Courier(login, "password123", "testname");

        courierClient.createCourier(courier);

        Response loginResponse = courierClient.loginCourier(CourierCredentials.from(courier));
        createdCourierId = loginResponse.jsonPath().getInt("id");

        Courier duplicateCourier = new Courier(login, "password456", "anothername");
        Response response = courierClient.createCourier(duplicateCourier);

        assertEquals(409, response.statusCode());

        CourierResponse errorResponse = response.as(CourierResponse.class);
        assertEquals("Этот логин уже используется. Попробуйте другой.", errorResponse.getMessage());
    }
}