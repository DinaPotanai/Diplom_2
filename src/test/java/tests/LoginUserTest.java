package tests;

import data.LoginRequest;
import data.User;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static java.net.HttpURLConnection.*;
import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
@Feature("Авторизация пользователя")
public class LoginUserTest extends BaseTest {

    private final UserSteps steps = new UserSteps();
    private static User user;
    private String accessToken;

    @BeforeEach
    void setUp() {
        user = User.random();
        // Регистрируем пользователя
        accessToken = steps.register(user)
                .extract()
                .path("accessToken")
                .toString()
                .replace("Bearer ", "");
    }

    @Test
    @Story("Логин пользователя")
    @DisplayName("Логин под существующим пользователем")
    void shouldLoginExistingUser() {
        LoginRequest login = new LoginRequest(user.getEmail(), user.getPassword());

        ValidatableResponse response = steps.login(login);

        response.statusCode(HTTP_OK);
        response.body("success", is(true));
        response.body("user.email", equalTo(user.getEmail()));
        response.body("user.name", equalTo(user.getName()));
    }

    @Test
    @Story("Логин пользователя")
    @DisplayName("Логин с неверным логином и паролем")
    void shouldNotLoginWithInvalidCredentials() {
        LoginRequest invalid = new LoginRequest("wrong@mail.com", "wrongpassword");

        ValidatableResponse response = steps.login(invalid);

        response.statusCode(HTTP_UNAUTHORIZED);
        response.body("success", is(false));
        response.body("message", containsString("email or password are incorrect"));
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
