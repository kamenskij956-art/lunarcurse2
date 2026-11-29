package dev.lunarcurse;

import dev.lunarcurse.block.SaltLineBlock;
import dev.lunarcurse.block.WerewolfTrapBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.math.intprovider.UniformIntProvider;

public class ModBlocks {
    public static final Block ALTAR = reg("altar", new Block(AbstractBlock.Settings.create()
            .mapColor(MapColor.STONE_GRAY).strength(3.5f).sounds(BlockSoundGroup.STONE)));
    /** Thin salt line (carpet-like). Werewolves and transformed players cannot cross it. */
    public static final Block SALT = reg("salt", new SaltLineBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.WHITE).strength(0.1f).sounds(BlockSoundGroup.SAND).noCollision()));
    public static final Block SILVER_ORE = reg("silver_ore", new ExperienceDroppingBlock(UniformIntProvider.create(0, 2),
            AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresTool().strength(3.0f, 3.0f)));
    public static final Block DEEPSLATE_SILVER_ORE = reg("deepslate_silver_ore", new ExperienceDroppingBlock(UniformIntProvider.create(0, 2),
            AbstractBlock.Settings.create().mapColor(MapColor.DEEPSLATE_GRAY).instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresTool().strength(4.5f, 3.0f).sounds(BlockSoundGroup.DEEPSLATE)));
    public static final Block HUNTERS_TABLE = reg("hunters_table", new Block(AbstractBlock.Settings.create()
            .mapColor(MapColor.OAK_TAN).strength(2.5f).sounds(BlockSoundGroup.WOOD)));
    public static final Block WEREWOLF_TRAP = reg("werewolf_trap", new WerewolfTrapBlock(AbstractBlock.Settings.create()
            .mapColor(MapColor.IRON_GRAY).strength(0.5f).sounds(BlockSoundGroup.METAL).noCollision()));

    private static Block reg(String name, Block b) { return Registry.register(Registries.BLOCK, LunarCurse.id(name), b); }
    public static void init() {}
}
