package com.povchem.chemistry;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.*;
import java.util.function.Consumer;

import static com.povchem.chemistry.MoleculeEnum.*;

public class PharmacologyEffects {
    private static final Map<MoleculeEnum, List<Consumer<LivingEntity>>> EFFECTS = new HashMap<>();

    private static void add(MoleculeEnum m, Consumer<LivingEntity> eff) {
        EFFECTS.computeIfAbsent(m, k -> new ArrayList<>()).add(eff);
    }

    public static void init() {
        EFFECTS.clear();
        add(water, e -> { if (e instanceof Player p) p.getFoodData().eat(1, 0.1f); });
        add(starch, e -> { if (e instanceof Player p) p.getFoodData().eat(6, 0.2f); });
        add(xylitol, e -> { if (e instanceof Player p) p.getFoodData().eat(6, 0.2f); });
        add(sucrose, e -> { if (e instanceof Player p) p.getFoodData().eat(1, 0.1f); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 0)); });
        add(glucose, e -> { if (e instanceof Player p) p.getFoodData().eat(3, 0.2f); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 0)); });
        add(mycotoxin, e -> { e.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 6)); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 240, 0)); });
        add(ethanol, e -> { e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 600, 4)); if (e instanceof Player p) p.getFoodData().eat(1, 0.1f); });
        add(cyanide, e -> e.addEffect(new MobEffectInstance(MobEffects.WITHER, 800, 2)));
        add(penicillin, e -> { e.removeAllEffects(); e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 800, 2)); });
        add(asprin, e -> { e.removeAllEffects(); e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0)); });
        add(testosterone, e -> { e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, 1)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 0)); });
        add(pantherine, e -> { e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 600, 2)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 800, 1)); });
        add(mescaline, e -> { e.hurt(e.damageSources().magic(), 2.0f); e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 1200, 3)); e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 600, 3)); });
        for (MoleculeEnum burn : List.of(phosgene, aalc, sulfuricAcid, buli, hcl)) add(burn, e -> e.igniteForSeconds(4));
        add(tetrodotoxin, e -> { e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 4)); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1)); });
        add(fingolimod, e -> { e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 0)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 0)); e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1200, 0)); });
        add(nodularin, e -> { e.addEffect(new MobEffectInstance(MobEffects.POISON, 600, 2)); e.addEffect(new MobEffectInstance(MobEffects.HUNGER, 1200, 2)); });
        add(theobromine, e -> { e.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 600, 1)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1)); });
        add(retinol, e -> e.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0)));
        add(metblue, e -> { e.removeAllEffects(); e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 2)); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 2)); });
        add(meoh, e -> { e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400, 3)); e.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 1)); });
        add(radchlor, e -> { e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 2400, 3)); e.addEffect(new MobEffectInstance(MobEffects.POISON, 400, 3)); });

        for (MoleculeEnum aa : List.of(glycine, alinine, arginine, proline, leucine, isoleucine, cysteine, valine, threonine, histidine, methionine, tyrosine, asparagine, asparticAcid, phenylalanine, serine)) {
            add(aa, e -> {
                if (e instanceof Player p) p.getFoodData().eat(2, 0.1f);
                e.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 400, 0));
                e.addEffect(new MobEffectInstance(MobEffects.JUMP, 400, 0));
            });
        }
    }

    public static boolean hasEffects(MoleculeEnum m) { return EFFECTS.containsKey(m); }

    public static void apply(MoleculeEnum m, LivingEntity entity) {
        var list = EFFECTS.get(m);
        if (list != null) for (var c : list) c.accept(entity);
    }
}