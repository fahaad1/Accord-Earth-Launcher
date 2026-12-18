package com.accord.earth;

final class Vehicle {
    // Persist stable keys, never list positions or translated labels.
    enum Make {
        TOYOTA("Toyota", "تويوتا"), HONDA("Honda", "هوندا"),
        NISSAN("Nissan", "نيسان"), HYUNDAI("Hyundai", "هيونداي"),
        KIA("Kia", "كيا"), LEXUS("Lexus", "لكزس"),
        FORD("Ford", "فورد"), CHEVROLET("Chevrolet", "شفروليه"),
        GMC("GMC", "جي إم سي"), MAZDA("Mazda", "مازدا"),
        MITSUBISHI("Mitsubishi", "ميتسوبيشي"), SUZUKI("Suzuki", "سوزوكي"),
        ISUZU("Isuzu", "إيسوزو"), JEEP("Jeep", "جيب"),
        DODGE("Dodge", "دودج"), RAM("RAM", "رام"),
        MERCEDES("Mercedes-Benz", "مرسيدس بنز"), BMW("BMW", "بي إم دبليو"),
        AUDI("Audi", "أودي"), VW("Volkswagen", "فولكس واجن"),
        LAND_ROVER("Land Rover", "لاند روفر"), TESLA("Tesla", "تسلا"),
        MG("MG", "إم جي"), CHANGAN("Changan", "شانجان"),
        GEELY("Geely", "جيلي"), HAVAL("Haval", "هافال"),
        CHERY("Chery", "شيري"), BYD("BYD", "بي واي دي"),
        GAC("GAC", "جي أيه سي"), JETOUR("Jetour", "جيتور");

        final String en, ar;
        Make(String en, String ar) { this.en = en; this.ar = ar; }
        String title(boolean english) { return english ? en : ar; }
    }

    static String label(String key, String custom, boolean english) {
        if ("custom".equals(key) && !custom.trim().isEmpty()) return custom.trim();
        for (Make make : Make.values()) {
            if (make.name().equals(key)) return make.title(english);
        }
        return "Orbit Dash";
    }
}
