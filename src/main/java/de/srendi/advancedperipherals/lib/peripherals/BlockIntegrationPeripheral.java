package de.srendi.advancedperipherals.lib.peripherals;

import dan200.computercraft.api.peripheral.block.BlockPeripheral;
import dan200.computercraft.api.peripheral.block.BlockPeripheralTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public abstract class BlockIntegrationPeripheral<T extends Block> extends IntegrationPeripheral implements BlockPeripheral {

    protected final Level world;
    protected final BlockPos pos;

    protected BlockIntegrationPeripheral(Level world, BlockPos pos) {
        super();
        this.world = world;
        this.pos = pos;
    }

    public Block getBlock() {
        return world.getBlockState(pos).getBlock();
    }

    @Override
    @Nullable
    public BlockPeripheralTarget getTarget() {
        return BlockPeripheralTarget.of((ServerLevel) world, pos, null, null);
    }
}
