package example.config;

public final class TestConfig {
    private TestConfig() { }

    public static String baseUrl() {
        return System.getProperty("myntra.baseUrl", "https://www.myntra.com/");
    }

    public static String browser() {
        return System.getProperty("browser", "chrome").trim().toLowerCase();
    }

    public static boolean headless() {
        return Boolean.parseBoolean(System.getProperty("headless", "false"));
    }

    public static long timeoutSeconds() {
        return Long.parseLong(System.getProperty("timeoutSeconds", "25"));
    }

    public static String pincode() {
        return System.getProperty("myntra.pincode", "");
    }
}
