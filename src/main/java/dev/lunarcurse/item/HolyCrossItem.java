package dev.lunarcurse.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class HolyCrossItem extends Item {
    public HolyCrossItem(Settings settings) { super(settings); }
    @Override public boolean hasGlint(ItemStack stack) { return true; }
}
