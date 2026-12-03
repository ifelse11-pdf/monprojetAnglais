package com.darijadiali.model;

public enum Category {
    PREMIERS_MOTS("premiers-mots"),
    VIE_QUOTIDIENNE("vie-quotidienne"),
    VOYAGE("voyage"),
    CULTURE("culture");

    private final String code;

    Category(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static Category fromCode(String code) {
        for (Category category : values()) {
            if (category.code.equals(code)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Categorie inconnue : " + code);
    }
}
