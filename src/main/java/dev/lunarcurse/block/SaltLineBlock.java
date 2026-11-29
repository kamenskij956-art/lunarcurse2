package dev.lunarcurse.block;

import com.mojang.serialization.MapCodec;
import dev.lunarcurse.ModEffects;
import dev.lunarcurse.entity.WerewolfEntity;
import net.minecraft.block.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

/** Thin line on the ground. Only werewolves / transformed players collide with it (as a 2-block-high invisible ward). */
public class SaltLineBlock extends Block {
    public static final MapCodec<SaltLineBlock> CODEC = createCodec(SaltLineBlock::new);
    private static final VoxelShape OUTLINE = Block.createCuboidShape(0, 0, 0, 16, 1, 16);
    private static final VoxelShape WARD = VoxelShapes.cuboid(0, 0, 0, 1, 2, 1);

    public SaltLineBlock(Settings settings) { super(settings); }

    @Override
    protected MapCodec<? extends Block> getCodec() { return CODEC; }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) { return OUTLINE; }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        if (context instanceof EntityShapeContext esc && esc.getEntity() instanceof LivingEntity le
                && (le instanceof WerewolfEntity || le.hasStatusEffect(ModEffects.WEREWOLF_FORM))) {
            return WARD;
        }
        return VoxelShapes.empty();
    }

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
}
