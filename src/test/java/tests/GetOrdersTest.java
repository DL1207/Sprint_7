package tests;

import client.OrderClient;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тесты получения списка заказов")
public class GetOrdersTest {
    private OrderClient orderClient;

    @BeforeEach
    public void setUp() {
        orderClient = new OrderClient();
    }

    @Test
    @DisplayName("Получение списка заказов")
    @Description("Проверка, что при запросе списка заказов возвращается список")
    public void testGetOrdersReturnsList() {
        Response response = orderClient.getOrders();

        assertEquals(200, response.statusCode());

        Map<String, Object> responseMap = response.jsonPath().getMap("$");
        assertTrue(responseMap.containsKey("orders"));

        List<?> orders = response.jsonPath().getList("orders");
        assertNotNull(orders);
        assertInstanceOf(List.class, orders);
    }

    @Test
    @DisplayName("Проверка структуры ответа со списком заказов")
    @Description("Проверка, что если есть заказы, они содержат обязательные поля")
    public void testGetOrdersResponseStructure() {
        Response response = orderClient.getOrders();

        assertEquals(200, response.statusCode());

        List<Map<String, Object>> orders = response.jsonPath().getList("orders");

        assertNotNull(orders);

        if (!orders.isEmpty()) {
            Map<String, Object> firstOrder = orders.get(0);

            assertTrue(firstOrder.containsKey("id") || firstOrder.containsKey("_id"),
                    "В заказе нет поля id или _id");

            assertTrue(firstOrder.containsKey("firstName") || firstOrder.containsKey("first_name"),
                    "В заказе нет поля firstName");
            assertTrue(firstOrder.containsKey("lastName") || firstOrder.containsKey("last_name"),
                    "В заказе нет поля lastName");
            assertTrue(firstOrder.containsKey("address"), "В заказе нет поля address");
            assertTrue(firstOrder.containsKey("phone"), "В заказе нет поля phone");
        } else {
            System.out.println("Список заказов пуст");
        }
    }

    @Test
    @DisplayName("Проверка, что каждый заказ имеет track")
    @Description("Проверка наличия поля track у заказов")
    public void testOrdersHaveTrack() {
        Response response = orderClient.getOrders();

        assertEquals(200, response.statusCode());

        List<Map<String, Object>> orders = response.jsonPath().getList("orders");

        if (!orders.isEmpty()) {
            for (int i = 0; i < Math.min(orders.size(), 5); i++) { // Проверяем первые 5 заказов
                Map<String, Object> order = orders.get(i);
                assertTrue(order.containsKey("track"), "Заказ " + i + " не содержит поле track");
            }
        }
    }
}