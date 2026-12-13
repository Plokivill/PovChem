package com.povchem.chemistry;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.povchem.chemistry.ChemicalRoomState.*;
import static com.povchem.chemistry.ElementClassification.*;
import static com.povchem.chemistry.RadiationLevel.*;

public enum ElementEnum {
    H(1, "H", "Hydrogen", NONMETAL, GAS, STABLE),
    He(2, "He", "Helium", INERT_GAS, GAS, STABLE),
    Li(3, "Li", "Lithium", ALKALI_METAL, SOLID, STABLE),
    Be(4, "Be", "Beryllium", ALKALINE_EARTH_METAL, SOLID, STABLE),
    B(5, "B", "Boron", METALLOID, SOLID, STABLE),
    C(6, "C", "Carbon", NONMETAL, SOLID, STABLE),
    N(7, "N", "Nitrogen", NONMETAL, GAS, STABLE),
    O(8, "O", "Oxygen", NONMETAL, GAS, STABLE),
    F(9, "F", "Fluorine", HALOGEN, GAS, STABLE),
    Ne(10, "Ne", "Neon", INERT_GAS, GAS, STABLE),
    Na(11, "Na", "Sodium", ALKALI_METAL, SOLID, STABLE),
    Mg(12, "Mg", "Magnesium", ALKALINE_EARTH_METAL, SOLID, STABLE),
    Al(13, "Al", "Aluminium", OTHER_METAL, SOLID, STABLE),
    Si(14, "Si", "Silicon", METALLOID, SOLID, STABLE),
    P(15, "P", "Phosphorus", NONMETAL, SOLID, STABLE),
    S(16, "S", "Sulfur", NONMETAL, SOLID, STABLE),
    Cl(17, "Cl", "Chlorine", HALOGEN, GAS, STABLE),
    Ar(18, "Ar", "Argon", INERT_GAS, GAS, STABLE),
    K(19, "K", "Potassium", ALKALI_METAL, SOLID, STABLE),
    Ca(20, "Ca", "Calcium", ALKALINE_EARTH_METAL, SOLID, STABLE),
    Sc(21, "Sc", "Scandium", TRANSITION_METAL, SOLID, STABLE),
    Ti(22, "Ti", "Titanium", TRANSITION_METAL, SOLID, STABLE),
    V(23, "V", "Vanadium", TRANSITION_METAL, SOLID, STABLE),
    Cr(24, "Cr", "Chromium", TRANSITION_METAL, SOLID, STABLE),
    Mn(25, "Mn", "Manganese", TRANSITION_METAL, SOLID, STABLE),
    Fe(26, "Fe", "Iron", TRANSITION_METAL, SOLID, STABLE),
    Co(27, "Co", "Cobalt", TRANSITION_METAL, SOLID, STABLE),
    Ni(28, "Ni", "Nickel", TRANSITION_METAL, SOLID, STABLE),
    Cu(29, "Cu", "Copper", TRANSITION_METAL, SOLID, STABLE),
    Zn(30, "Zn", "Zinc", TRANSITION_METAL, SOLID, STABLE),
    Ga(31, "Ga", "Gallium", OTHER_METAL, SOLID, STABLE),
    Ge(32, "Ge", "Germanium", METALLOID, SOLID, STABLE),
    As(33, "As", "Arsenic", METALLOID, SOLID, STABLE),
    Se(34, "Se", "Selenium", NONMETAL, SOLID, STABLE),
    Br(35, "Br", "Bromine", HALOGEN, LIQUID, STABLE),
    Kr(36, "Kr", "Krypton", INERT_GAS, GAS, STABLE),
    Rb(37, "Rb", "Rubidium", ALKALI_METAL, SOLID, STABLE),
    Sr(38, "Sr", "Strontium", ALKALINE_EARTH_METAL, SOLID, STABLE),
    Y(39, "Y", "Yttrium", TRANSITION_METAL, SOLID, STABLE),
    Zr(40, "Zr", "Zirconium", TRANSITION_METAL, SOLID, STABLE),
    Nb(41, "Nb", "Niobium", TRANSITION_METAL, SOLID, STABLE),
    Mo(42, "Mo", "Molybdenum", TRANSITION_METAL, SOLID, STABLE),
    Tc(43, "Tc", "Technetium", TRANSITION_METAL, SOLID, HARDLY_RADIOACTIVE),
    Ru(44, "Ru", "Ruthenium", TRANSITION_METAL, SOLID, STABLE),
Rh(45, "Rh", "Rhodium", TRANSITION_METAL, SOLID, STABLE),
Pd(46, "Pd", "Palladium", TRANSITION_METAL, SOLID, STABLE),
Ag(47, "Ag", "Silver", TRANSITION_METAL, SOLID, STABLE),
Cd(48, "Cd", "Cadmium", TRANSITION_METAL, SOLID, STABLE),
In(49, "In", "Indium", OTHER_METAL, SOLID, STABLE),
Sn(50, "Sn", "Tin", OTHER_METAL, SOLID, STABLE),
Sb(51, "Sb", "Antimony", METALLOID, SOLID, STABLE),
Te(52, "Te", "Tellurium", METALLOID, SOLID, STABLE),
I(53, "I", "Iodine", HALOGEN, SOLID, STABLE),
Xe(54, "Xe", "Xenon", INERT_GAS, GAS, STABLE),
Cs(55, "Cs", "Caesium", ALKALI_METAL, SOLID, STABLE),
Ba(56, "Ba", "Barium", ALKALINE_EARTH_METAL, SOLID, STABLE),
La(57, "La", "Lanthanum", LANTHANIDE, SOLID, STABLE),
Ce(58, "Ce", "Cerium", LANTHANIDE, SOLID, STABLE),
Pr(59, "Pr", "Praseodymium", LANTHANIDE, SOLID, STABLE),
Nd(60, "Nd", "Neodymium", LANTHANIDE, SOLID, STABLE),
Pm(61, "Pm", "Promethium", LANTHANIDE, SOLID, RADIOACTIVE),
Sm(62, "Sm", "Samarium", LANTHANIDE, SOLID, STABLE),
Eu(63, "Eu", "Europium", LANTHANIDE, SOLID, STABLE),
Gd(64, "Gd", "Gadolinium", LANTHANIDE, SOLID, STABLE),
Tb(65, "Tb", "Terbium", LANTHANIDE, SOLID, STABLE),
Dy(66, "Dy", "Dysprosium", LANTHANIDE, SOLID, STABLE),
Ho(67, "Ho", "Holmium", LANTHANIDE, SOLID, STABLE),
Er(68, "Er", "Erbium", LANTHANIDE, SOLID, STABLE),
Tm(69, "Tm", "Thulium", LANTHANIDE, SOLID, STABLE),
Yb(70, "Yb", "Ytterbium", LANTHANIDE, SOLID, STABLE),
Lu(71, "Lu", "Lutetium", LANTHANIDE, SOLID, STABLE),
Hf(72, "Hf", "Hafnium", TRANSITION_METAL, SOLID, STABLE),
Ta(73, "Ta", "Tantalum", TRANSITION_METAL, SOLID, STABLE),
W(74, "W", "Tungsten", TRANSITION_METAL, SOLID, STABLE),
Re(75, "Re", "Rhenium", TRANSITION_METAL, SOLID, STABLE),
Os(76, "Os", "Osmium", TRANSITION_METAL, SOLID, STABLE),
Ir(77, "Ir", "Iridium", TRANSITION_METAL, SOLID, STABLE),
Pt(78, "Pt", "Platinum", TRANSITION_METAL, SOLID, STABLE),
Au(79, "Au", "Gold", TRANSITION_METAL, SOLID, STABLE),
Hg(80, "Hg", "Mercury", TRANSITION_METAL, LIQUID, STABLE),
Tl(81, "Tl", "Thallium", OTHER_METAL, SOLID, STABLE),
Pb(82, "Pb", "Lead", OTHER_METAL, SOLID, STABLE),
Bi(83, "Bi", "Bismuth", OTHER_METAL, SOLID, HARDLY_RADIOACTIVE),
Po(84, "Po", "Polonium", METALLOID, SOLID, RADIOACTIVE),
At(85, "At", "Astatine", HALOGEN, SOLID, HIGHLY_RADIOACTIVE),
Rn(86, "Rn", "Radon", INERT_GAS, GAS, RADIOACTIVE),
Fr(87, "Fr", "Francium", ALKALI_METAL, SOLID, HIGHLY_RADIOACTIVE),
Ra(88, "Ra", "Radium", ALKALINE_EARTH_METAL, SOLID, SLIGHTLY_RADIOACTIVE),
Ac(89, "Ac", "Actinium", ACTINIDE, SOLID, RADIOACTIVE),
Th(90, "Th", "Thorium", ACTINIDE, SOLID, HARDLY_RADIOACTIVE),
Pa(91, "Pa", "Protactinium", ACTINIDE, SOLID, SLIGHTLY_RADIOACTIVE),
U(92, "U", "Uranium", ACTINIDE, SOLID, HARDLY_RADIOACTIVE),
Np(93, "Np", "Neptunium", ACTINIDE, SOLID, HARDLY_RADIOACTIVE),
Pu(94, "Pu", "Plutonium", ACTINIDE, SOLID, HARDLY_RADIOACTIVE),
Am(95, "Am", "Americium", ACTINIDE, SOLID, SLIGHTLY_RADIOACTIVE),
Cm(96, "Cm", "Curium", ACTINIDE, SOLID, HARDLY_RADIOACTIVE),
Bk(97, "Bk", "Berkelium", ACTINIDE, SOLID, SLIGHTLY_RADIOACTIVE),
Cf(98, "Cf", "Californium", ACTINIDE, SOLID, SLIGHTLY_RADIOACTIVE),
Es(99, "Es", "Einsteinium", ACTINIDE, SOLID, RADIOACTIVE),
Fm(100, "Fm", "Fermium", ACTINIDE, SOLID, RADIOACTIVE),
Md(101, "Md", "Mendelevium", ACTINIDE, SOLID, RADIOACTIVE),
No(102, "No", "Nobelium", ACTINIDE, SOLID, HIGHLY_RADIOACTIVE),
Lr(103, "Lr", "Lawrencium", ACTINIDE, SOLID, HIGHLY_RADIOACTIVE),
Rf(104, "Rf", "Rutherfordium", TRANSITION_METAL, SOLID, HIGHLY_RADIOACTIVE),
Db(105, "Db", "Dubnium", TRANSITION_METAL, SOLID, RADIOACTIVE),
Sg(106, "Sg", "Seaborgium", TRANSITION_METAL, SOLID, HIGHLY_RADIOACTIVE),
Bh(107, "Bh", "Bohrium", TRANSITION_METAL, SOLID, HIGHLY_RADIOACTIVE),
Hs(108, "Hs", "Hassium", TRANSITION_METAL, SOLID, HIGHLY_RADIOACTIVE),
Mt(109, "Mt", "Meitnerium", TRANSITION_METAL, SOLID, EXTREMELY_RADIOACTIVE),
Ds(110, "Ds", "Darmstadtium", TRANSITION_METAL, SOLID, EXTREMELY_RADIOACTIVE),
Rg(111, "Rg", "Roentgenium", TRANSITION_METAL, SOLID, EXTREMELY_RADIOACTIVE),
Cn(112, "Cn", "Copernicium", TRANSITION_METAL, SOLID, EXTREMELY_RADIOACTIVE),
Nh(113, "Nh", "Nihonium", OTHER_METAL, SOLID, EXTREMELY_RADIOACTIVE),
Fl(114, "Fl", "Flerovium", OTHER_METAL, SOLID, EXTREMELY_RADIOACTIVE),
Mc(115, "Mc", "Moscovium", OTHER_METAL, SOLID, EXTREMELY_RADIOACTIVE),
Lv(116, "Lv", "Livermorium", OTHER_METAL, SOLID, EXTREMELY_RADIOACTIVE),
Ts(117, "Ts", "Tennessine", HALOGEN, SOLID, EXTREMELY_RADIOACTIVE),
Og(118, "Og", "Oganesson", INERT_GAS, GAS, EXTREMELY_RADIOACTIVE);
private static final Map<Integer, ElementEnum> BY_ID = new LinkedHashMap<>();
private static final Map<String, ElementEnum> BY_SYMBOL = new HashMap<>();
static {
for (ElementEnum e : values()) {
BY_ID.put(e.atomicNumber, e);
BY_SYMBOL.put(e.symbol, e);
}
}
public final int atomicNumber;
public final String symbol;
public final String englishName;
public final ElementClassification classification;
public final ChemicalRoomState roomState;
public final RadiationLevel radioactivity;
ElementEnum(int atomicNumber, String symbol, String englishName, ElementClassification classification, ChemicalRoomState roomState, RadiationLevel radioactivity) {
this.atomicNumber = atomicNumber;
this.symbol = symbol;
this.englishName = englishName;
this.classification = classification;
this.roomState = roomState;
this.radioactivity = radioactivity;
}
public static ElementEnum getById(int id) {
return BY_ID.get(id);
}
public static ElementEnum getBySymbol(String symbol) {
return BY_SYMBOL.get(symbol);
}
public static Collection<ElementEnum> all() {
return BY_ID.values();
}
public int getColor() {
return classification.color;
}
public String getTranslationKey() {
return "element." + symbol;
}
}