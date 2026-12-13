package com.povchem.item;

import com.povchem.PovChemConfig;
import com.povchem.chemistry.ElementEnum;
import com.povchem.component.PovChemDataComponents;
import com.povchem.polytool.ElementAlloy;
import com.povchem.polytool.PolytoolData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;


import java.util.*;

import static com.povchem.chemistry.ElementEnum.*;

public class PolytoolItem extends DiggerItem {
    public PolytoolItem(Properties props) {
        super(Tiers.NETHERITE, BlockTags.MINEABLE_WITH_PICKAXE, props);
    }

    public static PolytoolData getData(ItemStack stack) {
        return stack.getOrDefault(PovChemDataComponents.POLYTOOL_DATA, PolytoolData.EMPTY);
    }

    public static int getLevel(ItemStack stack, ElementEnum el) {
        return getData(stack).getLevel(el);
    }

    // ПКМ при наличии стака из 64 пробирок элемента в левой руке — вплавляет элемент в Polytool!
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack tool = player.getItemInHand(hand);
        ItemStack off = player.getOffhandItem();
        if (hand == InteractionHand.MAIN_HAND && off.getItem() instanceof ElementTubeItem && off.getCount() >= 64) {
            ElementEnum el = ElementTubeItem.getElement(off);
            if (!level.isClientSide) {
                tool.set(PovChemDataComponents.POLYTOOL_DATA, getData(tool).withAdded(el, 1));
                if (!player.isCreative()) off.shrink(64);
                player.sendSystemMessage(Component.literal("Infused Polytool with " + el.englishName + " (+1)").withStyle(ChatFormatting.AQUA));
            }
            return InteractionResultHolder.sidedSuccess(tool, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float base = 8.0f;
        PolytoolData data = getData(stack);
        for (var entry : data.upgrades().entrySet()) {
            ElementEnum el = ElementEnum.getBySymbol(entry.getKey());
            if (el == null) continue;
            ElementAlloy alloy = ElementAlloy.get(el);
            if (alloy == null) continue;
            int p = entry.getValue();
            if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
                base += (state.is(Blocks.STONE) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.DEEPSLATE) ? alloy.stone : alloy.pickaxe) * p;
            } else if (state.is(BlockTags.MINEABLE_WITH_AXE)) {
                base += alloy.axe * p;
            } else if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
                base += alloy.shovel * p;
            }
        }
        return Math.max(1.0f, base);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Level lvl = target.level();
        float bonusDmg = 0f;
        for (var entry : getData(stack).upgrades().entrySet()) {
            ElementEnum el = ElementEnum.getBySymbol(entry.getKey());
            if (el == null) continue;
            ElementAlloy alloy = ElementAlloy.get(el);
            if (alloy != null) bonusDmg += alloy.sword * entry.getValue();
        }
        if (bonusDmg > 0f && attacker instanceof Player p) {
            target.hurt(lvl.damageSources().playerAttack(p), bonusDmg);
        }

        int u = getLevel(stack, U);
        if (u > 0) for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(u))) if (e != attacker) e.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 1));

        int cl = getLevel(stack, Cl);
        if (cl > 0) for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(cl))) if (e != attacker) e.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1));

        int mg = getLevel(stack, Mg);
        if (mg > 0) for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(mg))) if (e != attacker) e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 1));

        int s = getLevel(stack, S);
        if (s > 0) target.igniteForSeconds(s + 1);

        int he = getLevel(stack, He);
        if (he > 0) target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 40 * he, 1));

        int pb = getLevel(stack, Pb);
        if (pb > 0 && !lvl.isClientSide) {
            for (LivingEntity e : lvl.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(pb * 3))) {
                if (e != attacker) e.setDeltaMovement(e.getDeltaMovement().x, -2.5, e.getDeltaMovement().z);
            }
        }

        int pt = getLevel(stack, Pt);
        if (pt > 0 && !lvl.isClientSide && lvl.random.nextInt(50) < pt + 1) {
            lvl.addFreshEntity(new ExperienceOrb(lvl, target.getX(), target.getY(), target.getZ(), pt * 3));
        }

        int ag = getLevel(stack, Ag);
        if (ag > 0 && (target instanceof EnderMan || target instanceof Endermite) && attacker instanceof Player p) {
            target.hurt(lvl.damageSources().playerAttack(p), 2.0f * ag);
        }

        int b = getLevel(stack, B);
        if (b > 0 && target instanceof Spider && attacker instanceof Player p) {
            target.hurt(lvl.damageSources().playerAttack(p), 2.0f * b);
        }

        int kr = getLevel(stack, Kr);
        if (kr > 0 && target.getArmorValue() > 15 && attacker instanceof Player p) {
            target.hurt(lvl.damageSources().magic(), 2.0f * kr);
        }

        return true;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide && miner instanceof Player player) {
            int c = getLevel(stack, C);
            if (c > 0 && (state.is(Blocks.COAL_ORE) || state.is(Blocks.DEEPSLATE_COAL_ORE))) {
                Block.popResource(level, pos, new ItemStack(Items.COAL, level.random.nextInt(c + 1)));
            }
            if (c > 0 && (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE))) {
                Block.popResource(level, pos, new ItemStack(Items.DIAMOND, level.random.nextInt(c + 1)));
            }

            int br = getLevel(stack, Br);
            if (br > 0 && (state.is(Blocks.GOLD_ORE) || state.is(Blocks.DEEPSLATE_GOLD_ORE))) {
                Block.popResource(level, pos, new ItemStack(Items.GOLD_INGOT, 1 + level.random.nextInt(br + 1)));
            }

            int fe = getLevel(stack, Fe);
            if (fe > 0 && state.is(BlockTags.BASE_STONE_OVERWORLD) == false && (state.getBlock().getDescriptionId().contains("ore"))) {
                veinMine(level, pos, state.getBlock(), fe * 3, player);
            }

            int ni = getLevel(stack, Ni);
            if (ni > 0) {
                for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(ni * 2))) {
                    item.setPos(player.getX(), player.getY(), player.getZ());
                }
            }

            int o = getLevel(stack, O);
            if (o > 0) player.setAirSupply(Math.min(player.getMaxAirSupply(), player.getAirSupply() + o * 30));

            int na = getLevel(stack, Na);
            if (na > 0 && level.getMaxLocalRawBrightness(pos) < 8 && level.getBlockState(pos).isAir() && Blocks.TORCH.defaultBlockState().canSurvive(level, pos)) {
                level.setBlock(pos, Blocks.TORCH.defaultBlockState(), 3);
            }

            int hg = getLevel(stack, Hg);
            if (hg > 0) {
                for (int i = 1; i <= hg * 4; i++) {
                    if (level.getBlockState(pos.below(i)).is(Blocks.LAVA)) {
                        player.sendSystemMessage(Component.literal("WARNING: LAVA UNDERNEATH").withStyle(ChatFormatting.RED));
                        break;
                    }
                }
            }

            int zn = getLevel(stack, Zn);
            if (zn > 0 && state.is(Blocks.DIRT) && level.random.nextInt(8192) < 1 + zn) {
                Block.popResource(level, pos, new ItemStack(Items.DIAMOND));
            }

            int f = getLevel(stack, F);
            if (f > 0 && level.random.nextInt(10) < f) {
                player.getFoodData().eat(2, 0.2f);
            }

            int cs = getLevel(stack, Cs);
            if (cs > 0 && state.is(Blocks.STONE) && !PovChemConfig.safePolytoolExplosions) {
                level.explode(player, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, Math.min(4f, cs), Level.ExplosionInteraction.BLOCK);
            }
        }
        return true;
    }

    private void veinMine(Level level, BlockPos start, Block targetBlock, int maxBlocks, Player player) {
        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(start);
visited.add(start);
int broken = 0;
while (!queue.isEmpty() && broken < maxBlocks) {
BlockPos cur = queue.poll();
for (Direction dir : Direction.values()) {
BlockPos next = cur.relative(dir);
if (visited.add(next) && level.getBlockState(next).is(targetBlock)) {
level.destroyBlock(next, true, player);
queue.add(next);
broken++;
if (broken >= maxBlocks) break;
}
}
}
}
@Override
public void appendHoverText(ItemStack stack, TooltipContext ctx, List tip, TooltipFlag flag) {
PolytoolData data = getData(stack);
if (data.upgrades().isEmpty()) {
tip.add(Component.literal("Hold 64 Element Tubes in offhand & Right-Click to infuse!").withStyle(ChatFormatting.DARK_GREEN));
return;
}
for (var entry : data.upgrades().entrySet()) {
ElementEnum el = ElementEnum.getBySymbol(entry.getKey());
String name = el != null ? el.englishName : entry.getKey();
tip.add(Component.literal("• " + name + " Lv." + entry.getValue()).withStyle(ChatFormatting.AQUA));
}
}
}