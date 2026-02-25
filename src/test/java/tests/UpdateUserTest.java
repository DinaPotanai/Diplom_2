package tests;

import data.UpdateUserRequest;
import data.User;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static java.net.HttpURLConnection.*;
import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
@Feature("Обновление профиля")
public class UpdateUserTest extends BaseTest {

    private final UserSteps steps = new UserSteps();
    private User user;
    private String accessToken;

    @BeforeEach
    void setUp() {
        user = User.random();
        accessToken = steps.register(user)
                .extract()
                .path("accessToken")
                .toString()
                .replace("Bearer ", "");
    }

    @Test
    @Story("Изменение данных")
    @DisplayName("Изменить данные с авторизацией")
    void shouldUpdateUserWithAuth() {
        UpdateUserRequest update = new UpdateUserRequest("updated@test.com", "New Name");

        ValidatableResponse response = steps.update(update, accessToken);

        response.statusCode(HTTP_OK);
        response.body("success", is(true));
        response.body("user.email", equalTo("updated@test.com"));
        response.body("user.name", equalTo("New Name"));
        // Обновляем email для удаления
        user.setEmail("updated@test.com");
    }

    @Test
    @Story("Изменение данных")
    @DisplayName("Изменить данные без авторизации")
    void shouldNotUpdateUserWithoutAuth() {
        UpdateUserRequest update = new UpdateUserRequest("hacked@mail.com", "Hacker");

        ValidatableResponse response = steps.update(update, "");

        response.statusCode(HTTP_UNAUTHORIZED);
        response.body("success", is(false));
        response.body("message", containsString("You should be authorised"));
    }

    @AfterEach
    void tearDown() {
        if (accessToken != null) {
            steps.delete(accessToken).statusCode(HTTP_ACCEPTED);
        }
    }
}
