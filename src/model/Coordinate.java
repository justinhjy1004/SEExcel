package model;

public record Coordinate(String column, int row) {
    public static Coordinate fromString(String ref) {
        String clean = ref.trim().toUpperCase();
        String col = clean.replaceAll("[^A-Z]", "");
        int row = Integer.parseInt(clean.replaceAll("[^0-9]", ""));
        return new Coordinate(col, row);
    }
}