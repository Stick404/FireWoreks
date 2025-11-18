package com.github.Stick404.fireworeks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.ProjectileDispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

public class Fireworeks implements ModInitializer {
    public static final String MODID = "fireworeks";

    public static final RecipeSerializer<FireWorekRecipe> FIREWOREK_ROCKET_CRAFT = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, ResourceLocation.fromNamespaceAndPath(MODID, "fireworeks"), new CustomRecipe.Serializer<>(FireWorekRecipe::new));

    public static final Codec<FireWorekRecipe.ItemsGotten> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.INT.fieldOf("clumpCount").forGetter(FireWorekRecipe.ItemsGotten::clumpCount),
            ItemStack.CODEC.fieldOf("firework").forGetter(FireWorekRecipe.ItemsGotten::firework),
            Codec.list(ResourceLocation.CODEC).fieldOf("ores").forGetter(FireWorekRecipe.ItemsGotten::ores)
    ).apply(builder, FireWorekRecipe.ItemsGotten::new));

    public static final EntityType<FireWorekEntity> FIREWOREK_ROCKET = Registry.<EntityType<FireWorekEntity>>register(BuiltInRegistries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(MODID, "firework_rocket").toString(),
            EntityType.Builder.<FireWorekEntity>of(FireWorekEntity::new, MobCategory.MISC).noLootTable().sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(MODID, "ore_launcher"))));

    public static final FireWorekItem REGISTERED_ITEM = jankyItemRegister();

    public static final DataComponentType<FireWorekRecipe.ItemsGotten> FIREWOREK_COMPONANT = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, ResourceLocation.fromNamespaceAndPath(MODID, "fireworeks_data"),
            DataComponentType.<FireWorekRecipe.ItemsGotten>builder().persistent(CODEC).build());

    @Override
    public void onInitialize() {
        DispenserBlock.registerBehavior(REGISTERED_ITEM, new FireWorekBehavor());
    }

    private static FireWorekItem jankyItemRegister(){
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(MODID, "ore_launcher"));
        var item = new FireWorekItem(new Item.Properties().setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }

    private static final class FireWorekBehavor extends DefaultDispenseItemBehavior {
        @Override
        public ItemStack execute(BlockSource blockSource, ItemStack itemStack) {
            if (itemStack.is(REGISTERED_ITEM)) {
                var data = itemStack.get(FIREWOREK_COMPONANT);
                if (data != null) {
                    Level level = blockSource.level();
                    Vec3 vec3 = blockSource.pos().getCenter();
                    Direction direction = blockSource.state().getValue(DispenserBlock.FACING);
                    level.addFreshEntity(new FireWorekEntity(level, vec3.x + (double)direction.getStepX() * 0.15, vec3.y + (double)direction.getStepY() * 0.15, vec3.z + (double)direction.getStepZ() * 0.15, itemStack));

                    itemStack.shrink(1);
                }
            }
            return itemStack;
        }

        @Override
        protected void playSound(BlockSource blockSource) {
            super.playSound(blockSource);
            blockSource.level().playSound(null, blockSource.pos().getX(), blockSource.pos().getY(), blockSource.pos().getY(), SoundEvents.RESIN_PLACE, SoundSource.BLOCKS, 10, 1);
        }
    }
}
