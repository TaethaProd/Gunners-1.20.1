package taethaprod.gunners;

import net.minecraft.util.Identifier;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.spell_engine.api.item.trinket.SpellBookItem;
import net.spell_engine.api.item.trinket.SpellBooks;
import net.spell_engine.api.spell.SpellContainer;
import net.spell_engine.internals.SpellRegistry;
import taethaprod.gunners.registry.GunnersGunItems;
import taethaprod.gunners.item.AnchorItem;

import java.util.List;

public class GunnersItems {
    public static final Identifier GUNNER_POOL_ID = Gunners.id("gunner");
    public static final SpellBookItem GUNNER_SPELL_BOOK = SpellBooks.create(GUNNER_POOL_ID, SpellContainer.ContentType.MAGIC);
    public static Item ANCHOR;

    public static void register() {
        GunnersGunItems.register();
        ANCHOR = Registry.register(Registries.ITEM, Gunners.id("anchor"), new AnchorItem(new Item.Settings().maxCount(1)));
        SpellBooks.register(GUNNER_SPELL_BOOK);
        // Ensure the book container points at our pool with capacity but no pre-learned spells
        SpellRegistry.book_containers.put(
                SpellBooks.itemIdFor(GUNNER_POOL_ID),
                new SpellContainer(
                        SpellContainer.ContentType.MAGIC,
                        false,
                        GUNNER_POOL_ID.toString(),
                        4,
                        List.of()
                )
        );
        Gunners.LOGGER.info("Registering items for {}", Gunners.MOD_ID);
    }
}
