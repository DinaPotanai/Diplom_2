package tests;

import data.CreateOrderRequest;
import data.LoginRequest;
import data.User;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.junit5.AllureJunit5;
import static java.net.HttpURLConnection.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.List;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
@Feature("Получение заказов")
public class GetOrdersTest extends BaseTest {

    private final UserSteps steps = new UserSteps();
    private String accessToken;
    private List<String> ingredientIds;

    @BeforeEach
    void setUp() {
        // Регистрация
        User user = User.random();
        accessToken = steps.register(user)
                .statusCode(HTTP_OK)
                .body("success", is(true))
                .extract()
                .path("accessToken")
                .toString()
                .replace("Bearer ", "");

        // Авторизация
        steps.login(new LoginRequest(user.getEmail(), user.getPassword()))
                .statusCode(HTTP_OK);

        // Получаем ID ингредиентов
        ingredientIds = given()
                .baseUri(BASE_TEST_URL)
                .get("/api/ingredients")
                .then()
                .statusCode(HTTP_OK)
                .extract()
                .path("data._id");

        // Проверяем, что ингредиенты получены
        if (ingredientIds == null || ingredientIds.isEmpty()) {
            throw new RuntimeException("Не удалось получить список ингредиентов");
        }

        // Создаём заказ
        CreateOrderRequest order = new CreateOrderRequest(ingredientIds.subList(0, 3));
        given()
                .log().all()
                .baseUri(BASE_TEST_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body(order)
                .post("/api/orders")
                .then()
                .log().all()
                .statusCode(HTTP_OK)
                .body("success", is(true))
                .body("order.number", notNullValue());
    }

    @Test
    @Story("Получение заказов")
    @DisplayName("Получить заказы авторизованного пользователя")
    void shouldGetOrdersWithAuth() {
        steps.getOrders(accessToken)
                .log().all()
                .statusCode(HTTP_OK)
                .body("success", is(true))
                .body("orders", hasSize(greaterThanOrEqualTo(1)));
    }

    @Test
    @Story("Получение заказов")
    @DisplayName("Получить заказы без авторизации")
    void shouldNotGetOrdersWithoutAuth() {
        given()
                .log().all()
                .baseUri(BASE_TEST_URL)
                .get("/api/orders")
                .then()
                .log().all()
                .statusCode(HTTP_UNAUTHORIZED)
                .body("success", is(false))
                .body("message", containsString("You should be authorised"));
    }

    @AfterEach
    void tearDown() {
        if (accessToken != null) {
            steps.delete(accessToken).statusCode(HTTP_ACCEPTED);
        }
    }
}
