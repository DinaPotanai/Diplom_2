package tests;

import data.LoginRequest;
import data.UpdateUserRequest;
import data.User;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import static io.restassured.RestAssured.given;
import static tests.BaseTest.BASE_TEST_URL;

public class UserSteps {

    @Step("Регистрация пользователя")
    public ValidatableResponse register(User user) {
        return given()
                .baseUri(BASE_TEST_URL)
                .header("Content-Type", "application/json")
                .body(user)
                .post("/api/auth/register")
                .then().log().all();
    }

    @Step("Логин пользователя")
    public ValidatableResponse login(LoginRequest login) {
        return given()
                .baseUri(BASE_TEST_URL)
                .header("Content-Type", "application/json")
                .body(login)
                .post("/api/auth/login")
                .then().log().all();
    }

    @Step("Обновление профиля пользователя")
    public ValidatableResponse update(UpdateUserRequest update, String token) {
        return given()
                .baseUri(BASE_TEST_URL)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + token)
                .body(update)
                .when()
                .patch("/api/auth/user")
                .then().log().all();
    }

    @Step("Удаление пользователя")
    public ValidatableResponse delete(String token) {
        return given()
                .baseUri(BASE_TEST_URL)
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/api/auth/user")
                .then().log().all();
    }

    @Step("Получение заказов пользователя")
    public ValidatableResponse getOrders(String token) {
        return given()
                .baseUri(BASE_TEST_URL)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/orders")
                .then().log().all();
    }
}
