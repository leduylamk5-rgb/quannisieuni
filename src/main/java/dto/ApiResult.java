package dto;


public class ApiResult {

    private boolean success;
    private String message;

    public ApiResult() {
    }

    public ApiResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    // ===== Factory methods =====

    public static ApiResult success(String message) {
        return new ApiResult(true, message);
    }

    public static ApiResult fail(String message) {
        return new ApiResult(false, message);
    }

    // ===== Getter & Setter =====

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}