package com.povchem.chemistry;

public enum ChemicalRoomState {
    SOLID("Solid", false, 1200),
    LIQUID("Liquid", false, 1000),
    GAS("Gaseous", true, 400);

    public final String displayName;
    public final boolean isGas;
    public final int viscosity;

    ChemicalRoomState(String displayName, boolean isGas, int viscosity) {
        this.displayName = displayName;
        this.isGas = isGas;
        this.viscosity = viscosity;
    }
}