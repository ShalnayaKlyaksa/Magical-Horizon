package thaumcraft.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import thaumcraft.common.items.wands.ItemWandCasting;
import thaumcraft.common.lib.crafting.ThaumcraftCraftingManager;
import thaumcraft.common.tiles.TileArcaneWorkbench;

public class ContainerArcaneWorkbench extends Container {
   private TileArcaneWorkbench tileEntity;
   private InventoryPlayer ip;

   public ContainerArcaneWorkbench(InventoryPlayer par1InventoryPlayer, TileArcaneWorkbench e) {
      this.tileEntity = e;
      this.tileEntity.eventHandler = this;
      this.ip = par1InventoryPlayer;
      this.func_75146_a(new SlotCraftingArcaneWorkbench(par1InventoryPlayer.field_70458_d, this.tileEntity, this.tileEntity, 9, 160, 64));
      this.func_75146_a(new SlotLimitedByWand(this.tileEntity, 10, 160, 24));

      for (int var6 = 0; var6 < 3; var6++) {
         for (int var7 = 0; var7 < 3; var7++) {
            this.func_75146_a(new Slot(this.tileEntity, var7 + var6 * 3, 40 + var7 * 24, 40 + var6 * 24));
         }
      }

      for (int var5 = 0; var5 < 3; var5++) {
         for (int var7 = 0; var7 < 9; var7++) {
            this.func_75146_a(new Slot(par1InventoryPlayer, var7 + var5 * 9 + 9, 16 + var7 * 18, 151 + var5 * 18));
         }
      }

      for (int var61 = 0; var61 < 9; var61++) {
         this.func_75146_a(new Slot(par1InventoryPlayer, var61, 16 + var61 * 18, 209));
      }

      this.func_75130_a(this.tileEntity);
   }

   public void func_75130_a(IInventory par1IInventory) {
      InventoryCrafting ic = new InventoryCrafting(new ContainerDummy(), 3, 3);

      for (int a = 0; a < 9; a++) {
         ic.func_70299_a(a, this.tileEntity.func_70301_a(a));
      }

      this.tileEntity.setInventorySlotContentsSoftly(9, CraftingManager.func_77594_a().func_82787_a(ic, this.tileEntity.func_145831_w()));
      if (this.tileEntity.func_70301_a(9) == null
         && this.tileEntity.func_70301_a(10) != null
         && this.tileEntity.func_70301_a(10).func_77973_b() instanceof ItemWandCasting) {
         ItemWandCasting wand = (ItemWandCasting)this.tileEntity.func_70301_a(10).func_77973_b();
         if (wand.consumeAllVisCrafting(
            this.tileEntity.func_70301_a(10),
            this.ip.field_70458_d,
            ThaumcraftCraftingManager.findMatchingArcaneRecipeAspects(this.tileEntity, this.ip.field_70458_d),
            false
         )) {
            this.tileEntity.setInventorySlotContentsSoftly(9, ThaumcraftCraftingManager.findMatchingArcaneRecipe(this.tileEntity, this.ip.field_70458_d));
         }
      }
   }

   public void func_75134_a(EntityPlayer par1EntityPlayer) {
      super.func_75134_a(par1EntityPlayer);
      if (!this.tileEntity.func_145831_w().field_72995_K) {
         this.tileEntity.eventHandler = null;
      }
   }

   public boolean func_75145_c(EntityPlayer par1EntityPlayer) {
      return this.tileEntity.func_145831_w().func_147438_o(this.tileEntity.field_145851_c, this.tileEntity.field_145848_d, this.tileEntity.field_145849_e)
            != this.tileEntity
         ? false
         : par1EntityPlayer.func_70092_e(this.tileEntity.field_145851_c + 0.5, this.tileEntity.field_145848_d + 0.5, this.tileEntity.field_145849_e + 0.5)
            <= 64.0;
   }

   public ItemStack func_82846_b(EntityPlayer par1EntityPlayer, int par1) {
      ItemStack var2x = null;
      Slot var3 = (Slot)this.field_75151_b.get(par1);
      if (var3 != null && var3.func_75216_d()) {
         ItemStack var4 = var3.func_75211_c();
         var2x = var4.func_77946_l();
         if (par1 == 0) {
            if (!this.func_75135_a(var4, 11, 47, true)) {
               return null;
            }

            var3.func_75220_a(var4, var2x);
         } else if (par1 >= 11 && par1 < 38) {
            if (var4.func_77973_b() instanceof ItemWandCasting && !((ItemWandCasting)var4.func_77973_b()).isStaff(var4)) {
               if (!this.func_75135_a(var4, 1, 2, false)) {
                  return null;
               }

               var3.func_75220_a(var4, var2x);
            } else if (!this.func_75135_a(var4, 38, 47, false)) {
               return null;
            }
         } else if (par1 >= 38 && par1 < 47) {
            if (var4.func_77973_b() instanceof ItemWandCasting && !((ItemWandCasting)var4.func_77973_b()).isStaff(var4)) {
               if (!this.func_75135_a(var4, 1, 2, false)) {
                  return null;
               }

               var3.func_75220_a(var4, var2x);
            } else if (!this.func_75135_a(var4, 11, 38, false)) {
               return null;
            }
         } else if (!this.func_75135_a(var4, 11, 47, false)) {
            return null;
         }

         if (var4.field_77994_a == 0) {
            var3.func_75215_d((ItemStack)null);
         } else {
            var3.func_75218_e();
         }

         if (var4.field_77994_a == var2x.field_77994_a) {
            return null;
         }

         var3.func_82870_a(this.ip.field_70458_d, var4);
      }

      return var2x;
   }

   public ItemStack func_75144_a(int par1, int par2, int par3, EntityPlayer par4EntityPlayer) {
      if (par3 == 4) {
         int var5 = 1;
         return super.func_75144_a(par1, var5, par3, par4EntityPlayer);
      } else {
         if ((par1 == 0 || par1 == 1) && par2 > 0) {
            par2 = 0;
         }

         return super.func_75144_a(par1, par2, par3, par4EntityPlayer);
      }
   }

   public boolean func_94530_a(ItemStack par1ItemStack, Slot par2Slot) {
      return par2Slot.field_75224_c != this.tileEntity && super.func_94530_a(par1ItemStack, par2Slot);
   }
}
