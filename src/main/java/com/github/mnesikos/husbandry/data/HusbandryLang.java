package com.github.mnesikos.husbandry.data;

import com.github.mnesikos.husbandry.Husbandry;
import com.github.mnesikos.husbandry.block.HusbandryBlocks;
import com.github.mnesikos.husbandry.item.HusbandryItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class HusbandryLang extends LanguageProvider {
    public HusbandryLang(PackOutput output) {
        super(output, Husbandry.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.husbandry", "Untitled Husbandry Mod");

        add("husbandry.peckish", "%s could use something to eat...");
        add("husbandry.hungry", "%s went too long without food...");
        add("husbandry.crowded", "%s feels crowded and unhappy...");
        add("husbandry.action.young", "%s is too young to produce milk!");
        add("husbandry.action.hungry", "%s is too hungry to produce milk!");
        add("husbandry.action.unhappy", "%s is too unhappy to produce milk!");
        add("husbandry.action.cooldown", "%s needs rest...");
        add("husbandry.home.needs", "%s desperately needs a place to call home!");
        add("husbandry.home.detach", "%s wandered too far from home...");

        addItem(HusbandryItems.MOOD_SCANNER, "Mood Scanner");
        addItem(HusbandryItems.FEED, "Feed");
        addItem(HusbandryItems.CANDIED_FEED, "Candied Feed");
        addItem(HusbandryItems.MILK_PAIL, "Milk Pail");
        addItem(HusbandryItems.MILK, "Milk");
        addItem(HusbandryItems.LARGE_MILK, "Large Milk");
        addItem(HusbandryItems.SHEEP_MILK, "Sheep Milk");
        addItem(HusbandryItems.LARGE_SHEEP_MILK, "Large Sheep Milk");
        addItem(HusbandryItems.GOAT_MILK, "Goat Milk");
        addItem(HusbandryItems.LARGE_GOAT_MILK, "Large Goat Milk");
        addItem(HusbandryItems.LLAMA_MILK, "Llama Milk");
        addItem(HusbandryItems.LARGE_LLAMA_MILK, "Large Llama Milk");
        addItem(HusbandryItems.AMETHYST_MILK, "Amethyst Milk");
        addItem(HusbandryItems.LARGE_AMETHYST_MILK, "Large Amethyst Milk");
        addItem(HusbandryItems.WARPED_MILK, "Warped Milk");
        addItem(HusbandryItems.LARGE_WARPED_MILK, "Large Warped Milk");
        addItem(HusbandryItems.LARGE_EGG, "Large Egg");

        addBlock(HusbandryBlocks.BARN_MANAGER, "Barn Manager");
        addBlock(HusbandryBlocks.COOP_MANAGER, "Coop Manager");
        addBlock(HusbandryBlocks.TROUGH, "Trough");
        addBlock(HusbandryBlocks.DELUXE_TROUGH, "Deluxe Trough");
        addBlock(HusbandryBlocks.INCUBATOR, "Incubator");
        addBlock(HusbandryBlocks.AUTO_GRABBER, "Auto Grabber");
        addBlock(HusbandryBlocks.AUTO_PETTER, "Auto Petter");

        add("gui.husbandry.animal_home.assign_animals", "Assign animals here");
        add("gui.husbandry.animal_home.edit_name", "Edit name");
        add("gui.husbandry.animal_home.none_assigned", "No animals assigned here!");
        add("gui.husbandry.animal_home.assign_there", "Assign in the top left.");
        add("gui.husbandry.animal_home.back", "Return to summary.");

        add("gui.husbandry.assign_animals.back", "Back to summary");
        add("gui.husbandry.assign_animals.none_nearby", "No unassigned animals nearby!");


        add("jei.husbandry.title.milking_category", "Milking");
        add("jei.husbandry.title.foraging_category", "Foraging");
        add("jei.husbandry.cooldown", "%s days");
        add("jei.husbandry.cooldown.daily", "Daily");
        add("jei.husbandry.affection.milk_sm", "0-5 ❤ affection required");
        add("jei.husbandry.affection.milk_lg", "6+ ❤ affection required");
        add("jei.husbandry.hover", "Hover items for info");
        add("jei.husbandry.affection.range", "%s ❤ affection required");
        add("jei.husbandry.affection.over", "%s+ ❤ affection required");
        add("jei.husbandry.affection.at", "At %s ❤ affection");
        add("jei.husbandry.affection.quality", "Affection raises quality");
        add("jei.husbandry.chance", "%s%% chance");
        add("jei.husbandry.pool", "Part of an item pool:");
        add("jei.husbandry.pool.roll", " %s%% chance to roll the pool");
        add("jei.husbandry.pool.select", " %s%% chance to be selected");

        add("config.jade.plugin_husbandry.animal_info", "Husbandry Animal Info");
        add("jade.husbandry.affection", "Affection:");
        add("jade.husbandry.peckish", "Peckish");
        add("jade.husbandry.hungry", "Hungry");
    }
}
