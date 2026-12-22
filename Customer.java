public class Customer {
    private String customerId;
    private String name;
    private String phoneNumber;

    public Customer(String customerId, String name, String phoneNumber) {
        setCustomerId(customerId);
        setName(name);
        setPhoneNumber(phoneNumber);
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = requireText(customerId, "Customer ID");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireText(name, "Name");
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        String cleaned = requireText(phoneNumber, "Phone number");
        String digits = cleaned.replaceAll("[^0-9]", "");
        if (!cleaned.matches("[0-9+() -]{7,20}") || digits.length() < 7 || digits.length() > 15) {
            throw new IllegalArgumentException("Phone number must contain 7-15 digits and valid phone symbols.");
        }
        this.phoneNumber = cleaned;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()
                || value.contains("|") || value.contains("\n")) {
            throw new IllegalArgumentException(label + " must be non-empty and cannot contain |.");
        }
        return value.trim();
    }
}
