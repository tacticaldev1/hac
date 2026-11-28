package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
public final class AutoShulkerSelectModule extends ContextualHotbarSelectModule {
 public AutoShulkerSelectModule(){super("Auto Shulker Select","Selects a shulker box while aiming at a block face.",Items.SHULKER_BOX);}
 @Override protected boolean condition(MinecraftClient c){return c.crosshairTarget instanceof BlockHitResult;}
}