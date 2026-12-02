package com.zanpro.survivaldebugstick;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.List;

public class SurvivalDebugStickItem extends Item {
    public SurvivalDebugStickItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.SUCCESS;
    }

    public void handleLeftClick(ServerPlayer player, Level level, BlockPos pos, ItemStack stack, boolean reverse) {
        BlockState state = level.getBlockState(pos);
        List<Property<?>> properties = new ArrayList<>(state.getProperties());
        if (properties.isEmpty()) {
            return;
        }

        int currentIndex = stack.getOrDefault(ModComponents.SELECTED_PROPERTY_INDEX, 0);
        int nextIndex = reverse
                ? Math.floorMod(currentIndex - 1, properties.size())
                : Math.floorMod(currentIndex + 1, properties.size());

        stack.set(ModComponents.SELECTED_PROPERTY_INDEX, nextIndex);

        Property<?> next = properties.get(nextIndex);
        sendStatus(player, "Selected \"" + formatName(next.getName()) + "\"");
    }

    public void handleRightClick(ServerPlayer player, Level level, BlockPos pos, ItemStack stack, boolean reverse) {
        BlockState state = level.getBlockState(pos);
        List<Property<?>> properties = new ArrayList<>(state.getProperties());
        if (properties.isEmpty()) {
            return;
        }

        int index = Math.floorMod(stack.getOrDefault(ModComponents.SELECTED_PROPERTY_INDEX, 0), properties.size());
        Property<?> selected = properties.get(index);

        BlockState newState = cycleSelectedValue(state, selected, reverse);
        if (newState != state) {
            level.setBlockAndUpdate(pos, newState);
        }

        sendStatus(player, formatName(selected.getName()) + " = " + selectedValueToString(newState, selected));
    }

    private void sendStatus(ServerPlayer player, String text) {
        player.sendSystemMessage(Component.literal(text), true);
    }

    private String formatName(String raw) {
        String[] parts = raw.replace('_', ' ').split(" ");
        StringBuilder result = new StringBuilder();

        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }

            if (!result.isEmpty()) {
                result.append(' ');
            }

            result.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                result.append(part.substring(1));
            }
        }

        return result.toString();
    }

    private <T extends Comparable<T>> BlockState cycleSelectedValue(BlockState state, Property<T> property, boolean reverse) {
        if (!reverse) {
            return state.cycle(property);
        }

        List<T> values = new ArrayList<>(property.getPossibleValues());
        T currentValue = state.getValue(property);
        int index = values.indexOf(currentValue);
        int previousIndex = Math.floorMod(index - 1, values.size());
        return state.setValue(property, values.get(previousIndex));
    }

    private <T extends Comparable<T>> String selectedValueToString(BlockState state, Property<T> property) {
        return formatName(String.valueOf(state.getValue(property)));
    }
}