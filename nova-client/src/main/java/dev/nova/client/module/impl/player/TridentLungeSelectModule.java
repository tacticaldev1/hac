package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class TridentLungeSelectModule extends ContextualHotbarSelectModule {
 public TridentLungeSelectModule(){super("Trident Lunge Select","Selects a trident while wet and moving forward.",Items.TRIDENT);}
 @Override protected boolean condition(MinecraftClient c){return c.player.isTouchingWater() && c.options.forwardKey.isPressed();}
}
