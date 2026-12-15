package org.polyfrost.polydium.mixin.client.fix;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MovingPistonBlock.class)
public abstract class MixinMovingPistonFullBlock extends BaseEntityBlock {
    private MixinMovingPistonFullBlock(Properties properties) {
        super(properties);
    }

    // public: isCollisionShapeFullBlock is public on 1.20.4 (protected from 1.21.x; widening is fine)
    @Override
    public boolean isCollisionShapeFullBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return false;
    }
}
