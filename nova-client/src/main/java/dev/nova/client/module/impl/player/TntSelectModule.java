package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class TntSelectModule extends ContextualHotbarSelectModule {
 public TntSelectModule(){super("TNT Select","Selects TNT while targeting a block.",Items.TNT);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult;}
}
