package kare.kareHardSurvival.Listeners;

import com.fren_gor.ultimateAdvancementAPI.events.PlayerLoadingCompletedEvent;
import kare.kareHardSurvival.Advancements.AdvancementManager;
import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Helpers.RecipeKeyList;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.persistence.PersistentDataType;

public class PlayerManager implements Listener {
    private static final int TIP_JOINS = 3;

    @EventHandler
    public void onJoin(PlayerLoadingCompletedEvent e) {
        Player p = e.getPlayer();
        AdvancementManager.getTab().showTab(p);
        AdvancementManager.Root.grant(p);
        sendTip(p);
    }

    // only the first few joins unless turned off
    private void sendTip(Player p) {
        var data = p.getPersistentDataContainer();
        int shown = data.getOrDefault(FlagHelper.flagJoinTipCount, PersistentDataType.INTEGER, 0);
        if (shown >= TIP_JOINS || data.has(FlagHelper.flagJoinTipOff, PersistentDataType.BYTE)) return;
        data.set(FlagHelper.flagJoinTipCount, PersistentDataType.INTEGER, shown + 1);

        Component button = Component.text("[Disable this notification]", NamedTextColor.RED)
                .hoverEvent(HoverEvent.showText(Component.text("Stop showing this message")))
                .clickEvent(ClickEvent.runCommand("/progressionhint off"));
        p.sendMessage(Component.text("The progression tree is in the Advancement Menu (Default Key: L), it guides you through the plugin. ",
                NamedTextColor.GOLD).append(button));
    }

    @EventHandler
    public void onDimensionChange(PlayerChangedWorldEvent e) {
        var p = e.getPlayer();
        if (p.getWorld().getKey().equals(NamespacedKey.minecraft("the_nether"))) {
            AdvancementManager.Nether.grant(p);
            p.discoverRecipe(RecipeKeyList.ovenPadding);
        }
    }
}
