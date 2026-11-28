package dev.nova.client.module.impl.player;
import dev.nova.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;
public final class AutoFoodSelectModule extends ContextualHotbarSelectModule {
 private final NumberSetting hunger=addSetting(new NumberSetting("Hunger","Select food at or below this hunger level.",14,1,19,1));
 public AutoFoodSelectModule(){super("Auto Food Select","Selects available food when hunger is low (eating remains manual).",net.minecraft.item.Items.BREAD);}
 @Override protected boolean condition(MinecraftClient c){return c.player.getHungerManager().getFoodLevel()<=hunger.get();}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.world==null||c.currentScreen!=null||!condition(c))return;for(int i=0;i<9;i++){ItemStack s=c.player.getInventory().getStack(i);if(!s.isEmpty()&&s.get(DataComponentTypes.FOOD)!=null){c.player.getInventory().selectedSlot=i;return;}}}
}