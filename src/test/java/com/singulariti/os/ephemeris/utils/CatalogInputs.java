package com.singulariti.os.ephemeris.utils;

import com.singulariti.os.ephemeris.domain.Star;

public final class CatalogInputs {
    public static Star star(String id) {
        return StarCatalog.getStars().get(Integer.parseInt(id.substring(5)) - 1);
    }

    public static double parseAngle(String input) {
        return StarCatalog.parseAngle(input);
    }
}
