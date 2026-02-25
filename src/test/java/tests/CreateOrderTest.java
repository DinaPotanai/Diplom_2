package tests;

import data.CreateOrderRequest;
import data.LoginRequest;
import data.User;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.junit5.AllureJunit5;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import java.util.List;
import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.*;
import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
@Feature("Создание заказа")
public class CreateOrderTest extends BaseTest {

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
    }

    @Test
    @Story("Создание заказа")
    @DisplayName("Создать заказ с авторизацией и ингредиентами")
    void shouldCreateOrderWithAuthAndIngredients() {
        CreateOrderRequest order = new CreateOrderRequest(ingredientIds.subList(0, 2));
        given()
                .log().all()
                .baseUri(BASE_TEST_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body(order)
                .post( "/api/orders")
                .then()
                .log().all()
                .statusCode(HTTP_OK)
                .body("success", is(true))
                .body("order.number", notNullValue());
    }

    @Test
    @Story("Создание заказа")
    @DisplayName("Создать заказ без авторизации и с ингредиентами")
    void shouldCreateOrderWithoutAuthWithIngredients() {
        CreateOrderRequest order = new CreateOrderRequest(ingredientIds.subList(0, 1));
        given()
                .log().all()
                .baseUri(BASE_TEST_URL)
                .header("Content-Type", "application/json")
                .body(order)
                .post("/api/orders")
                .then()
                .log().all()
                .statusCode(HTTP_OK)
                .body("success", is(true))
                .body("order.number", notNullValue());
    }

    @Test
    @Story("Создание заказа")
    @DisplayName("Создать заказ без ингредиентов")
    void shouldNotCreateOrderWithoutIngredients() {
        CreateOrderRequest empty = new CreateOrderRequest(new ArrayList<>());
        given()
                .log().all()
                .baseUri(BASE_TEST_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body(empty)
                .post("/api/orders")
                .then()
                .log().all()
                .statusCode(HTTP_BAD_REQUEST)
                .body("success", is(false))
                .body("message", containsString("Ingredient ids must be provided"));
    }

    @Test
    @Story("Создание заказа")
    @DisplayName("Создать заказ с неверным хешем ингредиентов")
    void shouldNotCreateOrderWithInvalidHash() {
        CreateOrderRequest order = new CreateOrderRequest(List.of("invalid123", "fake456"));
        given()
                .log().all()
                .baseUri(BASE_TEST_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body(order)
                .post("/api/orders")
                .then()
                .log().all()
                .statusCode(HTTP_INTERNAL_ERROR);
    }

    @AfterEach
    public void tearDown() {
        if (accessToken != null) {
            steps.delete(accessToken)
                    .assertThat()
                    .statusCode(HTTP_ACCEPTED);
        }
    }
}