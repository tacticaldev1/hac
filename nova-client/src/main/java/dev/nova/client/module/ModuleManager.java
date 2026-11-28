package dev.nova.client.module;

import dev.nova.client.module.impl.*;
import java.util.*;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    public ModuleManager() {
        modules.add(new SprintModule());
        modules.add(new dev.nova.client.module.impl.combat.KillAuraModule());
        modules.add(new dev.nova.client.module.impl.combat.AutoClickerModule());
        modules.add(new dev.nova.client.module.impl.combat.WTapModule());
        modules.add(new dev.nova.client.module.impl.combat.AutoShieldBreakModule());
        modules.add(new dev.nova.client.module.impl.combat.AimAssistModule());
        modules.add(new dev.nova.client.module.impl.combat.TriggerbotModule());
        modules.add(new dev.nova.client.module.impl.combat.AutoCrystalPlaceModule());
        modules.add(new dev.nova.client.module.impl.combat.AutoCrystalBreakModule());
        modules.add(new dev.nova.client.module.impl.combat.AutoWeaponModule());
        modules.add(new dev.nova.client.module.impl.combat.AutoShieldModule());
        modules.add(new dev.nova.client.module.impl.combat.AutoMaceModule());
        modules.add(new dev.nova.client.module.impl.combat.AutoCrossbowModule());
        modules.add(new dev.nova.client.module.impl.combat.AutoBowModule());
        modules.add(new dev.nova.client.module.impl.combat.AutoTridentModule());
        modules.add(new dev.nova.client.module.impl.player.AutoGappleModule());
        modules.add(new dev.nova.client.module.impl.player.AutoTotemAlertModule());
        modules.add(new dev.nova.client.module.impl.player.AutoFireworkModule());
        modules.add(new dev.nova.client.module.impl.player.AutoPearlFallModule());
        modules.add(new dev.nova.client.module.impl.player.AutoTotemModule());
        modules.add(new dev.nova.client.module.impl.player.AutoArmorModule());
        modules.add(new dev.nova.client.module.impl.player.AutoRefillModule());
        modules.add(new dev.nova.client.module.impl.player.AutoPickaxeModule());
        modules.add(new dev.nova.client.module.impl.player.AutoBucketModule());
        modules.add(new dev.nova.client.module.impl.player.AutoBlockSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoLavaSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoShearsModule());
        modules.add(new dev.nova.client.module.impl.player.AutoFishingModule());
        modules.add(new dev.nova.client.module.impl.player.AutoTotemAlertPlusModule());
        modules.add(new dev.nova.client.module.impl.player.AutoAnchorSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoGlowstoneSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoCobwebSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoSwordSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoAxeSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoPearlSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoFoodSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoRocketSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoMlgWaterModule());
        modules.add(new dev.nova.client.module.impl.player.AutoAnchorChargeModule());
        modules.add(new dev.nova.client.module.impl.player.AutoCrystalSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoObsidianSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoBoatSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoMinecartSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoTorchSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoLadderSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoRailSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoEnderChestSelectModule());
        modules.add(new dev.nova.client.module.impl.player.AutoShulkerSelectModule());
        modules.add(new dev.nova.client.module.impl.movement.SpeedModule());
        modules.add(new dev.nova.client.module.impl.movement.AutoWalkModule());
        modules.add(new dev.nova.client.module.impl.movement.AutoSwimModule());
        modules.add(new dev.nova.client.module.impl.movement.AutoJumpModule());
        modules.add(new dev.nova.client.module.impl.movement.SpiderModule());
        modules.add(new dev.nova.client.module.impl.player.AutoToolModule());
        modules.add(new dev.nova.client.module.impl.player.BridgeAssistModule());
        modules.add(new dev.nova.client.module.impl.player.FastXpModule());
        modules.add(new dev.nova.client.module.impl.player.AutoPotModule());
        modules.add(new dev.nova.client.module.impl.player.AutoEatModule());
        modules.add(new dev.nova.client.module.impl.player.ToggleSneakModule());
        modules.add(new dev.nova.client.module.impl.player.UseItemSprintPauseModule());
        modules.add(new dev.nova.client.module.impl.player.PearlMacroModule());
        modules.add(new dev.nova.client.module.impl.player.PotMacroModule());
        modules.add(new dev.nova.client.module.impl.player.CrystalMacroModule());
        modules.add(new dev.nova.client.module.impl.player.AnchorMacroModule());
        modules.add(new dev.nova.client.module.impl.player.GlowstoneMacroModule());
        modules.add(new dev.nova.client.module.impl.player.ObsidianMacroModule());
        modules.add(new dev.nova.client.module.impl.player.CobwebMacroModule());
        modules.add(new dev.nova.client.module.impl.player.GappleMacroModule());
        modules.add(new dev.nova.client.module.impl.player.RocketMacroModule());
        modules.add(new dev.nova.client.module.impl.player.WindChargeMacroModule());
        modules.add(new dev.nova.client.module.impl.player.WaterBucketMacroModule());
        modules.add(new dev.nova.client.module.impl.player.ShieldMacroModule());
        modules.add(new dev.nova.client.module.impl.player.ArmorWarningModule());
        modules.add(new dev.nova.client.module.impl.player.InventoryCounterModule());
        modules.add(new dev.nova.client.module.impl.misc.AntiAfkModule());
        modules.add(new dev.nova.client.module.impl.misc.AutoRespawnModule());
        modules.add(new dev.nova.client.module.impl.misc.AutoScreenshotModule());
        modules.add(new dev.nova.client.module.impl.misc.AutoToolResetModule());
        modules.add(new FullbrightModule());
        modules.add(new dev.nova.client.module.impl.visual.ZoomModule());
        modules.add(new CoordinatesModule());
        modules.add(new FpsModule());
        modules.add(new HudModule());
        modules.add(new dev.nova.client.module.impl.visual.PlayerEspModule());
        modules.add(new dev.nova.client.module.impl.visual.MobEspModule());
        modules.add(new dev.nova.client.module.impl.visual.ItemEspModule());
        modules.add(new dev.nova.client.module.impl.visual.StorageEspModule());
        modules.add(new dev.nova.client.module.impl.visual.ProjectileEspModule());
    }
    public List<Module> all() { return Collections.unmodifiableList(modules); }
    public List<Module> in(Category category) { return modules.stream().filter(m -> m.category() == category).toList(); }
    public Optional<Module> find(String name) { return modules.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst(); }
    public void tick() { modules.stream().filter(Module::enabled).forEach(Module::onTick); }
}
