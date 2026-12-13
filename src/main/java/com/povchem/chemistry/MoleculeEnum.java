package com.povchem.chemistry;

import java.util.*;
import static com.povchem.chemistry.ChemicalRoomState.*;
import static com.povchem.chemistry.ElementEnum.*;

public enum MoleculeEnum {
    cellulose(0, "cellulose", 0.0f, 1.0f, 0.0f, 0.0f, 0.25f, 0.0f, SOLID, el(C, 6), el(H, 10), el(O, 5)),
    water(1, "water", 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, LIQUID, el(H, 2), el(O, 1)),
    carbonDioxide(2, "carbonDioxide", 0.5f, 0.5f, 0.5f, 0.25f, 0.25f, 0.25f, GAS, el(C, 1), el(O, 2)),
    nitrogenDioxide(3, "nitrogenDioxide", 1.0f, 0.65f, 0.0f, 0.5f, 0.1412f, 0.1843f, GAS, el(N, 1), el(O, 2)),
    toluene(4, "toluene", 1.0f, 1.0f, 1.0f, 0.8f, 0.8f, 0.8f, LIQUID, el(C, 7), el(H, 8)),
    potassiumNitrate(5, "potassiumNitrate", 0.9f, 0.9f, 0.9f, 0.8f, 0.8f, 0.8f, SOLID, el(K, 1), el(N, 1), el(O, 3)),
    tnt(6, "tnt", 1.0f, 1.0f, 0.0f, 1.0f, 0.65f, 0.0f, SOLID, el(C, 6), el(H, 2), mol(nitrogenDioxide, 3), mol(toluene, 1)),
    siliconDioxide(7, "siliconDioxide", 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, SOLID, el(Si, 1), el(O, 2)),
    calcicPyroxene(8, "calcicPyroxene", SOLID, el(Ca, 1), el(Cr, 1), el(Si, 2), el(O, 6)),
    pyrite(9, "pyrite", SOLID, el(Fe, 1), el(S, 2)),
    nepheline(10, "nepheline", SOLID, el(Al, 1), el(Si, 1), el(O, 4)),
    sulfate(11, "sulfate", SOLID, el(S, 1), el(O, 4)),
    noselite(12, "noselite", SOLID, el(Na, 8), mol(nepheline, 6), mol(sulfate, 1)),
    sodalite(13, "sodalite", SOLID, el(Na, 8), mol(nepheline, 6), el(Cl, 2)),
    nitrate(14, "nitrate", SOLID, el(N, 1), el(O, 3)),
    carbonate(15, "carbonate", SOLID, el(C, 1), el(O, 3)),
    cyanide(16, "cyanide", LIQUID, el(K, 1), el(C, 1), el(N, 1)),
    phosphate(17, "phosphate", SOLID, el(P, 1), el(O, 4)),
    acetate(18, "acetate", SOLID, el(C, 2), el(H, 3), el(O, 2)),
    chromate(19, "chromate", SOLID, el(Cr, 1), el(O, 4)),
    hydroxide(20, "hydroxide", LIQUID, el(O, 1), el(H, 1)),
    ammonium(21, "ammonium", LIQUID, el(N, 1), el(H, 4)),
    hydronium(22, "hydronium", LIQUID, el(H, 3), el(O, 1)),
    peroxide(23, "peroxide", LIQUID, el(O, 2)),
    calciumOxide(24, "calciumOxide", SOLID, el(Ca, 1), el(O, 1)),
    calciumCarbonate(25, "calciumCarbonate", SOLID, el(Ca, 1), mol(carbonate, 1)),
    magnesiumCarbonate(26, "magnesiumCarbonate", SOLID, el(Mg, 1), mol(carbonate, 1)),
    lazurite(27, "lazurite", SOLID, el(Na, 8), mol(nepheline, 1), mol(sulfate, 1)),
    isoprene(28, "isoprene", SOLID, el(C, 5), el(H, 8)),
    butene(29, "butene", GAS, el(C, 4), el(H, 8)),
    polyisobutylene(30, "polyisobutylene", LIQUID, mol(butene, 16), mol(isoprene, 1)),
    malicAcid(31, "malicAcid", SOLID, el(C, 4), el(H, 6), el(O, 5)),
    vinylChloride(32, "vinylChloride", GAS, el(C, 2), el(H, 3), el(Cl, 1)),
    polyvinylChloride(33, "polyvinylChloride", SOLID, mol(vinylChloride, 64)),
    methamphetamine(34, "methamphetamine", SOLID, el(C, 10), el(H, 15), el(N, 1)),
    psilocybin(35, "psilocybin", SOLID, el(C, 12), el(H, 17), el(N, 2), el(O, 4), el(P, 1)),
    iron3oxide(36, "iron3oxide", SOLID, el(Fe, 2), el(O, 3)),
    strontiumNitrate(37, "strontiumNitrate", SOLID, el(Sr, 1), mol(nitrate, 2)),
    magnetite(38, "magnetite", SOLID, el(Fe, 3), el(O, 4)),
    magnesiumOxide(39, "magnesiumOxide", SOLID, el(Mg, 1), el(O, 1)),
    cucurbitacin(40, "cucurbitacin", SOLID, el(C, 30), el(H, 42), el(O, 7)),
    asparticAcid(41, "asparticAcid", SOLID, el(C, 4), el(H, 7), el(N, 1), el(O, 4)),
    hydroxylapatite(42, "hydroxylapatite", SOLID, el(Ca, 5), mol(phosphate, 3), el(O, 1), el(H, 1)),
    alinine(43, "alinine", SOLID, el(C, 3), el(H, 7), el(N, 1), el(O, 2)),
    glycine(44, "glycine", SOLID, el(C, 2), el(H, 5), el(N, 1), el(O, 2)),
    serine(45, "serine", SOLID, el(C, 3), el(H, 7), mol(nitrate, 1)),
    mescaline(46, "mescaline", SOLID, el(C, 11), el(H, 17), mol(nitrate, 1)),
    methyl(47, "methyl", LIQUID, el(C, 1), el(H, 3)),
    methylene(48, "methylene", LIQUID, el(C, 1), el(H, 2)),
    memethacrylate(49, "memethacrylate", LIQUID, mol(methyl, 3), el(C, 2), el(O, 2)),
    pmma(50, "pmma", SOLID, mol(memethacrylate, 3)),
    redPigment(51, "redPigment", SOLID, el(Co, 1), mol(nitrate, 2)),
    orangePigment(52, "orangePigment", SOLID, el(K, 2), el(Cr, 2), el(O, 7)),
    yellowPigment(53, "yellowPigment", SOLID, el(Cr, 1), el(K, 2), el(O, 4)),
    limePigment(54, "limePigment", SOLID, el(Ni, 1), el(Cl, 2)),
    lightbluePigment(55, "lightbluePigment", SOLID, el(Cu, 1), mol(sulfate, 1)),
    purplePigment(56, "purplePigment", SOLID, el(K, 1), el(Mn, 1), el(O, 4)),
    greenPigment(57, "greenPigment", SOLID, el(Co, 1), el(Zn, 1), el(O, 2)),
    blackPigment(58, "blackPigment", GAS, el(C, 1), el(H, 2), el(O, 1)),
    whitePigment(59, "whitePigment", SOLID, el(Ti, 1), el(O, 2)),
    metasilicate(60, "metasilicate", SOLID, el(Si, 1), el(O, 3)),
    beryl(61, "beryl", SOLID, el(Be, 3), el(Al, 2), mol(metasilicate, 6)),
    ethanol(62, "ethanol", LIQUID, el(C, 2), el(H, 5), mol(hydroxide, 1)),
    amphetamine(63, "amphetamine", LIQUID, el(C, 9), el(H, 13), el(N, 1)),
    theobromine(64, "theobromine", SOLID, el(C, 7), el(H, 8), el(N, 4), el(O, 2)),
    starch(65, "starch", SOLID, mol(cellulose, 3)),
    sucrose(66, "sucrose", SOLID, el(C, 12), el(H, 22), el(O, 11)),
    pantherine(67, "pantherine", SOLID, el(C, 4), el(H, 6), el(N, 2), el(O, 2)),
    aluminiumOxide(68, "aluminiumOxide", SOLID, el(Al, 2), el(O, 3)),
    fullrene(69, "fullrene", 0.47f, 0.47f, 0.47f, 0.47f, 0.47f, 0.47f, SOLID, el(C, 64), el(C, 64), el(C, 64), el(C, 64)),
    valine(70, "valine", SOLID, el(C, 5), el(H, 11), el(N, 1), el(O, 2)),
    penicillin(71, "penicillin", SOLID, el(C, 16), el(H, 18), el(N, 2), el(O, 4), el(S, 1)),
    testosterone(72, "testosterone", LIQUID, el(C, 19), el(H, 28), el(O, 2)),
    kaolinite(73, "kaolinite", SOLID, el(Al, 2), el(Si, 2), el(O, 5), mol(hydroxide, 4)),
    fingolimod(74, "fingolimod", SOLID, el(C, 19), el(H, 33), mol(nitrogenDioxide, 1)),
    arginine(75, "arginine", SOLID, el(C, 6), el(H, 14), el(N, 4), el(O, 2)),
    shikimicAcid(76, "shikimicAcid", SOLID, el(C, 7), el(H, 10), el(O, 5)),
    sulfuricAcid(77, "sulfuricAcid", LIQUID, el(H, 2), el(S, 1), el(O, 4)),
    glyphosate(78, "glyphosate", LIQUID, el(C, 3), el(H, 8), el(N, 1), el(O, 5), el(P, 1)),
    asprin(79, "asprin", SOLID, el(C, 9), el(H, 8), el(O, 4)),
    ddt(80, "ddt", SOLID, el(C, 14), el(H, 9), el(Cl, 5)),
    dota(81, "dota", SOLID, el(C, 16), el(H, 28), el(N, 4), el(O, 8)),
    mycotoxin(82, "mycotoxin", 0.89f, 0.83f, 0.07f, 0.89f, 0.83f, 0.07f, SOLID, el(C, 24), el(H, 34), el(O, 9)),
    salt(83, "salt", SOLID, el(Na, 1), el(Cl, 1)),
    ammonia(84, "ammonia", GAS, el(N, 1), el(H, 3)),
    nodularin(85, "nodularin", SOLID, el(C, 41), el(H, 60), el(N, 8), el(O, 10)),
    tetrodotoxin(86, "tetrodotoxin", SOLID, el(C, 11), el(H, 11), el(N, 3), el(O, 8)),
    thc(87, "thc", SOLID, el(C, 21), el(H, 30), el(O, 2)),
    mt(88, "mt", LIQUID, el(C, 9), el(H, 7), el(Mn, 1), el(O, 3)),
    buli(89, "buli", SOLID, el(Li, 1), el(C, 4), el(H, 9)),    plat(90, "plat", SOLID, el(H, 2), el(Pt, 1), el(Cl, 6)),
    phosgene(91, "phosgene", GAS, el(C, 1), el(O, 1), el(Cl, 2)),
    aalc(92, "aalc", LIQUID, el(C, 3), el(H, 5), mol(hydroxide, 1)),
    hist(93, "hist", SOLID, el(C, 17), el(H, 21), el(N, 1), el(O, 1)),
    pal2(94, "pal2", SOLID, el(C, 31), el(H, 42), el(N, 2), el(O, 6)),
    retinol(95, "retinol", SOLID, el(C, 20), el(H, 29), mol(hydroxide, 1)),
    xylitol(96, "xylitol", SOLID, el(C, 5), el(H, 12), el(O, 5)),
    weedex(97, "weedex", SOLID, el(C, 8), el(H, 8), el(Cl, 1), el(N, 3), el(O, 2)),
    xanax(98, "xanax", SOLID, el(C, 17), el(H, 13), el(Cl, 1), el(N, 4)),
    hcl(99, "hcl", LIQUID, el(H, 1), el(Cl, 1)),
    cocaine(100, "cocaine", SOLID, el(C, 17), el(H, 21), el(N, 1), el(O, 4)),
    cocainehcl(101, "cocainehcl", SOLID, mol(cocaine, 1), mol(hcl, 1)),
    blueorgodye(102, "blueorgodye", LIQUID, el(C, 15), el(H, 18)),
    redorgodye(103, "redorgodye", SOLID, el(C, 15), el(H, 11), el(O, 11)),
    purpleorgodye(104, "purpleorgodye", SOLID, el(C, 15), el(H, 11), el(O, 7)),
    olivine(105, "olivine", SOLID, el(Fe, 2), el(Si, 1), el(O, 4)),
    metblue(106, "metblue", SOLID, el(C, 16), el(H, 18), el(N, 3), el(S, 1), el(Cl, 1)),
    meoh(107, "meoh", LIQUID, mol(methyl, 1), mol(hydroxide, 1)),
    lcd(108, "lcd", SOLID, el(C, 34), el(H, 50), el(O, 2)),
    radchlor(109, "radchlor", SOLID, el(Ra, 1), el(Cl, 2)),
    caulerpenyne(110, "caulerpenyne", SOLID, el(C, 21), el(H, 26), el(O, 6)),
    latropine(111, "latropine", SOLID, el(C, 17), el(H, 23), el(N, 1), el(O, 4)),
    gallicacid(112, "gallicacid", SOLID, el(C, 7), el(H, 17), el(O, 5)),
    glucose(113, "glucose", SOLID, el(C, 6), el(H, 12), el(O, 6)),
    tannicacid(114, "tannicacid", SOLID, mol(gallicacid, 10), mol(glucose, 1)),
    hperox(115, "hperox", LIQUID, el(H, 2), mol(peroxide, 1)),
    galliumarsenide(116, "galliumarsenide", SOLID, el(Ga, 1), el(As, 1)),
    fibroin(117, "fibroin", LIQUID, mol(glycine, 1), mol(serine, 1), mol(glycine, 1), mol(alinine, 1), mol(glycine, 1), mol(alinine, 1)),
    aluminiumPhosphate(118, "aluminiumPhosphate", SOLID, el(Al, 1), mol(phosphate, 1)),
    potassiumOxide(119, "potassiumOxide", SOLID, el(K, 2), el(O, 1)),
    sodiumOxide(120, "sodiumOxide", SOLID, el(Na, 2), el(O, 1)),
    plagioclaseAnorthite(121, "plagioclaseAnorthite", SOLID, el(Ca, 1), el(Al, 2), el(Si, 2), el(O, 8)),
    plagioclaseAlbite(122, "plagioclaseAlbite", SOLID, el(Na, 1), el(Al, 2), el(Si, 3), el(O, 8)),
    orthoclase(123, "orthoclase", SOLID, el(K, 1), el(Al, 1), el(Si, 3), el(O, 8)),
    biotite(124, "biotite", SOLID, el(K, 1), el(Fe, 3), el(Al, 1), el(Si, 3), el(O, 10), el(F, 2)),
    augite(125, "augite", SOLID, el(Na, 1), el(Fe, 1), el(Al, 2), el(O, 6)),
    talc(126, "talc", SOLID, el(Mg, 3), el(Si, 4), el(O, 10)),
    propane(127, "propane", GAS, el(C, 3), el(H, 8)),
    peridot(128, "peridot", SOLID, el(Mg, 2), el(O, 4), el(Si, 1)),
    topaz(129, "topaz", SOLID, el(Al, 2), el(O, 4), el(F, 2)),
    zoisite(130, "zoisite", SOLID, el(Ca, 2), el(Al, 3), el(Si, 3), el(O, 13), el(H, 1)),
    cysteine(131, "cysteine", SOLID, el(C, 3), el(H, 7), el(N, 1), el(O, 2), el(S, 1)),
    threonine(132, "threonine", SOLID, el(C, 4), el(H, 9), el(N, 1), el(O, 3)),
    lysine(133, "lysine", SOLID, el(C, 6), el(H, 14), el(N, 2), el(O, 2)),
    methionine(134, "methionine", SOLID, el(C, 5), el(H, 11), el(N, 1), el(O, 2), el(S, 1)),
    tyrosine(135, "tyrosine", SOLID, el(C, 9), el(H, 11), el(N, 1), el(O, 3)),
    histidine(136, "histidine", SOLID, el(C, 6), el(H, 9), el(N, 3), el(O, 2)),
    phenylalanine(137, "phenylalanine", SOLID, el(C, 9), el(H, 11), el(N, 1), el(O, 2)),
    glutamine(138, "glutamine", SOLID, el(C, 5), el(H, 10), el(N, 2), el(O, 3)),
    proline(139, "proline", SOLID, el(C, 5), el(H, 9), el(N, 1), el(O, 2)),
    leucine(140, "leucine", SOLID, el(C, 6), el(H, 13), el(N, 1), el(O, 2)),
    tryptophan(141, "tryptophan", SOLID, el(C, 11), el(H, 12), el(N, 2), el(O, 2)),
    isoleucine(143, "isoleucine", SOLID, el(C, 6), el(H, 13), el(N, 1), el(O, 2)),
    glutamates(144, "glutamates", SOLID, el(C, 5), el(H, 9), el(N, 1), el(O, 4)),
    asparagine(145, "asparagine", SOLID, el(C, 4), el(H, 8), el(N, 2), el(O, 3)),
    keratin(146, "keratin", SOLID, mol(threonine, 1), mol(cysteine, 1), mol(proline, 1), mol(threonine, 1), mol(proline, 1), mol(cysteine, 1), mol(proline, 1)),
    asbestos(147, "asbestos", SOLID, el(Mg, 3), el(Si, 2), el(O, 5), mol(hydroxide, 4)),
    lithiumHydroxide(148, "lithiumHydroxide", SOLID, el(Li, 1), mol(hydroxide, 1)),
    sodiumHydroxide(149, "sodiumHydroxide", SOLID, el(Na, 1), mol(hydroxide, 1)),
    potassiumHydroxide(150, "potassiumHydroxide", SOLID, el(K, 1), mol(hydroxide, 1)),
    rubidiumHydroxide(151, "rubidiumHydroxide", SOLID, el(Rb, 1), mol(hydroxide, 1)),
    cesiumHydroxide(152, "cesiumHydroxide", SOLID, el(Cs, 1), mol(hydroxide, 1)),
    franciumHydroxide(153, "franciumHydroxide", SOLID, el(Fr, 1), mol(hydroxide, 1)),
    hypophosphite(154, "hypophosphite", SOLID, el(H, 2), el(P, 1), el(O, 2)),
    aluminiumHypophosphite(155, "aluminiumHypophosphite", SOLID, el(Al, 1), mol(hypophosphite, 3)),
    omphacite(156, "omphacite", SOLID, el(Ca, 1), el(Al, 1), el(Si, 2), el(O, 6)),
    silicate(157, "silicate", SOLID, el(Si, 1), el(O, 4)),
    pyrope(158, "pyrope", SOLID, el(Mg, 3), el(Al, 2), mol(silicate, 3)),
    almadine(159, "almadine", SOLID, el(Fe, 3), el(Al, 2), mol(silicate, 3)),
    spessartine(160, "spessartine", SOLID, el(Mn, 3), el(Al, 2), mol(silicate, 3)),
    redGarnet(161, "redGarnet", SOLID, mol(pyrope, 3), mol(almadine, 5), mol(spessartine, 8)),
    forsterite(162, "forsterite", SOLID, el(Mg, 2), mol(silicate, 1)),
    chromite(163, "chromite", SOLID, el(Fe, 1), el(Cr, 2), el(O, 4)),
    siliconOxide(164, "siliconOxide", SOLID, el(Si, 1), el(O, 1)),
    ironOxide(165, "ironOxide", SOLID, el(Fe, 1), el(O, 1)),
    galliumOxide(166, "galliumOxide", SOLID, el(Ga, 1), el(O, 2)),
    arsenicOxide(167, "arsenicOxide", SOLID, el(As, 1), el(O, 2)),
    sulfurDioxide(168, "sulfurDioxide", GAS, el(S, 1), el(O, 2)),
    hydrogenSulfide(169, "hydrogenSulfide", GAS, el(H, 2), el(S, 1)),
    sodiumBisulfate(170, "sodiumBisulfate", SOLID, el(Na, 1), el(H, 1), mol(sulfate, 1)),
    sodiumSulfate(171, "sodiumSulfate", SOLID, el(Na, 2), mol(sulfate, 1)),
    dimethyltryptamine(172, "dimethyltryptamine", SOLID, el(C, 12), el(H, 16), el(N, 2)),
    oleicAcid(173, "oleicAcid", SOLID, el(C, 18), el(H, 34), el(O, 2));

    private static final Map<Integer, MoleculeEnum> BY_ID = new LinkedHashMap<>();
    private static final Map<String, MoleculeEnum> BY_NAME = new HashMap<>();

    static {
        for (MoleculeEnum m : values()) {
            BY_ID.put(m.id, m);
            BY_NAME.put(m.keyName, m);
        }
    }

    public final int id;
    public final String keyName;
    public final int color1;
    public final int color2;
    public final ChemicalRoomState roomState;
    public final List<ChemicalComponent> components;
    private String formulaCache;
    private RadiationLevel radiationCache;

    MoleculeEnum(int id, String keyName, float r1, float g1, float b1, float r2, float g2, float b2, ChemicalRoomState roomState, ChemicalComponent... components) {
        this.id = id;
        this.keyName = keyName;
        this.color1 = toRgb(r1, g1, b1);
        this.color2 = toRgb(r2, g2, b2);
        this.roomState = roomState;
        this.components = List.of(components);
    }

    MoleculeEnum(int id, String keyName, ChemicalRoomState roomState, ChemicalComponent... components) {
        this(id, keyName,
                randColor((long) keyName.hashCode()),
                randColor((long) keyName.hashCode() * 2L),
                randColor((long) keyName.hashCode() * 3L),
                randColor((long) keyName.hashCode() * 4L),
                randColor((long) keyName.hashCode() * 5L),
                randColor((long) keyName.hashCode() * 6L),
                roomState, components);
    }

    private static float randColor(long seed) { return new Random(seed).nextFloat(); }
    private static int toRgb(float r, float g, float b) {
        return 0xFF000000 | (Math.min(255, Math.max(0, (int) (r * 255f))) << 16)
                | (Math.min(255, Math.max(0, (int) (g * 255f))) << 8)
                | Math.min(255, Math.max(0, (int) (b * 255f)));
    }
    private static ChemicalComponent el(ElementEnum e, int count) { return new ChemicalComponent.ElementPart(e, count); }
    private static ChemicalComponent mol(MoleculeEnum m, int count) { return new ChemicalComponent.MoleculePart(m, count); }

    public static MoleculeEnum getById(int id) { return BY_ID.getOrDefault(id, water); }
    public static MoleculeEnum getByName(String name) { return BY_NAME.get(name); }
    public static Collection<MoleculeEnum> all() { return BY_ID.values(); }

    public String getFormula() {
        if (formulaCache == null) {
            StringBuilder sb = new StringBuilder();
            for (ChemicalComponent c : components) {
                if (c instanceof ChemicalComponent.ElementPart ep) {
                    sb.append(ep.element().symbol);
                    if (ep.amount() > 1) sb.append(ep.amount());
                } else if (c instanceof ChemicalComponent.MoleculePart mp) {
                    if (mp.amount() > 1) sb.append("(");
                    sb.append(mp.molecule().getFormula());
                    if (mp.amount() > 1) sb.append(")").append(mp.amount());
                }
            }
            formulaCache = sb.toString();
        }
        return formulaCache;
    }

    public String getSubscriptFormula() {
        String raw = getFormula();
        StringBuilder sb = new StringBuilder(raw.length());
        for (char c : raw.toCharArray()) {
if (c >= '0' && c <= '9') sb.append((char) ('\u2080' + (c - '0')));
else sb.append(c);
}
return sb.toString();
}
public RadiationLevel radioactivity() {
if (radiationCache == null) {
RadiationLevel highest = RadiationLevel.STABLE;
for (ChemicalComponent c : components) {
RadiationLevel sub = (c instanceof ChemicalComponent.ElementPart ep)
? ep.element().radioactivity
: ((ChemicalComponent.MoleculePart) c).molecule().radioactivity();
if (sub.isRadioactive() && (!highest.isRadioactive() || sub.halfLifeTicks < highest.halfLifeTicks)) highest = sub;
}
radiationCache = highest;
}
return radiationCache;
}
public String getTranslationKey() { return "molecule." + keyName; }
}