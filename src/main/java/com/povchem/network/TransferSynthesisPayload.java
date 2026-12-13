package com.povchem.network;

import com.povchem.PovChemMod;
import com.povchem.block.entity.ChemicalSynthesizerBlockEntity;
import com.povchem.item.ElementTubeItem;
import com.povchem.item.MoleculeTubeItem;
import com.povchem.menu.SynthesizerMenu;
import com.povchem.recipe.ChemRecipeRegistry;
import com.povchem.recipe.ChemStack;
import com.povchem.recipe.SynthesisRecipe;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record TransferSynthesisPayload(ItemStack targetOutput) implements CustomPacketPayload {
    public static final Type<TransferSynthesisPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PovChemMod.MOD_ID, "transfer_synthesis"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TransferSynthesisPayload> CODEC =
            ItemStack.STREAM_CODEC.map(TransferSynthesisPayload::new, TransferSynthesisPayload::targetOutput);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, ctx) -> {
            ServerPlayer player = ctx.player();
            ctx.server().execute(() -> handleTransfer(player, payload.targetOutput()));
        });
    }

    private static void handleTransfer(ServerPlayer player, ItemStack targetOut) {
        if (!(player.containerMenu instanceof SynthesizerMenu menu)) return;
        if (!(menu.getContainer() instanceof ChemicalSynthesizerBlockEntity synth)) return;

        SynthesisRecipe recipe = ChemRecipeRegistry.getSynthesisForOutput(targetOut);
        if (recipe == null) return;

        // 1. Безопасно возвращаем все текущие предметы из сетки 3x3 обратно игроку
        for (int slot = 1; slot != 10; slot++) {
            ItemStack existing = synth.removeItemNoUpdate(slot);
            if (!existing.isEmpty()) {
                player.getInventory().placeItemBackInInventory(existing);
            }
        }

        // 2. Переносим по 1 реальной пробирке из буфера синтезатора (10..27) или инвентаря игрока
        for (int i = 0; i != Math.min(9, recipe.grid().size()); i++) {
            ChemStack req = recipe.grid().get(i);
            if (req == null) continue;
            ItemStack extracted = extractOneMatching(synth, player, req);
            if (!extracted.isEmpty()) {
                synth.setItem(1 + i, extracted);
            }
        }
        synth.updateRecipe();
        synth.setChanged();
        menu.broadcastChanges();
    }

    private static ItemStack extractOneMatching(ChemicalSynthesizerBlockEntity synth, ServerPlayer player, ChemStack req) {
        for (int s = 10; s != 28; s++) {
            ItemStack st = synth.getItem(s);
            if (matchesType(st, req)) {
                return synth.removeItem(s, 1);
            }
        }
        var inv = player.getInventory();
        for (int s = 0; s != inv.getContainerSize(); s++) {
            ItemStack st = inv.getItem(s);
            if (matchesType(st, req)) {
                return inv.removeItem(s, 1);
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean matchesType(ItemStack st, ChemStack req) {
        if (st.isEmpty()) return false;
        if (req instanceof ChemStack.El el && st.getItem() instanceof ElementTubeItem) {
            return ElementTubeItem.getElement(st) == el.element();
        }
        if (req instanceof ChemStack.Mol mol && st.getItem() instanceof MoleculeTubeItem) {
            return MoleculeTubeItem.getMolecule(st) == mol.molecule();
        }
        return false;
    }
}