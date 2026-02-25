package tests;

import io.restassured.RestAssured;

public class BaseTest {

    public static final String BASE_TEST_URL = "https://stellarburgers.education-services.ru";

    static {
        RestAssured.baseURI = BASE_TEST_URL;
    }
}
