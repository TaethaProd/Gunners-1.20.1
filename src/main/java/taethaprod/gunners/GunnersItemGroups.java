package taethaprod.gunners;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public class GunnersItemGroups {
    public static final ItemGroup GUNNERS_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            Gunners.id("gunners"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(GunnersItems.GUNNER_SPELL_BOOK))
                    .displayName(net.minecraft.text.Text.translatable("itemGroup.gunners.gunners"))
                    .entries((ctx, entries) -> {
                        entries.add(GunnersItems.GUNNER_SPELL_BOOK);
                        entries.add(taethaprod.gunners.registry.GunnersGunItems.PISTOL);
                        entries.add(taethaprod.gunners.registry.GunnersGunItems.SHOTGUN);
                        entries.add(taethaprod.gunners.registry.GunnersGunItems.SNIPER);
                        entries.add(taethaprod.gunners.registry.GunnersGunItems.BALROG);
                    })
                    .build()
    );

    public static void register() {
        // static init above registers group
    }
}
