package data;

import lombok.Data;

import java.util.List;

@Data
public class ApiResponse {
    private boolean success;
    private String message;
    private User user;
    private OrderData order;
    private OrdersData orders;

    @Data
    public static class OrderData {
        private int number;
    }

    @Data
    public static class OrdersData {
        private List<OrderInfo> orders;
        private int total;
        private int totalToday;
    }

    @Data
    public static class OrderInfo {
        private String _id;
        private List<String> ingredients;
        private int number;
        private String status;
        private String createdAt;
        private String updatedAt;
    }
}
