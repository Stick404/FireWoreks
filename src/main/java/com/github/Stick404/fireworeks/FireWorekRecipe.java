package com.github.Stick404.fireworeks;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.github.Stick404.fireworeks.Fireworeks.REGISTERED_ITEM;

public class FireWorekRecipe extends CustomRecipe {
    public FireWorekRecipe(CraftingBookCategory craftingBookCategory) {
        super(craftingBookCategory);
    }

    @Override
    public boolean matches(CraftingInput recipeInput, Level level) {
        return getOrCheck(recipeInput).isPresent();
    }

    @Override
    public ItemStack assemble(CraftingInput recipeInput, HolderLookup.Provider provider) {
        Optional<ItemsGotten> itemsCheck = getOrCheck(recipeInput);
        if (itemsCheck.isEmpty()) return Items.AIR.getDefaultInstance(); // Should *never* happen. But this game is fucky sometimes
        ItemsGotten items = itemsCheck.get();
        ItemStack item = new ItemStack(REGISTERED_ITEM);
        item.set(Fireworeks.FIREWOREK_COMPONANT, items);
        return item;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return Fireworeks.FIREWOREK_ROCKET_CRAFT;
    }

    public record ItemsGotten(int clumpCount, ItemStack firework, List<ResourceLocation> ores){} //the Strings are ResourceLocations

    private Optional<ItemsGotten> getOrCheck(CraftingInput recipeInput){
        int clumpCount = 0;
        ItemStack firework = null;
        ArrayList<ResourceLocation> ores = new ArrayList<>();

        if (recipeInput.isEmpty() || recipeInput.size() < 3) return Optional.empty();
        for (var item : recipeInput.items()){
            if (item.isEmpty()) continue;
            if (item.getTags().noneMatch(a -> a == ConventionalItemTags.ORES)) {
                // Is not an ore, get scrupulous
                if (firework == null && item.is(Items.FIREWORK_ROCKET)) {
                    firework = item.copy();
                    continue;
                } else if (item.is(Items.RESIN_CLUMP)) {
                    clumpCount += 1;
                    continue;
                } else {
                    return Optional.empty();
                }
            }
            item.getItemHolder().unwrapKey().ifPresent(a -> {
                ores.add(a.location());
            });

        }
        if (clumpCount == 0 || firework == null || ores.isEmpty()) return Optional.empty();
        return Optional.of(new ItemsGotten(clumpCount, firework, ores));
    }

}
