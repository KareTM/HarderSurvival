package kare.kareHardSurvival.item;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.DyedItemColor;
import io.papermc.paper.datacomponent.item.Equippable;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.datacomponent.item.Tool;
import io.papermc.paper.datacomponent.item.UseCooldown;
import io.papermc.paper.datacomponent.item.Weapon;
import io.papermc.paper.datacomponent.item.attribute.AttributeModifierDisplay;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.TagKey;
import kare.kareHardSurvival.pack.PackConfig;
import kare.kareHardSurvival.util.FlagHelper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.util.TriState;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Tag;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.BlockType;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Set;
import java.util.TreeSet;

public final class ItemBuilder {
    private static final Set<String> EQUIPMENT_ASSETS = new TreeSet<>();

    private final ItemStack item;

    private ItemBuilder(Material material) {
        this.item = ItemStack.of(material);
    }

    public static ItemBuilder of(Material material) {
        return new ItemBuilder(material);
    }

    public ItemStack build() {
        return item;
    }

    public ItemBuilder id(String id) {
        FlagHelper.setItemId(item, id);
        return this;
    }

    public ItemBuilder name(String name) {
        item.setData(DataComponentTypes.ITEM_NAME, Component.text(name));
        return this;
    }

    public ItemBuilder customName(String name) {
        item.setData(DataComponentTypes.CUSTOM_NAME, Component.text(name).decoration(TextDecoration.ITALIC, false));
        return this;
    }

    public ItemBuilder lore(Component... lines) {
        if (lines == null)
            return this;
        var lore = ItemLore.lore();
        for (Component line : lines) lore.addLine(line);
        item.setData(DataComponentTypes.LORE, lore.build());
        return this;
    }

    public ItemBuilder maxStack(int size) {
        item.setData(DataComponentTypes.MAX_STACK_SIZE, size);
        return this;
    }

    public ItemBuilder durability(int max) {
        item.setData(DataComponentTypes.MAX_DAMAGE, max);
        item.setData(DataComponentTypes.DAMAGE, 0);
        return this;
    }

    public ItemBuilder damage(int damage) {
        item.setData(DataComponentTypes.DAMAGE, damage);
        return this;
    }

    public ItemBuilder noTool() {
        item.unsetData(DataComponentTypes.TOOL);
        return this;
    }

    public ItemBuilder noWeapon() {
        item.unsetData(DataComponentTypes.WEAPON);
        return this;
    }

    public ItemBuilder toolSpeed(float defaultMiningSpeed) {
        item.setData(DataComponentTypes.TOOL, Tool.tool().defaultMiningSpeed(defaultMiningSpeed).build());
        return this;
    }

    public ItemBuilder mines(Tag<Material> tag, float speed, TriState dropsCorrectly) {
        var tagKey = TagKey.create(RegistryKey.BLOCK, tag.key());
        var blocks = Registry.BLOCK.getTag(tagKey);
        item.setData(DataComponentTypes.TOOL, Tool.tool().addRule(Tool.rule(blocks, speed, dropsCorrectly)).build());
        return this;
    }

    public ItemBuilder mines(Collection<BlockType> blockTypes, float speed, TriState dropsCorrectly) {
        var blocks = RegistrySet.keySetFromValues(RegistryKey.BLOCK, blockTypes);
        item.setData(DataComponentTypes.TOOL, Tool.tool().addRule(Tool.rule(blocks, speed, dropsCorrectly)).build());
        return this;
    }

    public ItemBuilder weapon(int itemDamagePerAttack) {
        item.setData(DataComponentTypes.WEAPON, Weapon.weapon().itemDamagePerAttack(itemDamagePerAttack).build());
        return this;
    }

    // relative to the base attack speed of 4
    public ItemBuilder melee(double damage, double speedModifier) {
        item.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.itemAttributes()
                .addModifier(Attribute.ATTACK_DAMAGE,
                        new AttributeModifier(Attribute.ATTACK_DAMAGE.getKey(), damage,
                                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND),
                        AttributeModifierDisplay.override(
                                Component.text(" " + number(damage) + " Attack Damage").color(NamedTextColor.DARK_GREEN)))
                .addModifier(Attribute.ATTACK_SPEED,
                        new AttributeModifier(Attribute.ATTACK_SPEED.getKey(), speedModifier,
                                AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.MAINHAND),
                        AttributeModifierDisplay.override(
                                Component.text(" " + number(4.0 + speedModifier) + " Attack Speed").color(NamedTextColor.DARK_GREEN)))
                .build());
        return this;
    }

    public ItemBuilder armor(String piece, EquipmentSlotGroup slot, double armor, double toughness) {
        item.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.itemAttributes()
                .addModifier(Attribute.ARMOR,
                        new AttributeModifier(NamespacedKey.minecraft(Attribute.ARMOR.getKey().getKey() + "." + piece),
                                armor, AttributeModifier.Operation.ADD_NUMBER, slot))
                .addModifier(Attribute.ARMOR_TOUGHNESS,
                        new AttributeModifier(NamespacedKey.minecraft(Attribute.ARMOR_TOUGHNESS.getKey().getKey() + "." + piece),
                                toughness, AttributeModifier.Operation.ADD_NUMBER, slot))
                .build());
        return this;
    }

    public ItemBuilder dyedColor(Color color) {
        item.setData(DataComponentTypes.DYED_COLOR, DyedItemColor.dyedItemColor(color));
        return this;
    }

    // without the pack the armor would be invisible
    public ItemBuilder equippableAsset(String asset) {
        EQUIPMENT_ASSETS.add(asset);
        if (!PackConfig.enabled()) return this;

        Equippable base = item.getData(DataComponentTypes.EQUIPPABLE);
        if (base != null) {
            item.setData(DataComponentTypes.EQUIPPABLE, base.toBuilder().assetId(PackConfig.key(asset)).build());
        }
        return this;
    }

    public static Set<String> equipmentAssets() {
        return Set.copyOf(EQUIPMENT_ASSETS);
    }

    // a base item that is only a stand-in: no armor, no wear, no enchanting or repair
    public ItemBuilder plainWearable() {
        item.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.itemAttributes().build());
        item.unsetData(DataComponentTypes.MAX_DAMAGE);
        item.unsetData(DataComponentTypes.DAMAGE);
        item.unsetData(DataComponentTypes.ENCHANTABLE);
        item.unsetData(DataComponentTypes.REPAIRABLE);
        return this;
    }

    // worn in the slot, drawn by the pack only once equippableAsset names a model
    public ItemBuilder wearable(EquipmentSlot slot) {
        item.setData(DataComponentTypes.EQUIPPABLE, Equippable.equippable(slot).build());
        return this;
    }

    public ItemBuilder hideDye() {
        ItemEditor.editMeta(item, meta -> meta.addItemFlags(ItemFlag.HIDE_DYE));
        return this;
    }

    public ItemBuilder useCooldown(float seconds, NamespacedKey group) {
        item.setData(DataComponentTypes.USE_COOLDOWN, UseCooldown.useCooldown(seconds).cooldownGroup(group).build());
        return this;
    }

    public ItemBuilder flag(NamespacedKey... keys) {
        for (NamespacedKey key : keys) FlagHelper.setFlag(item, key, true);
        return this;
    }

    public ItemBuilder intFlag(NamespacedKey key, int value) {
        FlagHelper.setIntValue(item, key, value);
        return this;
    }

    // float noise: 4.0 + -3.2 = 0.7999999999999998
    private static String number(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
