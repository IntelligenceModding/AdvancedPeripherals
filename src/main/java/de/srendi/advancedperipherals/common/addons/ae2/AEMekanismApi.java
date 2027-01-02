package de.srendi.advancedperipherals.common.addons.ae2;

import appeng.api.networking.crafting.ICraftingService;
import appeng.api.stacks.AEKey;
import appeng.api.storage.MEStorage;
import de.srendi.advancedperipherals.common.util.LuaConverter;
import de.srendi.advancedperipherals.common.util.Pair;
import de.srendi.advancedperipherals.common.util.inventory.ChemicalFilter;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import me.ramidzkh.mekae2.ae2.MekanismKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class AEMekanismApi {
    @NotNull
    public static Pair<Long, MekanismKey> findAEChemicalFromFilter(MEStorage monitor, @Nullable ICraftingService crafting, ChemicalFilter filter) {
        for (Object2LongMap.Entry<AEKey> entry : monitor.getAvailableStacks()) {
            if (filter.testAE(entry.getKey())) {
                return Pair.of(entry.getLongValue(), (MekanismKey) entry.getKey());
            }
        }

        if (crafting != null) {
            for (AEKey key : crafting.getCraftables(filter::testAE)) {
                return Pair.of(0L, (MekanismKey) key);
            }
        }

        return Pair.of(0L, null);
    }

    @NotNull
    public static List<Pair<Long, MekanismKey>> findAEChemicalsFromFilter(MEStorage monitor, ChemicalFilter filter) {
        List<Pair<Long, MekanismKey>> chemicals = new ArrayList<>();
        for (Object2LongMap.Entry<AEKey> entry : monitor.getAvailableStacks()) {
            if (filter.testAE(entry.getKey())) {
                chemicals.add(Pair.of(entry.getLongValue(), (MekanismKey) entry.getKey()));
            }
        }
        return chemicals;
    }

    public static Map<String, Object> parseChemStack(Pair<Long, MekanismKey> stack, @Nullable ICraftingService craftingService) {
        Map<String, Object> properties = LuaConverter.chemicalStackToLua(stack.right().getStack(), stack.left());
        if (properties == null) {
            return null;
        }
        properties.put("isCraftable", AEApi.isCraftable(craftingService, stack.right()));
        return properties;
    }
}
