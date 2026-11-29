package dev.lunarcurse;

import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

import java.util.function.Supplier;

public enum ModToolMaterial implements ToolMaterial {
    SILVER(BlockTags.INCORRECT_FOR_IRON_TOOL, 450, 6.0f, 2.0f, 20, () -> Ingredient.ofItems(ModItems.SILVER_INGOT));

    private final TagKey<Block> inverseTag;
    private final int durability;
    private final float speed;
    private final float damage;
    private final int enchantability;
    private final Supplier<Ingredient> repair;

    ModToolMaterial(TagKey<Block> inverseTag, int durability, float speed, float damage, int enchantability, Supplier<Ingredient> repair) {
        this.inverseTag = inverseTag; this.durability = durability; this.speed = speed;
        this.damage = damage; this.enchantability = enchantability; this.repair = repair;
    }

    @Override public int getDurability() { return durability; }
    @Override public float getMiningSpeedMultiplier() { return speed; }
    @Override public float getAttackDamage() { return damage; }
    @Override public TagKey<Block> getInverseTag() { return inverseTag; }
    @Override public int getEnchantability() { return enchantability; }
    @Override public Ingredient getRepairIngredient() { return repair.get(); }
}
