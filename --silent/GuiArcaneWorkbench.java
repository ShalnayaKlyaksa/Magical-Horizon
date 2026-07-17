package thaumcraft.client.gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.client.lib.UtilsFX;
import thaumcraft.common.container.ContainerArcaneWorkbench;
import thaumcraft.common.items.wands.ItemWandCasting;
import thaumcraft.common.lib.crafting.ThaumcraftCraftingManager;
import thaumcraft.common.tiles.TileArcaneWorkbench;

@SideOnly(Side.CLIENT)
public class GuiArcaneWorkbench extends GuiContainer {
   private TileArcaneWorkbench tileEntity;
   private InventoryPlayer ip;
   private int[][] aspectLocs = new int[][]{{72, 21}, {24, 43}, {24, 102}, {72, 124}, {120, 102}, {120, 43}};
   ArrayList<Aspect> primals = Aspect.getPrimalAspects();

   public GuiArcaneWorkbench(InventoryPlayer par1InventoryPlayer, TileArcaneWorkbench e) {
      super(new ContainerArcaneWorkbench(par1InventoryPlayer, e));
      this.tileEntity = e;
      this.ip = par1InventoryPlayer;
      this.field_147000_g = 234;
      this.field_146999_f = 190;
   }

   protected void drawGuiContainerForegroundLayer() {
   }

   protected void func_146976_a(float par1, int par2, int par3) {
      UtilsFX.bindTexture("textures/gui/gui_arcaneworkbench.png");
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3042);
      int var5 = (this.field_146294_l - this.field_146999_f) / 2;
      int var6 = (this.field_146295_m - this.field_147000_g) / 2;
      this.func_73729_b(var5, var6, 0, 0, this.field_146999_f, this.field_147000_g);
      GL11.glDisable(3042);
      ItemWandCasting wand = null;
      if (this.tileEntity.func_70301_a(10) != null && this.tileEntity.func_70301_a(10).func_77973_b() instanceof ItemWandCasting) {
         wand = (ItemWandCasting)this.tileEntity.func_70301_a(10).func_77973_b();
      }

      AspectList cost = null;
      if (ThaumcraftCraftingManager.findMatchingArcaneRecipe(this.tileEntity, this.ip.field_70458_d) != null) {
         cost = ThaumcraftCraftingManager.findMatchingArcaneRecipeAspects(this.tileEntity, this.ip.field_70458_d);
         int count = 0;

         for (Aspect primal : this.primals) {
            float amt = cost.getAmount(primal);
            if (cost.getAmount(primal) > 0) {
               float alpha = 0.5F + (MathHelper.func_76126_a((this.ip.field_70458_d.field_70173_aa + count * 10) / 2.0F) * 0.2F - 0.2F);
               if (wand != null) {
                  amt *= wand.getConsumptionModifier(this.tileEntity.func_70301_a(10), this.ip.field_70458_d, primal, true);
                  if (amt * 100.0F <= wand.getVis(this.tileEntity.func_70301_a(10), primal)) {
                     alpha = 1.0F;
                  }
               }

               UtilsFX.drawTag(
                  var5 + this.aspectLocs[count][0] - 8, var6 + this.aspectLocs[count][1] - 8, primal, amt, 0, this.field_73735_i, 771, alpha, false
               );
            }

            if (++count > 5) {
               break;
            }
         }
      }

      if (wand != null && cost != null && !wand.consumeAllVisCrafting(this.tileEntity.func_70301_a(10), this.ip.field_70458_d, cost, false)) {
         GL11.glPushMatrix();
         float var40 = 0.33F;
         GL11.glColor4f(var40, var40, var40, 0.66F);
         field_146296_j.field_77024_a = false;
         GL11.glEnable(2896);
         GL11.glEnable(2884);
         GL11.glEnable(3042);
         field_146296_j.func_82406_b(
            this.field_146297_k.field_71466_p,
            this.field_146297_k.field_71446_o,
            ThaumcraftCraftingManager.findMatchingArcaneRecipe(this.tileEntity, this.ip.field_70458_d),
            var5 + 160,
            var6 + 64
         );
         field_146296_j.func_77021_b(
            this.field_146297_k.field_71466_p,
            this.field_146297_k.field_71446_o,
            ThaumcraftCraftingManager.findMatchingArcaneRecipe(this.tileEntity, this.ip.field_70458_d),
            var5 + 160,
            var6 + 64
         );
         field_146296_j.field_77024_a = true;
         GL11.glDisable(3042);
         GL11.glDisable(2896);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(var5 + 168, var6 + 46, 0.0F);
         GL11.glScalef(0.5F, 0.5F, 0.0F);
         String text = "Insufficient vis";
         int ll = this.field_146289_q.func_78256_a(text) / 2;
         this.field_146289_q.func_78276_b(text, -ll, 0, 15625838);
         GL11.glScalef(1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }
   }
}
