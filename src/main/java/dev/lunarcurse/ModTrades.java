package dev.lunarcurse;

import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradedItem;

import java.util.Optional;

public class ModTrades {
    public static void init() {
        // ---- Priest ----
        TradeOfferHelper.registerVillagerOffers(ModVillagers.PRIEST, 1, f -> {
            f.add((e, r) -> new TradeOffer(new TradedItem(Items.EMERALD, 3),
                    new ItemStack(ModItems.SILVER_INGOT, r.nextBetween(2, 4)), 12, 2, 0.05f));
            f.add((e, r) -> new TradeOffer(new TradedItem(Items.EMERALD, 5),
                    new ItemStack(ModItems.HOLY_WATER_BOTTLE, r.nextBetween(1, 2)), 8, 2, 0.05f));
        });
        TradeOfferHelper.registerVillagerOffers(ModVillagers.PRIEST, 2, f -> {
            f.add((e, r) -> new TradeOffer(new TradedItem(Items.EMERALD, 6), new ItemStack(ModItems.INCENSE, 1), 8, 5, 0.05f));
            f.add((e, r) -> new TradeOffer(new TradedItem(Items.EMERALD, 4), new ItemStack(ModItems.SALT, 4), 8, 5, 0.05f));
        });
        TradeOfferHelper.registerVillagerOffers(ModVillagers.PRIEST, 3, f -> {
            f.add((e, r) -> new TradeOffer(new TradedItem(Items.EMERALD, 10), Optional.of(new TradedItem(Items.EMERALD_BLOCK, 1)),
                    new ItemStack(ModItems.CROSS_FRAGMENT, 1), 4, 10, 0.05f));
            f.add((e, r) -> new TradeOffer(new TradedItem(ModItems.SILVER_SWORD, 1), new ItemStack(Items.EMERALD, 24), 3, 15, 0.05f));
        });
        // ---- Werewolf hunter ----
        TradeOfferHelper.registerVillagerOffers(ModVillagers.HUNTER, 1, f -> {
            f.add((e, r) -> new TradeOffer(new TradedItem(Items.EMERALD, 3), new ItemStack(ModItems.SILVER_ARROW, 8), 12, 2, 0.05f));
            f.add((e, r) -> new TradeOffer(new TradedItem(ModItems.SILVER_INGOT, 5), new ItemStack(Items.EMERALD, 1), 12, 2, 0.05f));
        });
        TradeOfferHelper.registerVillagerOffers(ModVillagers.HUNTER, 2, f -> {
            f.add((e, r) -> new TradeOffer(new TradedItem(Items.EMERALD, 8), new ItemStack(ModItems.WEREWOLF_TRAP, 2), 6, 5, 0.05f));
            f.add((e, r) -> new TradeOffer(new TradedItem(Items.EMERALD, 4), new ItemStack(ModItems.SALT, 6), 8, 5, 0.05f));
        });
        TradeOfferHelper.registerVillagerOffers(ModVillagers.HUNTER, 3, f -> {
            f.add((e, r) -> new TradeOffer(new TradedItem(Items.EMERALD, 18), new ItemStack(ModItems.SILVER_CHESTPLATE, 1), 2, 15, 0.1f));
            f.add((e, r) -> new TradeOffer(new TradedItem(ModItems.ALPHA_FANG, 1), new ItemStack(Items.EMERALD, 24), 2, 20, 0.05f));
        });
    }
}
