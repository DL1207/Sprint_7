package tests;

import client.OrderClient;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import io.restassured.response.Response;
import model.Order;
import model.OrderResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тесты создания заказа")
public class CreateOrderTest {
    private OrderClient orderClient;

    @BeforeEach
    public void setUp() {
        orderClient = new OrderClient();
    }

    private static Stream<Arguments> provideOrderColors() {
        return Stream.of(
                Arguments.of(List.of("BLACK")),
                Arguments.of(List.of("GREY")),
                Arguments.of(Arrays.asList("BLACK", "GREY")),
                Arguments.of(List.of())
        );
    }

    @ParameterizedTest
    @MethodSource("provideOrderColors")
    @DisplayName("Создание заказа с разными вариантами цвета")
    @Description("Проверка создания заказа с BLACK, GREY, обоими цветами и без цвета")
    public void testCreateOrderWithDifferentColors(List<String> colors) {
        Order order = new Order(
                "Тест",
                "Тестов",
                "Москва, ул. Тестовая, 1",
                "5",
                "+79001234567",
                3,
                "2024-01-01",
                "Тестовый комментарий",
                colors
        );

        Response response = orderClient.createOrder(order);

        assertEquals(201, response.statusCode());

        OrderResponse orderResponse = response.as(OrderResponse.class);
        assertTrue(orderResponse.getTrack() > 0);
    }

    @ParameterizedTest
    @MethodSource("provideOrderColors")
    @DisplayName("Создание заказа с проверкой наличия track в ответе")
    @Description("Проверка, что при создании заказа всегда возвращается track")
    public void testCreateOrderReturnsTrack(List<String> colors) {
        Order order = new Order(
                "Тест",
                "Тестов",
                "Москва, ул. Тестовая, 1",
                "5",
                "+79001234567",
                3,
                "2024-01-01",
                "Тестовый комментарий",
                colors
        );

        Response response = orderClient.createOrder(order);

        assertEquals(201, response.statusCode());

        assertNotNull(response.jsonPath().get("track"));

        OrderResponse orderResponse = response.as(OrderResponse.class);
        assertTrue(orderResponse.getTrack() > 0);
    }
}