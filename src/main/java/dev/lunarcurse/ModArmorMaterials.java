package dev.lunarcurse;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;

import java.util.EnumMap;
import java.util.List;

public class ModArmorMaterials {
    public static final RegistryEntry<ArmorMaterial> SILVER = register();

    private static RegistryEntry<ArmorMaterial> register() {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.HELMET, 2);
        defense.put(ArmorItem.Type.CHESTPLATE, 6);
        defense.put(ArmorItem.Type.LEGGINGS, 5);
        defense.put(ArmorItem.Type.BOOTS, 2);
        defense.put(ArmorItem.Type.BODY, 5);
        List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(LunarCurse.id("silver")));
        ArmorMaterial m = new ArmorMaterial(defense, 20, SoundEvents.ITEM_ARMOR_EQUIP_IRON,
                () -> Ingredient.ofItems(ModItems.SILVER_INGOT), layers, 0.5f, 0.0f);
        return Registry.registerReference(Registries.ARMOR_MATERIAL, LunarCurse.id("silver"), m);
    }
    public static void init() {}
}
