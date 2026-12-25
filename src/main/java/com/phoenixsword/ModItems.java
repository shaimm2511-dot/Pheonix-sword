package com.phoenixsword;

import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Items;
import net.minecraft.item.Rarity;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PhoenixSwordMod.MOD_ID);

    public static final IItemTier PHOENIX_TIER = new IItemTier() {
        @Override
        public int getUses() {
            return 2500;
        }

        @Override
        public float getSpeed() {
            return 9.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 0.0F;
        }

        @Override
        public int getLevel() {
            return 4;
        }

        @Override
        public int getEnchantmentValue() {
            return 22;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.NETHERITE_INGOT);
        }
    };

    // Base player damage (1) + tier bonus (0) + sword bonus (11) = 12 total damage per hit
    public static final RegistryObject<Item> PHOENIX_SWORD = ITEMS.register("phoenix_sword",
            () -> new PhoenixSwordItem(PHOENIX_TIER, 11, -2.4F,
                    new Item.Properties()
                            .tab(ItemGroup.TAB_COMBAT)
                            .durability(2500)
                            .fireResistant()
                            .rarity(Rarity.EPIC)));
}
