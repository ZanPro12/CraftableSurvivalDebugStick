package com.zanpro.survivaldebugstick;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SurvivalDebugStickMod implements ModInitializer {
    public static final String MOD_ID = "survivaldebugstick";

    @Override
    public void onInitialize() {
        ModComponents.initialize();
        ModItems.initialize();

        PayloadTypeRegistry.serverboundPlay().register(DebugStickActionC2SPayload.ID, DebugStickActionC2SPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(DebugStickActionC2SPayload.ID, (payload, context) -> {
            ServerPlayer player = context.player();

            if (player.isSpectator()) {
                return;
            }

            Level level = player.level();
            BlockPos pos = payload.pos();

            if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0) {
                return;
            }

            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof SurvivalDebugStickItem debugStickItem)) {
                return;
            }

            if (payload.updateValue()) {
                debugStickItem.handleRightClick(player, level, pos, stack, payload.reverse());
            } else {
                debugStickItem.handleLeftClick(player, level, pos, stack, payload.reverse());
            }
        });

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (player.isSpectator()) {
                return InteractionResult.PASS;
            }

            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof SurvivalDebugStickItem) {
                return InteractionResult.FAIL;
            }

            return InteractionResult.PASS;
        });
    }
}