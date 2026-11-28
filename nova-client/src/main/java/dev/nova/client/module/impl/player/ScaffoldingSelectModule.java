package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class ScaffoldingSelectModule extends ContextualHotbarSelectModule {
 public ScaffoldingSelectModule(){super("Scaffolding Select","Selects scaffolding while targeting a block.",Items.SCAFFOLDING);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult;}
}
