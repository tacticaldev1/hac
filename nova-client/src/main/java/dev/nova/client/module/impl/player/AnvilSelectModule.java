package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class AnvilSelectModule extends ContextualHotbarSelectModule {
 public AnvilSelectModule(){super("Anvil Select","Selects an anvil while targeting a block.",Items.ANVIL);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult;}
}
