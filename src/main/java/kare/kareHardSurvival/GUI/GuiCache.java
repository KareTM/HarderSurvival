package kare.kareHardSurvival.GUI;

import org.bukkit.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

// one gui per block, shared
public final class GuiCache<G> {
    private final Map<Block, G> guis = new HashMap<>();
    private final Consumer<G> closeViewers;

    public GuiCache(Consumer<G> closeViewers) {
        this.closeViewers = closeViewers;
    }

    public G get(Block block, Function<Block, G> create) {
        return guis.computeIfAbsent(block, create);
    }

    public void ifPresent(Block block, Consumer<G> action) {
        G gui = guis.get(block);
        if (gui != null) action.accept(gui);
    }

    public void remove(Block block) {
        G gui = guis.remove(block);
        if (gui != null) closeViewers.accept(gui);
    }
}
