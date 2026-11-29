package dev.lunarcurse.item;

import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.WrittenBookItem;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** A readable book (opens like a written book) whose pages come from the language files. */
public class HunterGuideItem extends WrittenBookItem {
    public HunterGuideItem(Settings settings) { super(settings); }

    @Override
    public Text getName(ItemStack stack) { return Text.translatable("item.lunarcurse.hunter_guide"); }

    public static WrittenBookContentComponent content() {
        List<RawFilteredPair<Text>> pages = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            pages.add(RawFilteredPair.<Text>of(Text.translatable("book.lunarcurse.guide.page" + i)));
        }
        return new WrittenBookContentComponent(RawFilteredPair.of("Hunter's Guide"), "Lunar Curse", 0, pages, true);
    }
}
