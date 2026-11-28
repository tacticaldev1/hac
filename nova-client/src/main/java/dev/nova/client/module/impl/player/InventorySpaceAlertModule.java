package dev.nova.client.module.impl.player;
import net.minecraft.client.MinecraftClient;
public final class InventorySpaceAlertModule extends StatusAlertModule {
 public InventorySpaceAlertModule(){super("Inventory Space Alert","Warns when the main inventory has few free slots.","Inventory space is nearly full.",1,0,9,1);}
 @Override protected boolean isTriggered(MinecraftClient c){int empty=0;for(int i=0;i<36;i++)if(c.player.getInventory().getStack(i).isEmpty())empty++;return empty<=threshold.get();}
}
