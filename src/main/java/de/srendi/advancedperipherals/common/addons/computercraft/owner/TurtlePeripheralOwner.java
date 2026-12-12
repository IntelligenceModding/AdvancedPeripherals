package de.srendi.advancedperipherals.common.addons.computercraft.owner;

import com.mojang.authlib.GameProfile;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.turtle.ITurtleAccess;
import dan200.computercraft.api.turtle.TurtleSide;
import dan200.computercraft.shared.util.InventoryUtil;
import dan200.computercraft.shared.util.WorldUtil;
import de.srendi.advancedperipherals.common.setup.APDataComponents;
import de.srendi.advancedperipherals.common.util.fakeplayer.APFakePlayer;
import de.srendi.advancedperipherals.common.util.fakeplayer.TurtleFakePlayerProvider;
import de.srendi.advancedperipherals.lib.peripherals.AbstractDataStorage;
import de.srendi.advancedperipherals.lib.peripherals.IBasePeripheral;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

public class TurtlePeripheralOwner extends BasePeripheralOwner {
    private static final EntityTypeTest<Entity, Entity> ALL_ENTITY_TYPES = new EntityTypeTest<>() {
        @Override
        public Entity tryCast(Entity entity) {
            return entity;
        }

        @Override
        public Class<? extends Entity> getBaseClass() {
            return Entity.class;
        }
    };

    private final ITurtleAccess turtle;
    private final TurtleSide side;

    private final AbstractDataStorage dataStorage = new AbstractDataStorage.DelayedUpdateDataStorage(new AbstractDataStorage() {
        @Override
        protected DataComponentPatch getPatch() {
            return turtle.getUpgradeData(side);
        }

        @Override
        protected void setPatch(DataComponentPatch patch) {
            turtle.setUpgradeData(side, patch);
        }
    });

    public TurtlePeripheralOwner(ITurtleAccess turtle, TurtleSide side) {
        super();
        this.turtle = turtle;
        this.side = side;
    }

    @NotNull
    public ITurtleAccess getTurtleAccess() {
        return this.turtle;
    }

    @Override
    @NotNull
    public Level getLevel() {
        return turtle.getLevel();
    }

    @Override
    @NotNull
    public BlockPos getPos() {
        return turtle.getPosition();
    }

    @Override
    @NotNull
    public Direction getFacing() {
        return turtle.getDirection();
    }

    @Override
    @NotNull
    public FrontAndTop getFrontAndTop() {
        return FrontAndTop.fromFrontAndTop(getFacing(), Direction.UP);
    }

    @Override
    @Nullable
    public Entity getHoldingEntity() {
        return null;
    }

    @Override
    @Nullable
    public Player getOwner() {
        GameProfile owningPlayer = turtle.getOwningPlayer();
        if (owningPlayer == null) {
            return null;
        }
        return this.getLevel().getServer().getPlayerList().getPlayer(owningPlayer.getId());
    }

    @Override
    public AbstractDataStorage getDataStorage() {
        return this.dataStorage;
    }

    public UUID getChunkLoadUUID() {
        try (AbstractDataStorage.ReadView storage = this.getDataStorage().allocRead()) {
            UUID id = storage.getPatched().get(APDataComponents.CHUNKY_ID.get());
            if (id != null) {
                return id;
            }
            id = UUID.randomUUID();
            try (AbstractDataStorage.WriteView writeable = storage.upgradeToWrite()) {
                PatchedDataComponentMap patch = writeable.getPatched();
                UUID id2 = patch.get(APDataComponents.CHUNKY_ID.get());
                if (id2 != null) {
                    return id2;
                }
                patch.set(APDataComponents.CHUNKY_ID.get(), id);
                writeable.setPatch(patch.asPatch());
            }
            return id;
        }
    }

    @Override
    public <T> T withPlayer(APFakePlayer.Action<T> function) throws LuaException {
        return TurtleFakePlayerProvider.withPlayer(turtle, function);
    }

    @Override
    public ItemStack getToolInMainHand() {
        return turtle.getInventory().getItem(turtle.getSelectedSlot());
    }

    @Override
    public ItemStack storeItem(ItemStack stored) {
        return InventoryUtil.storeItemsIntoSlot(turtle.getInventory(), stored, turtle.getSelectedSlot());
    }

    @Override
    public void destroyUpgrade() {
        turtle.setUpgrade(side, null);
    }

    @Override
    public boolean isMovementPossible(@NotNull Level level, @NotNull BlockPos pos) {
        try {
            return this.withPlayer(player -> {
                if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)) {
                    return false;
                }
                if (level.getServer().isUnderSpawnProtection((ServerLevel) level, pos, player)) {
                    return false;
                }
                BlockState state = level.getBlockState(pos);
                if (!WorldUtil.isEmptyBlock(state) && !state.canBeReplaced()) {
                    return false;
                }
                Level oldLevel = this.getLevel();
                BlockPos oldPos = this.getPos();
                VoxelShape turtleShape = oldLevel
                    .getBlockState(oldPos)
                    .getCollisionShape(oldLevel, oldPos)
                    .move(pos.getX(), pos.getY(), pos.getZ());
                if (!level.isUnobstructed(null, turtleShape) && !canPushEntities(level, turtleShape.bounds())) {
                    return false;
                }
                return true;
            });
        } catch (LuaException e) {
            throw new RuntimeException(e); // never
        }
    }

    private boolean canPushEntities(Level level, AABB bounds) {
        if (!dan200.computercraft.shared.config.Config.turtlesCanPush) {
            return false;
        }

        List<Entity> entities = new ArrayList<>(1);
        level.getEntities(
            ALL_ENTITY_TYPES,
            bounds,
            e -> e.isAlive() && !e.isSpectator() && e.blocksBuilding && e.getPistonPushReaction() == PushReaction.IGNORE,
            entities,
            1
        );
        return entities.isEmpty();
    }

    @Override
    public boolean move(@NotNull Level level, @NotNull BlockPos pos) {
        return turtle.teleportTo(level, pos);
    }

    @NotNull
    public ITurtleAccess getTurtle() {
        return turtle;
    }

    @NotNull
    public TurtleSide getSide() {
        return side;
    }

    public TurtlePeripheralOwner attachFuel(int maxFuelConsumptionLevel) {
        attachAbility(PeripheralOwnerAbility.FUEL, new TurtleFuelAbility(this, maxFuelConsumptionLevel));
        return this;
    }

    @Override
    @Nullable
    public <T extends IPeripheral> T getConnectedPeripheral(Class<T> type) {
        for (TurtleSide side : TurtleSide.values()) {
            IPeripheral peripheral = turtle.getPeripheral(side);
            if (peripheral == null || !type.isInstance(peripheral)) {
                continue;
            }
            if (peripheral instanceof IBasePeripheral basePeripheral && !basePeripheral.isEnabled()) {
                continue;
            }
            return (T) peripheral;
        }
        return null;
    }
}
