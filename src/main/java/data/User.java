package data;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class User {
    private String email;
    private String password;
    private String name;

    public static User random() {
        String timestamp = System.currentTimeMillis() + "";
        return new User(
                "user" + timestamp + "@mail.com",
                "password123",
                "Test name"
        );
    }
}
