package com.gtamod.data;

public enum Organ {
    LEFT_KIDNEY("left_kidney", "Левая почка", 6000),
    RIGHT_KIDNEY("right_kidney", "Правая почка", 6000),
    LIVER("liver", "Печень", 12000),
    LEFT_EYE("left_eye", "Левый глаз", 9000),
    RIGHT_EYE("right_eye", "Правый глаз", 9000),
    LEFT_ARM("left_arm", "Левая рука", 15000),
    RIGHT_ARM("right_arm", "Правая рука", 15000),
    LEFT_LEG("left_leg", "Левая нога", 15000),
    RIGHT_LEG("right_leg", "Правая нога", 15000);

    public final String key;
    public final String title;
    public final long price;

    Organ(String key, String title, long price) {
        this.key = key;
        this.title = title;
        this.price = price;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public static Organ byKey(String key) {
        for (Organ o : values()) {
            if (o.key.equals(key)) return o;
        }
        return null;
    }
}
