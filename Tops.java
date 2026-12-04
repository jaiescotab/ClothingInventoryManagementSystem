public class Tops extends Product {

    private String size;
    private String color;
    private String sleeveType;

    public Tops(String id, String name, double unitPrice, int quantity,
            int reorderLevel, String size, String color, String sleeveType) {

        super(id, name, unitPrice, quantity, reorderLevel);

        setSize(size);
        setColor(color);
        setSleeveType(sleeveType);
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        if (size != null && !size.isBlank()) {
            this.size = size;
        } else {
            throw new IllegalArgumentException("Size cannot be blank.");
        }
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        if (color != null && !color.isBlank()) {
            this.color = color;
        } else {
            throw new IllegalArgumentException("Color cannot be blank.");
        }
    }

    public String getSleeveType() {
        return sleeveType;
    }

    public void setSleeveType(String sleeveType) {
        if (sleeveType != null && !sleeveType.isBlank()) {
            this.sleeveType = sleeveType;
        } else {
            throw new IllegalArgumentException("Sleeve type cannot be blank.");
        }
    }

    @Override
    public String getCategory() {
        return "Tops";
    }

    @Override
    public String getProductInfo() {
        return "Size: " + size + ", Color: " + color
                + ", Sleeve Type: " + sleeveType;
    }

    @Override
    public String getStorageData() {
        return size + "|" + color + "|" + sleeveType;
    }

    @Override
    public void updateProductDetails(String[] details) {
        if (details == null || details.length != 3) {
            throw new IllegalArgumentException(
                    "Tops requires exactly three details.");
        }
        setSize(details[0]);
        setColor(details[1]);
        setSleeveType(details[2]);
    }

    @Override
    public String[] getDetailLabels() {
        return new String[] { "Size", "Color", "Sleeve Type" };
    }
}
