package tests;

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
@Feature("Регистрация пользователя")
public class RegisterUserTest extends BaseTest {

    private final UserSteps steps = new UserSteps();
    private static User user;
    private String accessToken;

    @BeforeEach
    void setUp() {
        user = User.random();
    }

    @Test
    @Story("Создание пользователя")
    @DisplayName("Создать уникального пользователя")
    void shouldCreateUniqueUser() {

        ValidatableResponse response = steps.register(user);

        response.statusCode(HTTP_OK);
        response.body("success", is(true));
        response.body("user.email", equalTo(user.getEmail()));
        response.body("user.name", equalTo(user.getName()));

        // Сохраняем токен для удаления
        accessToken = response.extract().path("accessToken").toString().replace("Bearer ", "");
    }

    @Test
    @Story("Создание пользователя")
    @DisplayName("Создать уже зарегистрированного пользователя")
    public void shouldNotCreateExistingUser() {
        // Регистрируем первый раз
        steps.register(user).statusCode(HTTP_OK);
        // Повторная попытка
        ValidatableResponse response = steps.register(user);

        response.statusCode(HTTP_FORBIDDEN);
        response.body("success", is(false));
        response.body("message", containsString("User already exists"));
    }

    @Test
    @Story("Создание пользователя")
    @DisplayName("Создать пользователя без одного из обязательных полей")
    public void shouldNotCreateUserWithoutRequiredField() {
        User invalidUser = new User(user.getEmail(), null, user.getName());

        ValidatableResponse response = steps.register(invalidUser);

        response.statusCode(HTTP_FORBIDDEN);
        response.body("success", is(false));
        response.body("message", containsString("Email, password and name are required fields"));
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


