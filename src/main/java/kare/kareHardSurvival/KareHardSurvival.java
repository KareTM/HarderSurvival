package kare.kareHardSurvival;

import com.fren_gor.ultimateAdvancementAPI.AdvancementMain;
import com.fren_gor.ultimateAdvancementAPI.database.impl.SQLite;
import kare.kareHardSurvival.Advancements.AdvancementManager;
import kare.kareHardSurvival.Helpers.Commands.CommandManager;
import kare.kareHardSurvival.Helpers.Forge.EconomicEnchantment;
import kare.kareHardSurvival.Helpers.Forge.HammerEnchanting;
import kare.kareHardSurvival.Helpers.Prospecting.ProspectEnchantments;
import kare.kareHardSurvival.Helpers.Datapack.DatapackManager;
import kare.kareHardSurvival.Helpers.PackConfig;
import kare.kareHardSurvival.Helpers.Prospecting.ProspectPreview;
import kare.kareHardSurvival.Items.ItemManager;
import kare.kareHardSurvival.Items.ItemRegistry;
import kare.kareHardSurvival.Listeners.*;
import kare.kareHardSurvival.Recipes.RecipeAdder;
import kare.kareHardSurvival.Recipes.RecipeDisabler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public final class KareHardSurvival extends JavaPlugin implements Listener {
    AdvancementMain AdvancementLib;

    @Override
    public void onLoad() {
        PackConfig.writeMissingKeys();
        getLogger().info("Resource pack content: " + (PackConfig.enabled() ? "enabled" : "disabled"));

        AdvancementLib = new AdvancementMain(this);
        AdvancementLib.load();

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
        AdvancementLib.enable(() -> new SQLite(AdvancementLib, new File(getDataFolder(), "database.db")));

        ItemManager.setPlugin(this);
        RecipeDisabler rd = new RecipeDisabler(getServer());
        rd.disableRecipes();

        RecipeAdder ra = new RecipeAdder(getServer(), this);
        ra.addAllRecipes();

        AdvancementManager adm = new AdvancementManager(this);
        adm.Advancement();

        HealthManager hm = new HealthManager();
        getServer().getPluginManager().registerEvents(hm, this);

        BlockBreakManager bbm = new BlockBreakManager(this);
        getServer().getPluginManager().registerEvents(bbm, this);

        BlockInteractManager bim = new BlockInteractManager(this);
        getServer().getPluginManager().registerEvents(bim, this);

        CraftManager cm = new CraftManager(this);
        getServer().getPluginManager().registerEvents(cm, this);

        PlayerManager pm = new PlayerManager();
        getServer().getPluginManager().registerEvents(pm, this);

        ItemPickupManager ipm = new ItemPickupManager(this);
        getServer().getPluginManager().registerEvents(ipm, this);

        VillagerManager vm = new VillagerManager(this);
        getServer().getPluginManager().registerEvents(vm, this);

        FurnaceManager fm = new FurnaceManager(this);
        getServer().getPluginManager().registerEvents(fm, this);

        FurnaceModelManager fmm = new FurnaceModelManager(this);
        getServer().getPluginManager().registerEvents(fmm, this);

        QuernModelManager qmm = new QuernModelManager(this);
        getServer().getPluginManager().registerEvents(qmm, this);

        HelveManager hvm = new HelveManager(this);
        getServer().getPluginManager().registerEvents(hvm, this);

        getServer().getPluginManager().registerEvents(new EconomicEnchantment(), this);
        getServer().getPluginManager().registerEvents(new HammerEnchanting(), this);
        getServer().getPluginManager().registerEvents(new ProspectEnchantments(), this);
        getServer().getPluginManager().registerEvents(new kare.kareHardSurvival.Helpers.Prospecting.ProspectLore(this), this);
        getServer().getPluginManager().registerEvents(new EnchantAdvancementManager(this), this);

        ExplosionManager em = new ExplosionManager(this);
        getServer().getPluginManager().registerEvents(em, this);

        GuiItemRepair gir = new GuiItemRepair();
        getServer().getPluginManager().registerEvents(gir, this);

        LootManager lm = new LootManager(this);
        getServer().getPluginManager().registerEvents(lm, this);

        BrewingManager brewm = new BrewingManager(this);
        getServer().getPluginManager().registerEvents(brewm, this);

        ItemRegistry.initialize();
        new CommandManager(this).register();
    }

    @Override
    public void onDisable() {
        ProspectPreview.clearAll();
        AdvancementLib.disable();
    }
}
