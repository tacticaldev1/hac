package dev.nova.client.module.impl.player;
import dev.nova.client.module.Category; import dev.nova.client.module.Module; import net.minecraft.client.MinecraftClient; import net.minecraft.item.Items; import net.minecraft.text.Text; import org.lwjgl.glfw.GLFW;
/** Warns when the offhand is not holding a totem and a hotbar totem is available. */
public final class AutoTotemAlertModule extends Module {
 private int ticks;
 public AutoTotemAlertModule(){super("Totem Alert","Warns if your offhand has no totem while one is in the hotbar.",Category.PLAYER,GLFW.GLFW_KEY_UNKNOWN);}
 @Override public void onTick(){MinecraftClient c=MinecraftClient.getInstance();if(c.player==null)return;if(++ticks<40)return;ticks=0;if(c.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING))return;for(int i=0;i<9;i++)if(c.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)){c.player.sendMessage(Text.literal("§dNOVA §7Totem available in hotbar — offhand is empty."),true);break;}}
}