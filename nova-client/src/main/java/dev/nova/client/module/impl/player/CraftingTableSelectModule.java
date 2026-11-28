package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
public final class CraftingTableSelectModule extends ContextualHotbarSelectModule {
 public CraftingTableSelectModule(){super("Crafting Table Select","Selects a crafting table while targeting a block.",Items.CRAFTING_TABLE);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult;}
}
