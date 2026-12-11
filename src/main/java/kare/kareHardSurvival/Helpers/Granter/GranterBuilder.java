package kare.kareHardSurvival.Helpers.Granter;

import com.fren_gor.ultimateAdvancementAPI.advancement.Advancement;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class GranterBuilder {
    private final List<ItemStack> items = new ArrayList<>();
    private final List<Consumer<Player>> actions = new ArrayList<>();
    private final List<Predicate<Player>> conditions = new ArrayList<>();
    private final List<Advancement> advancements = new ArrayList<>();
    private final List<NamespacedKey> recipes = new ArrayList<>();

    private GranterBuilder(ItemStack item) {
        this.items.add(item);
    }

    public static GranterBuilder of(ItemStack item) {
        return new GranterBuilder(item);
    }

    public GranterBuilder grant(Advancement advancement) {
        advancements.add(advancement);
        actions.add(advancement::grant);
        return this;
    }

    // never lowers progress
    public GranterBuilder step(Advancement advancement, int progression) {
        advancements.add(advancement);
        actions.add(player -> {
            if (advancement.getProgression(player) < progression) advancement.setProgression(player, progression);
        });
        return this;
    }

    public GranterBuilder discover(NamespacedKey... recipes) {
        this.recipes.addAll(List.of(recipes));
        actions.add(player -> {
            for (NamespacedKey key : recipes) {
                player.discoverRecipe(key);
            }
        });
        return this;
    }

    public GranterBuilder condition(Predicate<Player> condition) {
        conditions.add(condition);
        return this;
    }

    public GranterBuilder addItems(Collection<ItemStack> additionalItems) {
        if (additionalItems != null) {
            this.items.addAll(additionalItems);
        }
        return this;
    }

    public Granter build() {
        return new Granter(items, player -> actions.forEach(action -> action.accept(player)), player -> conditions.stream().allMatch(condition -> condition.test(player)),
                List.copyOf(advancements), List.copyOf(recipes));
    }
}
