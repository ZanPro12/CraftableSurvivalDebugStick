package com.zanpro.survivaldebugstick;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class SurvivalDebugStickClient implements ClientModInitializer {
    private boolean attackWasDown = false;
    private boolean useWasDown = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
    }

    private void onEndClientTick(Minecraft client) {
        boolean attackDown = client.options.keyAttack.isDown();
        boolean useDown = client.options.keyUse.isDown();

        try {
            if (client.player == null || client.level == null) {
                return;
            }

            ItemStack stack = client.player.getMainHandItem();
            if (!(stack.getItem() instanceof SurvivalDebugStickItem)) {
                return;
            }

            if (!(client.hitResult instanceof BlockHitResult blockHit)
                    || client.hitResult.getType() != HitResult.Type.BLOCK) {
                return;
            }

            if (attackDown && !attackWasDown) {
                ClientPlayNetworking.send(new DebugStickActionC2SPayload(
                        blockHit.getBlockPos(),
                        false,
                        client.player.isShiftKeyDown()
                ));
            }

            if (useDown && !useWasDown) {
                ClientPlayNetworking.send(new DebugStickActionC2SPayload(
                        blockHit.getBlockPos(),
                        true,
                        client.player.isShiftKeyDown()
                ));
            }
        } finally {
            attackWasDown = attackDown;
            useWasDown = useDown;
        }
    }
}