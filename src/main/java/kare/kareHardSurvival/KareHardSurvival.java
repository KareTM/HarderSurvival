package kare.kareHardSurvival;

import com.fren_gor.ultimateAdvancementAPI.AdvancementMain;
import com.fren_gor.ultimateAdvancementAPI.database.impl.SQLite;
import kare.kareHardSurvival.advancement.AdvancementManager;
import kare.kareHardSurvival.advancement.EnchantAdvancementManager;
import kare.kareHardSurvival.advancement.ItemPickupManager;
import kare.kareHardSurvival.advancement.PlayerManager;
import kare.kareHardSurvival.block.BlockInteractManager;
import kare.kareHardSurvival.block.ExplosionManager;
import kare.kareHardSurvival.command.CommandManager;
import kare.kareHardSurvival.forge.EconomicEnchantment;
import kare.kareHardSurvival.forge.HammerEnchanting;
import kare.kareHardSurvival.furnace.FurnaceManager;
import kare.kareHardSurvival.furnace.FurnaceModelManager;
import kare.kareHardSurvival.helve.HelveManager;
import kare.kareHardSurvival.item.ItemRegistry;
import kare.kareHardSurvival.mining.BlockBreakManager;
import kare.kareHardSurvival.pack.PackConfig;
import kare.kareHardSurvival.pile.LogPileManager;
import kare.kareHardSurvival.pouch.Pickpocket;
import kare.kareHardSurvival.pouch.PouchManager;
import kare.kareHardSurvival.prospecting.ProspectEnchantments;
import kare.kareHardSurvival.prospecting.ProspectLore;
import kare.kareHardSurvival.prospecting.ProspectPreview;
import kare.kareHardSurvival.quern.QuernModelManager;
import kare.kareHardSurvival.recipe.BrewingManager;
import kare.kareHardSurvival.recipe.CraftManager;
import kare.kareHardSurvival.recipe.RecipeAdder;
import kare.kareHardSurvival.recipe.RecipeDisabler;
import kare.kareHardSurvival.ui.GuiItemRepair;
import kare.kareHardSurvival.world.DatapackManager;
import kare.kareHardSurvival.world.HealthManager;
import kare.kareHardSurvival.world.LootManager;
import kare.kareHardSurvival.world.VillagerManager;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public final class KareHardSurvival extends JavaPlugin {
    private AdvancementMain advancementLib;

    public static KareHardSurvival get() {
        return getPlugin(KareHardSurvival.class);
    }

    @Override
    public void onLoad() {
        PackConfig.writeMissingKeys();
        getLogger().info("Resource pack content: " + (PackConfig.enabled() ? "enabled" : "disabled"));

        advancementLib = new AdvancementMain(this);
        advancementLib.load();

        try {
            DatapackManager.install(this);
        } catch (IOException e) {
            getLogger().severe(
                    "Failed to install ore generation datapack!"
            );
            e.printStackTrace();
        }

        var dm = getServer().getDatapackManager();
        var pack = dm.getPack("file/karehardsurvival-oregen");
        if (pack != null) {
            pack.setEnabled(true);
        }
        getServer().reloadData();
    }

    @Override
    public void onEnable() {
        advancementLib.enable(() -> new SQLite(advancementLib, new File(getDataFolder(), "database.db")));

        new RecipeDisabler(getServer()).disableRecipes();
        new RecipeAdder(getServer()).addAllRecipes();
        new AdvancementManager(this).registerAll();

        // the order matters: listeners of the same priority run in the order they were registered
        listen(new HealthManager());
        listen(new BlockBreakManager());
        listen(new BlockInteractManager());
        listen(new CraftManager());
        listen(new PlayerManager());
        listen(new ItemPickupManager());
        listen(new VillagerManager());
        listen(new FurnaceManager());
        listen(new FurnaceModelManager());
        listen(new QuernModelManager());
        listen(new HelveManager());
        listen(new EconomicEnchantment());
        listen(new HammerEnchanting());
        listen(new ProspectEnchantments());
        listen(new ProspectLore());
        listen(new EnchantAdvancementManager());
        listen(new ExplosionManager());
        listen(new GuiItemRepair());
        listen(new LootManager());
        listen(new BrewingManager());
        listen(new PouchManager());
        listen(new Pickpocket());
        listen(new LogPileManager());

        ItemRegistry.initialize();
        new CommandManager(this).register();
    }

    private void listen(Listener listener) {
        getServer().getPluginManager().registerEvents(listener, this);
    }

    @Override
    public void onDisable() {
        ProspectPreview.clearAll();
        advancementLib.disable();
    }
}
