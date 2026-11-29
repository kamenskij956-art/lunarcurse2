package dev.lunarcurse;

import dev.lunarcurse.item.*;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public class ModItems {
    // resources / components
    public static final Item RAW_SILVER = reg("raw_silver", new Item(new Item.Settings()));
    public static final Item SILVER_INGOT = reg("silver_ingot", new Item(new Item.Settings()));
    public static final Item HOLY_WATER_BOTTLE = reg("holy_water_bottle", new Item(new Item.Settings().maxCount(16)));
    public static final Item INCENSE = reg("incense", new IncenseItem(new Item.Settings()));
    public static final Item CROSS_FRAGMENT = reg("cross_fragment", new Item(new Item.Settings()));
    public static final Item ALPHA_FANG = reg("alpha_fang", new Item(new Item.Settings().maxCount(16)));
    // block items
    public static final Item SALT = reg("salt", new BlockItem(ModBlocks.SALT, new Item.Settings()));
    public static final Item ALTAR = reg("altar", new BlockItem(ModBlocks.ALTAR, new Item.Settings()));
    public static final Item SILVER_ORE = reg("silver_ore", new BlockItem(ModBlocks.SILVER_ORE, new Item.Settings()));
    public static final Item DEEPSLATE_SILVER_ORE = reg("deepslate_silver_ore", new BlockItem(ModBlocks.DEEPSLATE_SILVER_ORE, new Item.Settings()));
    public static final Item HUNTERS_TABLE = reg("hunters_table", new BlockItem(ModBlocks.HUNTERS_TABLE, new Item.Settings()));
    public static final Item WEREWOLF_TRAP = reg("werewolf_trap", new BlockItem(ModBlocks.WEREWOLF_TRAP, new Item.Settings()));
    // holy items
    public static final Item HOLY_CROSS = reg("holy_cross", new HolyCrossItem(new Item.Settings().maxDamage(64)));
    public static final Item HOLY_WATER = reg("holy_water", new HolyWaterItem(new Item.Settings().maxCount(16)));
    public static final Item ANTIDOTE = reg("antidote", new AntidoteItem(new Item.Settings().maxCount(16)));
    public static final Item SILVER_ARROW = reg("silver_arrow", new ArrowItem(new Item.Settings()));
    public static final Item HUNTER_GUIDE = reg("hunter_guide", new HunterGuideItem(new Item.Settings().maxCount(1)
            .component(DataComponentTypes.WRITTEN_BOOK_CONTENT, HunterGuideItem.content())));
    // silver tools
    public static final Item SILVER_SWORD = reg("silver_sword", new SwordItem(ModToolMaterial.SILVER,
            new Item.Settings().attributeModifiers(SwordItem.createAttributeModifiers(ModToolMaterial.SILVER, 3, -2.4f))));
    public static final Item SILVER_PICKAXE = reg("silver_pickaxe", new PickaxeItem(ModToolMaterial.SILVER,
            new Item.Settings().attributeModifiers(PickaxeItem.createAttributeModifiers(ModToolMaterial.SILVER, 1.0f, -2.8f))));
    public static final Item SILVER_AXE = reg("silver_axe", new AxeItem(ModToolMaterial.SILVER,
            new Item.Settings().attributeModifiers(AxeItem.createAttributeModifiers(ModToolMaterial.SILVER, 5.0f, -3.0f))));
    public static final Item SILVER_SHOVEL = reg("silver_shovel", new ShovelItem(ModToolMaterial.SILVER,
            new Item.Settings().attributeModifiers(ShovelItem.createAttributeModifiers(ModToolMaterial.SILVER, 1.5f, -3.0f))));
    public static final Item SILVER_HOE = reg("silver_hoe", new HoeItem(ModToolMaterial.SILVER,
            new Item.Settings().attributeModifiers(HoeItem.createAttributeModifiers(ModToolMaterial.SILVER, -2.0f, -1.0f))));
    // silver armor
    public static final Item SILVER_HELMET = reg("silver_helmet", new ArmorItem(ModArmorMaterials.SILVER, ArmorItem.Type.HELMET,
            new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(14))));
    public static final Item SILVER_CHESTPLATE = reg("silver_chestplate", new ArmorItem(ModArmorMaterials.SILVER, ArmorItem.Type.CHESTPLATE,
            new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(14))));
    public static final Item SILVER_LEGGINGS = reg("silver_leggings", new ArmorItem(ModArmorMaterials.SILVER, ArmorItem.Type.LEGGINGS,
            new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(14))));
    public static final Item SILVER_BOOTS = reg("silver_boots", new ArmorItem(ModArmorMaterials.SILVER, ArmorItem.Type.BOOTS,
            new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(14))));
    // spawn eggs
    public static final Item WEREWOLF_SPAWN_EGG = reg("werewolf_spawn_egg", new SpawnEggItem(ModEntities.WEREWOLF, 0x5A4632, 0xA02020, new Item.Settings()));
    public static final Item WEREWOLF_PUP_SPAWN_EGG = reg("werewolf_pup_spawn_egg", new SpawnEggItem(ModEntities.WEREWOLF_PUP, 0x7A5C40, 0xE0B040, new Item.Settings()));
    public static final Item WEREWOLF_WHITE_SPAWN_EGG = reg("werewolf_white_spawn_egg", new SpawnEggItem(ModEntities.WHITE_WEREWOLF, 0xE2E6F0, 0x5AAAFF, new Item.Settings()));
    public static final Item WEREWOLF_ALPHA_SPAWN_EGG = reg("werewolf_alpha_spawn_egg", new SpawnEggItem(ModEntities.ALPHA_WEREWOLF, 0x302A30, 0xFF2A1E, new Item.Settings()));

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, LunarCurse.id("main"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(HOLY_CROSS))
                    .displayName(Text.translatable("itemGroup.lunarcurse"))
                    .entries((ctx, e) -> {
                        e.add(HUNTER_GUIDE);
                        e.add(ALTAR); e.add(HUNTERS_TABLE); e.add(SALT); e.add(WEREWOLF_TRAP);
                        e.add(SILVER_ORE); e.add(DEEPSLATE_SILVER_ORE); e.add(RAW_SILVER); e.add(SILVER_INGOT);
                        e.add(HOLY_WATER_BOTTLE); e.add(INCENSE); e.add(CROSS_FRAGMENT); e.add(ALPHA_FANG);
                        e.add(HOLY_CROSS); e.add(HOLY_WATER); e.add(ANTIDOTE); e.add(SILVER_ARROW);
                        e.add(SILVER_SWORD); e.add(SILVER_PICKAXE); e.add(SILVER_AXE); e.add(SILVER_SHOVEL); e.add(SILVER_HOE);
                        e.add(SILVER_HELMET); e.add(SILVER_CHESTPLATE); e.add(SILVER_LEGGINGS); e.add(SILVER_BOOTS);
                        e.add(WEREWOLF_SPAWN_EGG); e.add(WEREWOLF_PUP_SPAWN_EGG); e.add(WEREWOLF_WHITE_SPAWN_EGG); e.add(WEREWOLF_ALPHA_SPAWN_EGG);
                    }).build());

    private static Item reg(String name, Item item) { return Registry.register(Registries.ITEM, LunarCurse.id(name), item); }
    public static void init() {}
}
