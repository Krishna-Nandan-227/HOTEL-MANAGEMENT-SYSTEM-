public class ServiceOrder {
    private String name;
    private int quantity;
    private double unitPrice;

    public ServiceOrder(String name, int quantity, double unitPrice) {
        setName(name);
        setQuantity(quantity);
        setUnitPrice(unitPrice);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()
                || name.contains("|") || name.contains("\n")) {
            throw new IllegalArgumentException("Service name must be non-empty and cannot contain |.");
        }
        this.name = name.trim();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException("Unit price must be a finite, non-negative number.");
        }
        this.unitPrice = unitPrice;
    }

    public double getCharge() {
        return quantity * unitPrice;
    }
}
