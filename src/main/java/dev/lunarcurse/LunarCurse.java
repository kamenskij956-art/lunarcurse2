package dev.lunarcurse;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public class LunarCurse implements ModInitializer {
    public static final String MOD_ID = "lunarcurse";
    /** Command-tag (stored in entity NBT). On villagers AND players = permanently cursed until cured. */
    public static final String INFECTED_TAG = "lunar_curse:infected";
    /** Player is currently in werewolf form (night only). */
    public static final String FORM_TAG = "lunar_curse:form";

    public static Identifier id(String path) { return Identifier.of(MOD_ID, path); }

    @Override
    public void onInitialize() {
        ModBlocks.init();
        ModEntities.init();
        ModEffects.init();
        ModArmorMaterials.init();
        ModItems.init();
        ModVillagers.init();
        ModTrades.init();
        ModWorldgen.init();
        LunarEvents.init();
        ModCommands.init();
    }
}
