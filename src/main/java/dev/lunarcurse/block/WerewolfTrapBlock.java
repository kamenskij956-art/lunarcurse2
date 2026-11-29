package dev.lunarcurse.block;

import com.mojang.serialization.MapCodec;
import dev.lunarcurse.ModEffects;
import dev.lunarcurse.entity.WerewolfEntity;
import net.minecraft.block.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** Silver trap: roots a werewolf in place, hurts it, and is used up. */
public class WerewolfTrapBlock extends Block {
    public static final MapCodec<WerewolfTrapBlock> CODEC = createCodec(WerewolfTrapBlock::new);
    private static final VoxelShape OUTLINE = Block.createCuboidShape(1, 0, 1, 15, 1, 15);

    public WerewolfTrapBlock(Settings settings) { super(settings); }

    @Override
    protected MapCodec<? extends Block> getCodec() { return CODEC; }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { return OUTLINE; }

    @Override
    protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
        BlockPos below = pos.down();
        return world.getBlockState(below).isSideSolidFullSquare(world, below, Direction.UP);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                   WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        return !state.canPlaceAt(world, pos) ? Blocks.AIR.getDefaultState() : state;
    }

    @Override
    protected void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity) {
        if (!(world instanceof ServerWorld sw)) return;
        if (!(entity instanceof LivingEntity le)) return;
        if (!(le instanceof WerewolfEntity) && !le.hasStatusEffect(ModEffects.WEREWOLF_FORM)) return;
        le.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 6));
        le.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 1));
        le.damage(world.getDamageSources().magic(), 8.0f);
        sw.spawnParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, 20, 0.3, 0.2, 0.3, 0.2);
        world.playSound(null, pos, SoundEvents.BLOCK_CHAIN_BREAK, SoundCategory.BLOCKS, 1f, 0.8f);
        world.breakBlock(pos, false);
    }
}
