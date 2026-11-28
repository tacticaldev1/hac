package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoObsidianSelectModule extends ContextualHotbarSelectModule {
 public AutoObsidianSelectModule(){super("Auto Obsidian Select","Selects obsidian when targeting a block face.",Items.OBSIDIAN);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof BlockHitResult;}
}