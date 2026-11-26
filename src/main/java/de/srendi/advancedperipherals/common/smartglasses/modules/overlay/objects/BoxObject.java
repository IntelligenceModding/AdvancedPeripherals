package de.srendi.advancedperipherals.common.smartglasses.modules.overlay.objects;

import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.lua.MethodResult;
import de.srendi.advancedperipherals.common.setup.APOverlayObjects;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.OverlayModule;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.OverlayObjectType;
import de.srendi.advancedperipherals.common.smartglasses.modules.overlay.propertytypes.FloatingNumberProperty;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class BoxObject extends ThreeDimensionalObject {
    @FloatingNumberProperty(lerp = true)
    public float sizeX = 1;
    private float sizeXLast;

    @FloatingNumberProperty(lerp = true)
    public float sizeY = 1;
    private float sizeYLast;

    @FloatingNumberProperty(lerp = true)
    public float sizeZ = 1;
    private float sizeZLast;

    public BoxObject(OverlayModule module) {
        super(module);
    }

    public BoxObject(UUID player) {
        super(player);
    }

    public float getSizeX(float alpha) {
        return Mth.lerp(alpha, this.sizeXLast, this.sizeX);
    }

    public float getSizeY(float alpha) {
        return Mth.lerp(alpha, this.sizeYLast, this.sizeY);
    }

    public float getSizeZ(float alpha) {
        return Mth.lerp(alpha, this.sizeZLast, this.sizeZ);
    }

    @Override
    @NotNull
    public OverlayObjectType<?> getType() {
        return APOverlayObjects.BOX.get();
    }

    @LuaFunction
    public final MethodResult getSizes() {
        return MethodResult.of(this.sizeX, this.sizeY, this.sizeZ);
    }

    @LuaFunction
    public final void setSizes(double x, double y, double z) {
        this.sizeX = (float) Math.max(x, 0);
        this.sizeY = (float) Math.max(y, 0);
        this.sizeZ = (float) Math.max(z, 0);
        this.markAndTryUpdate("sizeX", "sizeY", "sizeZ");
    }

    @Override
    public void stepFields() {
        this.sizeXLast = this.sizeX;
        this.sizeYLast = this.sizeY;
        this.sizeZLast = this.sizeZ;
        super.stepFields();
    }
}
