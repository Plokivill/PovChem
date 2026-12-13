package com.povchem.polytool;

import com.povchem.chemistry.ElementEnum;
import java.util.HashMap;
import java.util.Map;

import static com.povchem.chemistry.ElementEnum.*;

public enum ElementAlloy {
    ALUMINIUM(Al, 4f, -2f, -2f, 0f, 0f),
    SCANDIUM(Sc, 4f, 0f, 0f, -2f, -2f),
    VANADIUM(V, 4f, -1f, -1f, -1f, -1f),
    MANGANESE(Mn, -2f, 4f, -2f, 0f, 0f),
    COBALT(Co, 0f, 4f, 0f, -2f, -2f),
    CADMIUM(Cd, -1f, 4f, -1f, -1f, -1f),
    GALLIUM(Ga, -2f, -2f, 4f, 0f, 0f),
    SELENIUM(Se, 0f, 0f, 4f, -2f, -2f),
    STRONTIUM(Sr, -1f, -1f, 4f, -1f, -1f),
    YTTRIUM(Y, -2f, 0f, -2f, 4f, 0f),
    NIOBIUM(Nb, 0f, -2f, 0f, 4f, -2f),
    MOLYBDENUM(Mo, -1f, -1f, -1f, 4f, -1f),
    RUTHENIUM(Ru, -2f, 0f, -2f, 0f, 4f),
    RHODIUM(Rh, 0f, -2f, 0f, -2f, 4f),
    PALLADIUM(Pd, -1f, -1f, -1f, -1f, 4f);

    private static final Map<ElementEnum, ElementAlloy> BY_EL = new HashMap<>();
    static { for (ElementAlloy a : values()) BY_EL.put(a.element, a); }

    public final ElementEnum element;
    public final float axe, shovel, pickaxe, stone, sword;

    ElementAlloy(ElementEnum element, float axe, float shovel, float pickaxe, float stone, float sword) {
        this.element = element;
        this.axe = 2f * axe;
        this.shovel = 2f * shovel;
        this.pickaxe = 2f * pickaxe;
        this.stone = 2f * stone;
        this.sword = 2f * sword;
    }

    public static ElementAlloy get(ElementEnum el) { return BY_EL.get(el); }
}