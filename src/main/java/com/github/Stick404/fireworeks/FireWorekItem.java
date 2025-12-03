package com.github.Stick404.fireworeks;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.Consumer;

import static com.github.Stick404.fireworeks.Fireworeks.FIREWOREK_COMPONANT;

public class FireWorekItem extends Item {
    public FireWorekItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext useOnContext) {
        if (useOnContext.getLevel().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = useOnContext.getItemInHand();
        var data = stack.get(FIREWOREK_COMPONANT);
        if (data == null) return InteractionResult.FAIL;


        Level level = useOnContext.getLevel();
        ItemStack itemStack = useOnContext.getItemInHand();
        Vec3 vec3 = useOnContext.getClickLocation();
        Direction direction = useOnContext.getClickedFace();
        level.addFreshEntity(new FireWorekEntity(level, vec3.x + (double)direction.getStepX() * 0.15, vec3.y + (double)direction.getStepY() * 0.15, vec3.z + (double)direction.getStepZ() * 0.15, itemStack));
        stack.shrink(1);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext tooltipContext, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        var data = itemStack.get(FIREWOREK_COMPONANT);
        if (data == null) return;
        consumer.accept(Component.translatable("hover.fireworeks.count").append("" + data.clumpCount()).withStyle(ChatFormatting.GOLD));
        consumer.accept(Component.translatable("hover.fireworeks.firework").append("" + data.firework().get(DataComponents.FIREWORKS).flightDuration()).withStyle(ChatFormatting.RED)); //
        HashMap<Component, Integer> map = new HashMap<>();
        for (var ore : data.ores()) {
            map.compute(Component.translatable("block." + ore.toLanguageKey()), (a, b) -> {if (b == null) return 1; else return b+1;});
        }

        MutableComponent builder = Component.translatable("hover.fireworeks.ores");
        int count = 0;
        for (var ore : map.entrySet()) {
            builder.append("" +ore.getValue()).append("x ").append(ore.getKey()); //(ore.getValue()).append("x ").append(ore.getKey()).append(", ");
            if (count != map.size() -1) {
                builder.append(", ");
            }
            count++;
        }
        consumer.accept(builder.withStyle(ChatFormatting.AQUA));
    }
}