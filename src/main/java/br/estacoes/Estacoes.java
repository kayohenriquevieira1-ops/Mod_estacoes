package br.estacoes;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class Estacoes implements ModInitializer {
    public static final String ID = "estacoes";

    public static final EntityType<RelojoeiroEntity> RELOJOEIRO = Registry.register(
            Registries.ENTITY_TYPE, Identifier.of(ID, "relojoeiro_oco"),
            EntityType.Builder.create(RelojoeiroEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.95f).build("relojoeiro_oco"));

    public static final Item PRIMAVERA = item("semente_primavera", new Item(new Item.Settings().rarity(Rarity.RARE)));
    public static final Item VERAO = item("semente_verao", new Item(new Item.Settings().rarity(Rarity.RARE)));
    public static final Item OUTONO = item("semente_outono", new Item(new Item.Settings().rarity(Rarity.RARE)));
    public static final Item INVERNO = item("semente_inverno", new Item(new Item.Settings().rarity(Rarity.RARE)));
    public static final Item CAJADO = item("cajado_das_estacoes",
            new CajadoItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)));
    public static final Item OVO = item("ovo_relojoeiro",
            new SpawnEggItem(RELOJOEIRO, 0x2b2118, 0xd4a94a, new Item.Settings()));

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(ID, name), item);
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(RELOJOEIRO, RelojoeiroEntity.createAttributes());
        Registry.register(Registries.ITEM_GROUP, Identifier.of(ID, "grupo"), FabricItemGroup.builder()
                .icon(() -> new ItemStack(CAJADO))
                .displayName(Text.translatable("itemGroup.estacoes"))
                .entries((context, entries) -> {
                    entries.add(PRIMAVERA);
                    entries.add(VERAO);
                    entries.add(OUTONO);
                    entries.add(INVERNO);
                    entries.add(CAJADO);
                    entries.add(OVO);
                })
                .build());
    }
}
