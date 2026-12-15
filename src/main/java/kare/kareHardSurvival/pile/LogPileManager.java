package kare.kareHardSurvival.pile;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.advancement.AdvancementManager;
import kare.kareHardSurvival.item.ItemEditor;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.pack.ModelHelper;
import kare.kareHardSurvival.pack.PackConfig;
import kare.kareHardSurvival.recipe.RecipeKeyList;
import kare.kareHardSurvival.ui.GuiKit;
import kare.kareHardSurvival.util.FlagHelper;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Keyed;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Orientable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

// Log piles: stacked logs that, sealed in and set alight, turn into charcoal blocks
public class LogPileManager implements Listener {
    static final Plugin plugin = KareHardSurvival.get();

    private static final NamespacedKey contentsKey = new NamespacedKey(plugin, "pile_contents");
    private static final NamespacedKey coverLeftKey = new NamespacedKey(plugin, "pile_cover_left");
    private static final NamespacedKey burnLeftKey = new NamespacedKey(plugin, "pile_burn_left");
    private static final NamespacedKey charcoalLeftKey = new NamespacedKey(plugin, "charcoal_left");
    private static final NamespacedKey charcoalBreaksKey = new NamespacedKey(plugin, "charcoal_breaks");

    private static final int SLOT_LIMIT = 16;
    // the middle of the 3x3 is the background of the screen, not a slot
    private static final int BACKGROUND_SLOT = 4;
    private static final int MAX_SIDE = 3;
    private static final int MAX_CLUSTER = 27;
    private static final int CHARCOAL_BREAKS = 8;
    // ticks only count while the pile's chunk is loaded
    private static final int TICK_STEP = 10;
    // how long a lit pile has to be covered before it burns away
    private static final int COVER_TICKS = 100;
    private static final int BASE_BURN_TICKS = 1200;
    private static final int PER_LOG_TICKS = 20;
    private static final int MAX_BURN_TICKS = 18000;
    private static final double MIN_YIELD = 0.5;
    private static final double MAX_YIELD = 0.8;
    private static final BlockFace[] FACES = {BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};

    private final Random random = new Random();
    private final Set<Block> active = new HashSet<>();
    private final Map<Block, Inventory> open = new HashMap<>();

    private static final class Holder implements InventoryHolder {
        private final Block block;
        private Inventory inventory;

        private Holder(Block block) {
            this.block = block;
        }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }
    }

    public LogPileManager() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, TICK_STEP, TICK_STEP);
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) register(chunk);
        }
    }

    // contents: in the item, and in the block

    public static boolean isLog(ItemStack item) {
        return item != null && !item.isEmpty() && Tag.LOGS_THAT_BURN.isTagged(item.getType());
    }

    // eight oak logs when the item was not made at a crafting table
    static ItemStack[] defaultContents() {
        return new ItemStack[]{ItemStack.of(Material.OAK_LOG, 8)};
    }

    static ItemStack[] itemContents(ItemStack pile) {
        byte[] bytes = pile.getItemMeta().getPersistentDataContainer().get(contentsKey, PersistentDataType.BYTE_ARRAY);
        return bytes == null ? defaultContents() : ItemStack.deserializeItemsFromBytes(bytes);
    }

    public static ItemStack pileWith(ItemStack[] contents) {
        ItemStack pile = ItemManager.createLogPile();
        byte[] bytes = ItemStack.serializeItemsAsBytes(contents);
        ItemEditor.editMeta(pile, meta -> meta.getPersistentDataContainer().set(contentsKey, PersistentDataType.BYTE_ARRAY, bytes));
        return pile;
    }

    private static ItemStack[] blockContents(CustomBlockData data) {
        byte[] bytes = data.get(contentsKey, PersistentDataType.BYTE_ARRAY);
        return bytes == null ? new ItemStack[9] : ItemStack.deserializeItemsFromBytes(bytes);
    }

    private static int countLogs(ItemStack[] contents) {
        int total = 0;
        for (ItemStack stack : contents) {
            if (isLog(stack)) total += stack.getAmount();
        }
        return total;
    }

    // the logs of a crafting grid, one stack per type and sixteen at most
    private static ItemStack[] stacksOf(ItemStack[] matrix) {
        Map<Material, Integer> counts = new EnumMap<>(Material.class);
        for (ItemStack item : matrix) {
            if (isLog(item)) counts.merge(item.getType(), item.getAmount(), Integer::sum);
        }

        List<ItemStack> stacks = new ArrayList<>();
        counts.forEach((type, count) -> {
            for (int left = count; left > 0; left -= SLOT_LIMIT) stacks.add(ItemStack.of(type, Math.min(left, SLOT_LIMIT)));
        });
        return stacks.toArray(new ItemStack[0]);
    }

    // the saved logs, spread over the slots that are real and with the background in the middle
    private static ItemStack[] forScreen(ItemStack[] saved) {
        ItemStack[] screen = new ItemStack[9];
        List<ItemStack> logs = new ArrayList<>();
        for (ItemStack stack : saved) {
            if (isLog(stack)) logs.add(stack.clone());
        }

        int slot = 0;
        for (ItemStack stack : logs) {
            if (slot == BACKGROUND_SLOT) slot++;
            if (slot >= screen.length) break;
            screen[slot++] = stack;
        }
        screen[BACKGROUND_SLOT] = GuiKit.blankPane();
        return screen;
    }

    // the pack draws the pile over the plain bamboo block, along the way the block lies
    private static void attachModel(Block block, CustomBlockData data) {
        if (!PackConfig.enabled()) return;

        var rotation = new Quaternionf();
        if (block.getBlockData() instanceof Orientable orientable) {
            switch (orientable.getAxis()) {
                case X -> rotation.rotateZ((float) Math.toRadians(90));
                case Z -> rotation.rotateX((float) Math.toRadians(90));
                default -> { }
            }
        }
        // the display turns about its own origin, a quarter block under the middle of the model, so move that origin
        // to where the turned middle lands exactly on the block's
        var middle = new Vector3f(0, 0.25f, 0).rotate(rotation);
        ItemDisplay display = ModelHelper.createDisplay(block, ModelHelper.logPile, rotation,
                new Vector(-middle.x, -middle.y, -middle.z), new Vector3f(0.5001f));
        FlagHelper.setUUIDValue(data, FlagHelper.flagModelDisplayUUID, display.getUniqueId());
    }

    private static void removeModel(CustomBlockData data) {
        if (!FlagHelper.hasUUIDValue(data, FlagHelper.flagModelDisplayUUID)) return;

        Entity display = Bukkit.getEntity(FlagHelper.getUUIDValue(data, FlagHelper.flagModelDisplayUUID));
        if (display != null) display.remove();
    }

    // data and model gone together
    private static void clearPile(Block block) {
        var data = new CustomBlockData(block, plugin);
        removeModel(data);
        data.clear();
    }

    // blocks

    private static boolean isPile(Block block) {
        return block.getType() == Material.STRIPPED_BAMBOO_BLOCK && new CustomBlockData(block, plugin).has(FlagHelper.flagLogPile);
    }

    private static boolean isCharcoal(Block block) {
        return block.getType() == Material.COAL_BLOCK && new CustomBlockData(block, plugin).has(FlagHelper.flagCharcoalBlock);
    }

    private static int coverLeft(Block block) {
        return new CustomBlockData(block, plugin).getOrDefault(coverLeftKey, PersistentDataType.INTEGER, 0);
    }

    private static int burnLeft(Block block) {
        return new CustomBlockData(block, plugin).getOrDefault(burnLeftKey, PersistentDataType.INTEGER, 0);
    }

    private static boolean isActive(Block block) {
        return coverLeft(block) > 0 || burnLeft(block) > 0;
    }

    // every pile that touches this one
    private static Set<Block> cluster(Block start) {
        Set<Block> found = new LinkedHashSet<>();
        List<Block> queue = new ArrayList<>(List.of(start));
        while (!queue.isEmpty() && found.size() <= MAX_CLUSTER) {
            Block block = queue.remove(queue.size() - 1);
            if (!found.add(block)) continue;
            for (BlockFace face : FACES) {
                Block next = block.getRelative(face);
                if (!found.contains(next) && isPile(next)) queue.add(next);
            }
        }
        return found;
    }

    private static boolean fitsBox(Set<Block> cluster) {
        int[] min = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
        int[] max = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        for (Block block : cluster) {
            int[] at = {block.getX(), block.getY(), block.getZ()};
            for (int i = 0; i < 3; i++) {
                min[i] = Math.min(min[i], at[i]);
                max[i] = Math.max(max[i], at[i]);
            }
        }
        for (int i = 0; i < 3; i++) {
            if (max[i] - min[i] + 1 > MAX_SIDE) return false;
        }
        return cluster.size() <= MAX_CLUSTER;
    }

    // no air, fire or anything that burns on any open face
    private static boolean sealed(Set<Block> cluster) {
        for (Block block : cluster) {
            for (BlockFace face : FACES) {
                Block next = block.getRelative(face);
                if (cluster.contains(next)) continue;

                Material type = next.getType();
                if (!type.isSolid() || type.isFlammable() || type.isBurnable()) return false;
            }
        }
        return true;
    }

    // ticks left to cover it, or ticks left to burn; one of them is 0
    private void setTimes(Set<Block> cluster, int coverLeft, int burnLeft) {
        for (Block block : cluster) {
            var data = new CustomBlockData(block, plugin);
            if (coverLeft > 0) data.set(coverLeftKey, PersistentDataType.INTEGER, coverLeft);
            else data.remove(coverLeftKey);
            if (burnLeft > 0) data.set(burnLeftKey, PersistentDataType.INTEGER, burnLeft);
            else data.remove(burnLeftKey);
            active.add(block);
        }
    }

    private void light(Block pile) {
        Set<Block> cluster = cluster(pile);
        if (cluster.stream().anyMatch(LogPileManager::isActive)) return;

        closeViewers(cluster);
        setTimes(cluster, COVER_TICKS, 0);
    }

    private void closeViewers(Set<Block> cluster) {
        for (Block block : cluster) {
            Inventory inventory = open.remove(block);
            if (inventory != null) new ArrayList<>(inventory.getViewers()).forEach(viewer -> viewer.closeInventory());
        }
    }

    // the logs are gone, the fire took them
    private void burnAway(Set<Block> cluster) {
        for (Block block : cluster) {
            active.remove(block);
            clearPile(block);
            block.setType(Material.AIR);
            block.getWorld().spawnParticle(Particle.LARGE_SMOKE, block.getLocation().add(0.5, 0.5, 0.5), 12, 0.3, 0.3, 0.3, 0.02);
        }
    }

    private void finish(Set<Block> cluster) {
        double yield = MIN_YIELD + random.nextDouble() * (MAX_YIELD - MIN_YIELD);
        for (Block block : cluster) {
            active.remove(block);
            var data = new CustomBlockData(block, plugin);
            int charcoal = (int) Math.round(countLogs(blockContents(data)) * yield);
            removeModel(data);
            data.clear();
            if (charcoal <= 0) {
                block.setType(Material.AIR);
                continue;
            }

            block.setType(Material.COAL_BLOCK);
            var charcoalData = new CustomBlockData(block, plugin);
            FlagHelper.setFlag(charcoalData, FlagHelper.flagCharcoalBlock, true);
            charcoalData.set(charcoalLeftKey, PersistentDataType.INTEGER, charcoal);
            charcoalData.set(charcoalBreaksKey, PersistentDataType.INTEGER, 0);
            block.getWorld().playSound(block.getLocation().add(0.5, 0.5, 0.5), Sound.BLOCK_FIRE_EXTINGUISH, 0.6f, 0.8f);
        }
    }

    // the more logs, the longer, up to a point
    private static int burnTicks(Set<Block> cluster) {
        int logs = 0;
        for (Block block : cluster) logs += countLogs(blockContents(new CustomBlockData(block, plugin)));
        return Math.min(MAX_BURN_TICKS, BASE_BURN_TICKS + logs * PER_LOG_TICKS);
    }

    private void smoke(Set<Block> cluster) {
        int top = cluster.stream().mapToInt(Block::getY).max().orElse(0);
        for (Block block : cluster) {
            if (block.getY() != top) continue;

            var at = block.getLocation().add(0.5, 2.0, 0.5);
            block.getWorld().spawnParticle(Particle.LARGE_SMOKE, at, 0, 0, 0.1, 0, 1.0);
            block.getWorld().spawnParticle(Particle.LARGE_SMOKE, at.add(0, 0.5, 0), 0, 0, 0.1, 0, 1.0);
        }
    }

    // fire on an open face again
    private void relight(Set<Block> cluster) {
        for (Block block : cluster) {
            for (BlockFace face : FACES) {
                Block next = block.getRelative(face);
                if (next.getType().isAir()) {
                    next.setType(Material.FIRE);
                    return;
                }
            }
        }
    }

    private void tick() {
        Set<Block> seen = new HashSet<>();
        for (Block start : new ArrayList<>(active)) {
            if (seen.contains(start)) continue;
            if (!start.getWorld().isChunkLoaded(start.getX() >> 4, start.getZ() >> 4)) continue;
            if (!isPile(start) || !isActive(start)) {
                active.remove(start);
                continue;
            }

            Set<Block> cluster = cluster(start);
            seen.addAll(cluster);

            if (!fitsBox(cluster)) {
                burnAway(cluster);
            } else if (burnLeft(start) > 0) {
                if (!sealed(cluster)) {
                    setTimes(cluster, COVER_TICKS, 0);
                    relight(cluster);
                } else if (burnLeft(start) <= TICK_STEP) {
                    finish(cluster);
                } else {
                    setTimes(cluster, 0, burnLeft(start) - TICK_STEP);
                    smoke(cluster);
                }
            } else if (sealed(cluster)) {
                setTimes(cluster, 0, burnTicks(cluster));
            } else if (coverLeft(start) <= TICK_STEP) {
                burnAway(cluster);
            } else {
                setTimes(cluster, coverLeft(start) - TICK_STEP, 0);
            }
        }
    }

    private void register(Chunk chunk) {
        for (Block block : CustomBlockData.getBlocksWithCustomData(plugin, chunk)) {
            if (isPile(block) && isActive(block)) active.add(block);
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        register(event.getChunk());
    }

    // crafting

    @EventHandler
    public void onPrepare(PrepareItemCraftEvent event) {
        if (!(event.getRecipe() instanceof Keyed keyed) || !keyed.getKey().equals(RecipeKeyList.logPile)) return;

        event.getInventory().setResult(pileWith(stacksOf(event.getInventory().getMatrix())));
    }

    // a shift click would assemble the plain recipe result, without the logs that went in
    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (event.isShiftClick() && event.getRecipe() instanceof Keyed keyed && keyed.getKey().equals(RecipeKeyList.logPile))
            event.setCancelled(true);
    }

    // placing, opening, breaking

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (!"log_pile".equals(FlagHelper.getItemId(item))) return;

        Block block = event.getBlockPlaced();
        for (BlockFace face : FACES) {
            if (isPile(block.getRelative(face)) && isActive(block.getRelative(face))) {
                event.setCancelled(true);
                event.getPlayer().sendActionBar(Component.text("The pile next to it is burning"));
                return;
            }
        }

        var data = new CustomBlockData(block, plugin);
        FlagHelper.setFlag(data, FlagHelper.flagLogPile, true);
        data.set(contentsKey, PersistentDataType.BYTE_ARRAY, ItemStack.serializeItemsAsBytes(itemContents(item)));
        attachModel(block, data);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND) return;

        Block block = event.getClickedBlock();
        Player player = event.getPlayer();
        if (block == null || !isPile(block) || player.isSneaking()) return;

        // lighting it is the other use
        Material held = player.getInventory().getItemInMainHand().getType();
        if (held == Material.FLINT_AND_STEEL || held == Material.FIRE_CHARGE) return;

        event.setCancelled(true);
        if (isActive(block)) {
            player.sendActionBar(Component.text("It is burning"));
            return;
        }

        Inventory inventory = open.computeIfAbsent(block, key -> {
            var holder = new Holder(key);
            Inventory created = Bukkit.createInventory(holder, InventoryType.DROPPER, GuiKit.dropperTitle("\uEffd", "Log Pile"));
            holder.inventory = created;
            created.setMaxStackSize(SLOT_LIMIT);
            created.setContents(forScreen(blockContents(new CustomBlockData(key, plugin))));
            return created;
        });
        player.openInventory(inventory);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (isCharcoal(block)) {
            event.setCancelled(true);
            chip(block, event.getPlayer());
            AdvancementManager.Charcoal.grant(event.getPlayer());
            return;
        }
        if (!isPile(block)) return;

        if (isActive(block)) {
            event.setCancelled(true);
            event.getPlayer().sendActionBar(Component.text("It is burning"));
            return;
        }

        var data = new CustomBlockData(block, plugin);
        Inventory inventory = open.get(block);
        ItemStack[] contents = inventory != null ? inventory.getContents() : blockContents(data);
        if (inventory != null) contents[BACKGROUND_SLOT] = null;
        closeViewers(Set.of(block));
        removeModel(data);
        data.clear();
        event.setDropItems(false);
        var at = block.getLocation().add(0.5, 0.5, 0.5);
        for (ItemStack stack : contents) {
            if (isLog(stack)) block.getWorld().dropItemNaturally(at, stack);
        }
    }

    // a charcoal block gives its charcoal in eight chips
    private void chip(Block block, Player player) {
        var data = new CustomBlockData(block, plugin);
        int left = data.getOrDefault(charcoalLeftKey, PersistentDataType.INTEGER, 0);
        int breaks = data.getOrDefault(charcoalBreaksKey, PersistentDataType.INTEGER, 0);
        int chunk = (int) Math.ceil(left / (double) (CHARCOAL_BREAKS - breaks));
        left -= chunk;
        breaks++;

        var at = block.getLocation().add(0.5, 0.5, 0.5);
        if (chunk > 0) block.getWorld().dropItemNaturally(openSide(block, player), ItemStack.of(Material.CHARCOAL, chunk));
        block.getWorld().playSound(at, Sound.BLOCK_STONE_BREAK, 0.8f, 1.2f);

        if (breaks >= CHARCOAL_BREAKS || left <= 0) {
            data.clear();
            block.setType(Material.AIR);
            return;
        }
        data.set(charcoalLeftKey, PersistentDataType.INTEGER, left);
        data.set(charcoalBreaksKey, PersistentDataType.INTEGER, breaks);
    }

    // the block stays while it is chipped, so the chips come out of a side that is open, the one nearest the player
    private static Location openSide(Block block, Player player) {
        var middle = block.getLocation().add(0.5, 0.5, 0.5);
        var toPlayer = player.getLocation().toVector().subtract(middle.toVector());
        BlockFace best = null;
        double bestDot = -Double.MAX_VALUE;
        for (BlockFace face : FACES) {
            if (block.getRelative(face).getType().isOccluding()) continue;

            double dot = toPlayer.dot(face.getDirection());
            if (dot > bestDot) {
                bestDot = dot;
                best = face;
            }
        }
        return best == null ? middle : middle.add(best.getDirection().multiply(0.6));
    }

    // fire

    @EventHandler
    public void onIgnite(BlockIgniteEvent event) {
        for (BlockFace face : FACES) {
            Block next = event.getBlock().getRelative(face);
            if (isPile(next)) light(next);
        }
    }

    @EventHandler
    public void onBurn(BlockBurnEvent event) {
        if (!isPile(event.getBlock())) return;

        event.setCancelled(true);
        light(event.getBlock());
    }

    // an explosion takes piles and charcoal blocks without leaving their plain blocks behind
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        explode(event.blockList());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        explode(event.blockList());
    }

    private void explode(List<Block> blocks) {
        for (Block block : List.copyOf(blocks)) {
            boolean pile = isPile(block);
            if (!pile && !isCharcoal(block)) continue;

            blocks.remove(block);
            if (pile) {
                var at = block.getLocation().add(0.5, 0.5, 0.5);
                Inventory inventory = open.get(block);
                ItemStack[] contents = inventory != null ? inventory.getContents() : blockContents(new CustomBlockData(block, plugin));
                closeViewers(Set.of(block));
                for (ItemStack stack : contents) {
                    if (isLog(stack)) block.getWorld().dropItemNaturally(at, stack);
                }
            }
            active.remove(block);
            clearPile(block);
            block.setType(Material.AIR);
        }
    }

    // the inventory

    private static boolean refused(ItemStack item) {
        return item != null && !item.isEmpty() && !isLog(item);
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        var top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof Holder)) return;

        Player player = (Player) event.getWhoClicked();
        boolean inTop = event.getClickedInventory() == top;

        boolean refuse = inTop && refused(event.getCursor());
        if (inTop && event.getSlot() == BACKGROUND_SLOT) refuse = true;
        if (!inTop && event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY && refused(event.getCurrentItem())) refuse = true;
        if (inTop && event.getClick() == ClickType.NUMBER_KEY && refused(player.getInventory().getItem(event.getHotbarButton()))) refuse = true;
        if (inTop && event.getClick() == ClickType.SWAP_OFFHAND && refused(player.getInventory().getItemInOffHand())) refuse = true;

        if (refuse) {
            event.setCancelled(true);
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> save(top));
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        var top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof Holder)) return;

        boolean intoPile = event.getRawSlots().stream().anyMatch(slot -> slot < top.getSize());
        if (event.getRawSlots().contains(BACKGROUND_SLOT) || (intoPile && refused(event.getOldCursor()))) {
            event.setCancelled(true);
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> save(top));
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        var top = event.getInventory();
        if (!(top.getHolder() instanceof Holder holder)) return;

        save(top);
        if (top.getViewers().size() <= 1) open.remove(holder.block);
    }

    // an empty pile is gone
    private void save(Inventory inventory) {
        if (!(inventory.getHolder() instanceof Holder holder)) return;

        Block block = holder.block;
        if (!isPile(block)) return;

        ItemStack[] contents = inventory.getContents();
        contents[BACKGROUND_SLOT] = null;
        if (countLogs(contents) > 0) {
            new CustomBlockData(block, plugin).set(contentsKey, PersistentDataType.BYTE_ARRAY, ItemStack.serializeItemsAsBytes(contents));
            return;
        }

        open.remove(block);
        clearPile(block);
        block.setType(Material.AIR);
        new ArrayList<>(inventory.getViewers()).forEach(viewer -> viewer.closeInventory());
    }
}
