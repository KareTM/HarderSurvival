package kare.kareHardSurvival.advancement;

import com.fren_gor.ultimateAdvancementAPI.advancement.Advancement;
import com.fren_gor.ultimateAdvancementAPI.advancement.BaseAdvancement;
import com.fren_gor.ultimateAdvancementAPI.advancement.display.AdvancementDisplay;
import com.fren_gor.ultimateAdvancementAPI.visibilities.VanillaVisibility;

// Shows two steps ahead of what is granted, like the vanilla advancement screen
public class VanillaVisibleBaseAdvancement extends BaseAdvancement implements VanillaVisibility {
    public VanillaVisibleBaseAdvancement(String key, AdvancementDisplay advancementDisplay, Advancement parent, int maxProgression) {
        super(key, advancementDisplay, parent, maxProgression);
    }
}
