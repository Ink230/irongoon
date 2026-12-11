package lod.irongoon.services.randomizer;

import legend.core.GameEngine;
import legend.game.inventory.Equipment;
import legend.game.inventory.InventoryEntry;
import legend.game.inventory.Item;
import legend.game.inventory.ItemStack;
import legend.game.inventory.screens.ShopScreen;
import legend.game.types.Shop;
import lod.irongoon.config.IrongoonConfig;
import lod.irongoon.data.ShopContents;
import lod.irongoon.data.ShopDuplicates;
import lod.irongoon.data.ShopQuantityLogic;
import org.legendofdragoon.modloader.registries.RegistryId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.StreamSupport;

public class ShopContentsRandomizer {
    private static final ShopContentsRandomizer INSTANCE = new ShopContentsRandomizer();
    public static ShopContentsRandomizer getInstance() { return INSTANCE; }

    private final IrongoonConfig config = IrongoonConfig.getInstance();
    private final StatsRandomizer statRandomizer = StatsRandomizer.getInstance();

    private ShopContentsRandomizer() {}

    public List<ShopScreen.ShopEntry<InventoryEntry<?>>> maintainStock(final List<ShopScreen.ShopEntry<InventoryEntry<?>>> contents) {
        return new ArrayList<>(contents);
    }

    public List<ShopScreen.ShopEntry<InventoryEntry<?>>> randomizeItems(final Shop shop, final List<ShopScreen.ShopEntry<InventoryEntry<?>>> contents) {
        return this.randomize(shop, contents, ShopContents.RANDOMIZE_ITEMS);
    }

    public List<ShopScreen.ShopEntry<InventoryEntry<?>>> randomizeEquipment(final Shop shop, final List<ShopScreen.ShopEntry<InventoryEntry<?>>> contents) {
        return this.randomize(shop, contents, ShopContents.RANDOMIZE_EQUIPMENT);
    }

    public List<ShopScreen.ShopEntry<InventoryEntry<?>>> randomizeAll(final Shop shop, final List<ShopScreen.ShopEntry<InventoryEntry<?>>> contents) {
        return this.randomize(shop, contents, ShopContents.RANDOMIZE_ALL);
    }

    public List<ShopScreen.ShopEntry<InventoryEntry<?>>> randomizeAllMixed(final Shop shop, final List<ShopScreen.ShopEntry<InventoryEntry<?>>> contents) {
        return this.randomize(shop, contents, ShopContents.RANDOMIZE_ALL_MIXED);
    }

    public List<ShopScreen.ShopEntry<InventoryEntry<?>>> prepareContents(final Shop shop, final List<ShopScreen.ShopEntry<InventoryEntry<?>>> contents, final int shopQuantity) {
        final var shopHash = Math.abs(shop.getRegistryId().toString().hashCode());
        final var random = new Random(this.config.seed + shopHash);
        final boolean itemsOnly = !contents.isEmpty() && contents.stream().allMatch(entry -> isItem(entry.item));
        final boolean equipmentOnly = !contents.isEmpty() && contents.stream().allMatch(entry -> entry.item instanceof Equipment);
        final var preparedContents = new ArrayList<>(contents.stream().filter(entry -> this.isAllowed(entry.item)).toList());

        if (preparedContents.size() == shopQuantity || this.respectsStockType(itemsOnly, equipmentOnly)) return preparedContents;
        if (preparedContents.size() > shopQuantity) return new ArrayList<>(preparedContents.subList(0, shopQuantity));

        for (int i = preparedContents.size() + 1; i <= shopQuantity; i++) {
            final boolean generateItem = itemsOnly || !equipmentOnly && random.nextBoolean();
            final var entry = this.generateEntry(generateItem, shopHash, i, 0, preparedContents);
            if (entry != null) preparedContents.add(entry);
        }

        return preparedContents;
    }

    public List<ShopScreen.ShopEntry<InventoryEntry<?>>> processContents(final Shop shop, final List<ShopScreen.ShopEntry<InventoryEntry<?>>> stock, final List<ShopScreen.ShopEntry<InventoryEntry<?>>> contents) {
        final var result = new ArrayList<>(contents);
        final boolean itemsOnly = !stock.isEmpty() && stock.stream().allMatch(entry -> isItem(entry.item));
        final boolean equipmentOnly = !stock.isEmpty() && stock.stream().allMatch(entry -> entry.item instanceof Equipment);
        if (!this.respectsStockType(itemsOnly, equipmentOnly)) {
            final var shopHash = Math.abs(shop.getRegistryId().toString().hashCode());
            Collections.shuffle(result, new Random(this.config.seed + shopHash));
        }

        return result;
    }

    private List<ShopScreen.ShopEntry<InventoryEntry<?>>> randomize(final Shop shop, final List<ShopScreen.ShopEntry<InventoryEntry<?>>> contents, final ShopContents mode) {
        final var shopHash = shop.toString().hashCode();
        final var random = new Random(this.config.seed + shopHash);
        final List<ShopScreen.ShopEntry<InventoryEntry<?>>> result = new ArrayList<>();

        for (int i = 0; i < contents.size(); i++) {
            final var entry = contents.get(i);
            final boolean item = isItem(entry.item);
            final boolean equipment = entry.item instanceof Equipment;
            final boolean replace = switch (mode) {
                case RANDOMIZE_ITEMS -> item;
                case RANDOMIZE_EQUIPMENT -> equipment;
                case RANDOMIZE_ALL, RANDOMIZE_ALL_MIXED -> item || equipment;
                case STOCK -> false;
            };
            if (!replace) {
                result.add(entry);
                continue;
            }

            final var itemHash = entry.item.toString().hashCode();
            final boolean generateItem = mode == ShopContents.RANDOMIZE_ALL_MIXED ? random.nextBoolean() : item;
            final var replacement = this.generateEntry(generateItem, shopHash, i, itemHash, result);
            if (replacement != null) result.add(replacement);
        }

        return result;
    }

    private boolean isAllowed(final InventoryEntry<?> entry) {
        final var id = entry.getRegistryId().toString();
        if (this.config.shopContentsRecalled.contains(id)) return false;
        if (isItem(entry)) return this.config.shopContentsItemPool.isEmpty() || this.config.shopContentsItemPool.contains(id);
        if (entry instanceof Equipment) return this.config.shopContentsEquipmentPool.isEmpty() || this.config.shopContentsEquipmentPool.contains(id);
        return true;
    }

    private boolean respectsStockType(final boolean itemsOnly, final boolean equipmentOnly) {
        return this.config.shopQuantityLogic == ShopQuantityLogic.RESPECT_SHOP_CONTENTS
                && (itemsOnly && this.config.shopContents == ShopContents.RANDOMIZE_EQUIPMENT
                || equipmentOnly && this.config.shopContents == ShopContents.RANDOMIZE_ITEMS);
    }

    private ShopScreen.ShopEntry<InventoryEntry<?>> generateEntry(final boolean generateItem, final long shopHash, final int slotNumber, final long itemHash, final List<ShopScreen.ShopEntry<InventoryEntry<?>>> currentInventory) {
        final Iterable<RegistryId> registry = generateItem ? GameEngine.REGISTRIES.items : GameEngine.REGISTRIES.equipment;
        final List<String> configuredPool = generateItem ? this.config.shopContentsItemPool : this.config.shopContentsEquipmentPool;
        final var pool = StreamSupport.stream(registry.spliterator(), false)
                .filter(id -> !this.config.shopContentsRecalled.contains(id.toString()))
                .filter(id -> configuredPool.isEmpty() || configuredPool.contains(id.toString()))
                .filter(id -> this.config.shopDuplicates == ShopDuplicates.ANY || currentInventory.stream()
                        .noneMatch(entry -> (generateItem ? isItem(entry.item) : entry.item instanceof Equipment) && id.equals(entry.item.getRegistryId())))
                .toList();
        if (pool.isEmpty()) return null;

        final var uniqueModifier = shopHash + slotNumber + itemHash;
        final var id = pool.get(this.statRandomizer.calculateRandomNumberWithBounds(0, pool.size() - 1, uniqueModifier));
        final InventoryEntry<?> inventoryEntry = generateItem
                ? new ItemStack(GameEngine.REGISTRIES.items.getEntry(id).get())
                : GameEngine.REGISTRIES.equipment.getEntry(id).get();
        return new ShopScreen.ShopEntry<>(inventoryEntry, inventoryEntry.getBuyPrice());
    }

    private static boolean isItem(final InventoryEntry<?> entry) {
        return entry instanceof ItemStack || entry instanceof Item;
    }
}
