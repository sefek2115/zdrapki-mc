package pl.xmasbank.scratch;

import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import pl.xmasbank.scratch.game.Presets;
import pl.xmasbank.scratch.item.ScratchCardItem;

/** Rejestr przedmiotow-zdrapek (jeden item na preset) + zakladka w creative. */
public final class Cards {
    private Cards() {}

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    public static Item get(String presetId) { return ITEMS.get(presetId); }

    public static void register() {
        for (String id : Presets.allIds()) {
            Identifier rl = Identifier.fromNamespaceAndPath(ScratchMod.MOD_ID, id);
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, rl);
            Item item = new ScratchCardItem(new Item.Properties().setId(key).stacksTo(16), id);
            ITEMS.put(id, Registry.register(BuiltInRegistries.ITEM, key, item));
        }

        // Zakladka "Swiateczne Zdrapki" w creative - stad admin bierze karty.
        CreativeModeTab tab = FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + ScratchMod.MOD_ID))
            .icon(() -> new ItemStack(ITEMS.get("mines_exp_10")))
            .displayItems((params, out) -> ITEMS.values().forEach(out::accept))
            .build();
        ResourceKey<CreativeModeTab> tabKey = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(ScratchMod.MOD_ID, "zdrapki"));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, tabKey, tab);
    }
}
