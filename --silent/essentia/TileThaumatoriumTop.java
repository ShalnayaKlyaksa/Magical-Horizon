package thaumcraft.common.tiles;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import thaumcraft.api.TileThaumcraft;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.aspects.IAspectContainer;
import thaumcraft.api.aspects.IEssentiaTransport;

public class TileThaumatoriumTop extends TileThaumcraft implements IAspectContainer, IEssentiaTransport, ISidedInventory {
   public TileThaumatorium thaumatorium = null;

   public boolean canUpdate() {
      return true;
   }

   public void func_145845_h() {
      if (this.thaumatorium == null) {
         TileEntity tile = this.field_145850_b.func_147438_o(this.field_145851_c, this.field_145848_d - 1, this.field_145849_e);
         if (tile != null && tile instanceof TileThaumatorium) {
            this.thaumatorium = (TileThaumatorium)tile;
            this.field_145850_b.func_147444_c(this.field_145851_c, this.field_145848_d, this.field_145849_e, this.func_145838_q());
            this.field_145850_b.func_147471_g(this.field_145851_c, this.field_145848_d, this.field_145849_e);
            this.func_70296_d();
         } else {
            this.field_145850_b.func_72921_c(this.field_145851_c, this.field_145848_d, this.field_145849_e, 9, 3);
         }
      }
   }

   public int addToContainer(Aspect tt, int am) {
      return this.thaumatorium == null ? am : this.thaumatorium.addToContainer(tt, am);
   }

   public boolean takeFromContainer(Aspect tt, int am) {
      return this.thaumatorium == null ? false : this.thaumatorium.takeFromContainer(tt, am);
   }

   public boolean takeFromContainer(AspectList ot) {
      return false;
   }

   public boolean doesContainerContain(AspectList ot) {
      return false;
   }

   public boolean doesContainerContainAmount(Aspect tt, int am) {
      return this.thaumatorium == null ? false : this.thaumatorium.doesContainerContainAmount(tt, am);
   }

   public int containerContains(Aspect tt) {
      return this.thaumatorium == null ? 0 : this.thaumatorium.containerContains(tt);
   }

   public boolean doesContainerAccept(Aspect tag) {
      return true;
   }

   public boolean isConnectable(ForgeDirection face) {
      return this.thaumatorium == null ? false : this.thaumatorium.isConnectable(face);
   }

   public boolean canInputFrom(ForgeDirection face) {
      return this.thaumatorium == null ? false : this.thaumatorium.canInputFrom(face);
   }

   public boolean canOutputTo(ForgeDirection face) {
      return false;
   }

   public void setSuction(Aspect aspect, int amount) {
      if (this.thaumatorium != null) {
         this.thaumatorium.setSuction(aspect, amount);
      }
   }

   public Aspect getSuctionType(ForgeDirection loc) {
      return this.thaumatorium == null ? null : this.thaumatorium.getSuctionType(loc);
   }

   public int getSuctionAmount(ForgeDirection loc) {
      return this.thaumatorium == null ? 0 : this.thaumatorium.getSuctionAmount(loc);
   }

   public Aspect getEssentiaType(ForgeDirection loc) {
      return null;
   }

   public int getEssentiaAmount(ForgeDirection loc) {
      return 0;
   }

   public int takeEssentia(Aspect aspect, int amount, ForgeDirection face) {
      return this.thaumatorium == null ? 0 : this.thaumatorium.takeEssentia(aspect, amount, face);
   }

   public int addEssentia(Aspect aspect, int amount, ForgeDirection face) {
      return this.thaumatorium == null ? 0 : this.thaumatorium.addEssentia(aspect, amount, face);
   }

   public int getMinimumSuction() {
      return 0;
   }

   public boolean renderExtendedTube() {
      return false;
   }

   public AspectList getAspects() {
      return this.thaumatorium == null ? null : this.thaumatorium.essentia;
   }

   public void setAspects(AspectList aspects) {
      if (this.thaumatorium != null) {
         this.thaumatorium.setAspects(aspects);
      }
   }

   public int func_70302_i_() {
      return 1;
   }

   public ItemStack func_70301_a(int par1) {
      return this.thaumatorium == null ? null : this.thaumatorium.func_70301_a(par1);
   }

   public ItemStack func_70298_a(int par1, int par2) {
      return this.thaumatorium == null ? null : this.thaumatorium.func_70298_a(par1, par2);
   }

   public ItemStack func_70304_b(int par1) {
      return this.thaumatorium == null ? null : this.thaumatorium.func_70304_b(par1);
   }

   public void func_70299_a(int par1, ItemStack par2ItemStack) {
      if (this.thaumatorium != null) {
         this.thaumatorium.func_70299_a(par1, par2ItemStack);
      }
   }

   public String func_145825_b() {
      return "container.alchemyfurnace";
   }

   public boolean func_145818_k_() {
      return false;
   }

   public int func_70297_j_() {
      return 64;
   }

   public boolean func_70300_a(EntityPlayer par1EntityPlayer) {
      return this.field_145850_b.func_147438_o(this.field_145851_c, this.field_145848_d, this.field_145849_e) != this
         ? false
         : par1EntityPlayer.func_70092_e(this.field_145851_c + 0.5, this.field_145848_d + 0.5, this.field_145849_e + 0.5) <= 64.0;
   }

   public void func_70295_k_() {
   }

   public void func_70305_f() {
   }

   public boolean func_94041_b(int par1, ItemStack par2ItemStack) {
      return true;
   }

   public int[] func_94128_d(int par1) {
      return new int[]{0};
   }

   public boolean func_102007_a(int par1, ItemStack par2ItemStack, int par3) {
      return true;
   }

   public boolean func_102008_b(int par1, ItemStack par2ItemStack, int par3) {
      return true;
   }
}
