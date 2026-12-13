package com.povchem.chemistry;

public sealed interface ChemicalComponent permits ChemicalComponent.ElementPart, ChemicalComponent.MoleculePart {
    int amount();

    record ElementPart(ElementEnum element, int amount) implements ChemicalComponent {
        public ElementPart(ElementEnum element) { this(element, 1); }
    }

    record MoleculePart(MoleculeEnum molecule, int amount) implements ChemicalComponent {
        public MoleculePart(MoleculeEnum molecule) { this(molecule, 1); }
    }
}