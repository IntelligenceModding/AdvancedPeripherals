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

/**
 * Just a rectangle
 */
public class RectangleObject extends RenderableObject {
    @FloatingNumberProperty(min = 0, lerp = true)
    public float sizeX = 0;
    private float sizeXLast;

    @FloatingNumberProperty(min = 0, lerp = true)
    public float sizeY = 0;
    private float sizeYLast;

    public RectangleObject(OverlayModule module) {
        super(module);
    }

    /**
     * constructor for the client side initialization
     *
     * @param player the target player
     */
    public RectangleObject(UUID player) {
        super(player);
    }

    public float getSizeX(float alpha) {
        return Mth.lerp(alpha, this.sizeXLast, this.sizeX);
    }

    public float getSizeY(float alpha) {
        return Mth.lerp(alpha, this.sizeYLast, this.sizeY);
    }

    @Override
    @NotNull
    public OverlayObjectType<RectangleObject> getType() {
        return APOverlayObjects.RECTANGLE.get();
    }

    @LuaFunction
    public final MethodResult getSizes() {
        return MethodResult.of(this.sizeX, this.sizeY);
    }

    @LuaFunction
    public final void setSizes(double x, double y) {
        this.sizeX = (float) Math.max(x, 0);
        this.sizeY = (float) Math.max(y, 0);
        this.markAndTryUpdate("sizeX", "sizeY");
    }

    @Override
    public void stepFields() {
        this.sizeXLast = this.sizeX;
        this.sizeYLast = this.sizeY;
        super.stepFields();
    }
}
