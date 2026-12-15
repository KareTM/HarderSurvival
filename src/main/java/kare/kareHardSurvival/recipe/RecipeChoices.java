package kare.kareHardSurvival.recipe;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.Tag;
import org.bukkit.inventory.*;

// Ingredient choices shared by several recipe groups
final class RecipeChoices {
    private RecipeChoices() {
    }

    static RecipeChoice twineOrString() {
        return RecipeChoice.exactChoice(ItemManager.createTwine(), ItemStack.of(Material.STRING));
    }

    static RecipeChoice itemTag(Tag<Material> tag) {
        return RecipeChoice.itemType(Registry.ITEM.getTag(TagKey.create(RegistryKey.ITEM, tag.key())));
    }
}
