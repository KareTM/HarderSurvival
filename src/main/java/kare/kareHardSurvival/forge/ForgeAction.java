package kare.kareHardSurvival.forge;

import io.papermc.paper.datacomponent.DataComponentTypes;
import kare.kareHardSurvival.item.ItemEditor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;

// The five buttons of the forge's bottom row, left to right
enum ForgeAction {
    HAMMER(NamedTextColor.DARK_RED), PUNCH(NamedTextColor.YELLOW), TIGHTEN(NamedTextColor.DARK_GREEN),
    BEND(NamedTextColor.BLUE), POLISH(NamedTextColor.DARK_PURPLE);

    private final NamedTextColor color;

    ForgeAction(NamedTextColor color) {
        this.color = color;
    }

    NamedTextColor color() {
        return color;
    }

    // a new stack every time: a GuiItem tags the stack it is given
    ItemStack icon() {
        return switch (this) {
            case HAMMER -> ItemEditor.editMeta(ItemStack.of(Material.MACE), meta -> {
                meta.itemName(Component.text("Hammer").color(color));
                meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                meta.setRarity(ItemRarity.COMMON);
            });
            case PUNCH -> ItemEditor.editMeta(ItemStack.of(Material.POINTED_DRIPSTONE), meta -> meta.itemName(Component.text("Punch").color(color)));
            case TIGHTEN -> ItemEditor.editMeta(ItemStack.of(Material.SHEARS), meta -> meta.itemName(Component.text("Tighten").color(color)));
            case BEND -> ItemEditor.editDataComponent(ItemEditor.editMeta(ItemStack.of(Material.GOAT_HORN), meta -> {
                meta.itemName(Component.text("Bend").color(color));
                meta.setRarity(ItemRarity.COMMON);
            }), item -> item.unsetData(DataComponentTypes.INSTRUMENT));
            case POLISH -> ItemEditor.editMeta(ItemStack.of(Material.PAPER), meta -> meta.itemName(Component.text("Polish").color(color)));
        };
    }
}
