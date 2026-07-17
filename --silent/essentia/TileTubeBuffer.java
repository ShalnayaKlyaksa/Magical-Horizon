package thaumcraft.common.tiles;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.TileThaumcraft;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.aspects.IAspectContainer;
import thaumcraft.api.aspects.IEssentiaTransport;
import thaumcraft.api.wands.IWandable;
import thaumcraft.codechicken.lib.raytracer.IndexedCuboid6;
import thaumcraft.codechicken.lib.raytracer.RayTracer;
import thaumcraft.codechicken.lib.vec.Cuboid6;

public class TileTubeBuffer extends TileThaumcraft implements IAspectContainer, IEssentiaTransport, IWandable {
   public AspectList aspects = new AspectList();
   public final int MAXAMOUNT = 8;
   public boolean[] openSides = new boolean[]{true, true, true, true, true, true};
   public byte[] chokedSides = new byte[]{0, 0, 0, 0, 0, 0};
   int count = 0;
   int bellows = -1;

   public boolean canUpdate() {
      return true;
   }

   public void readCustomNBT(NBTTagCompound nbttagcompound) {
      this.aspects.readFromNBT(nbttagcompound);
      byte[] sides = nbttagcompound.func_74770_j("open");
      if (sides != null && sides.length == 6) {
         for (int a = 0; a < 6; a++) {
            this.openSides[a] = sides[a] == 1;
         }
      }

      this.chokedSides = nbttagcompound.func_74770_j("choke");
      if (this.chokedSides == null || this.chokedSides.length < 6) {
         this.chokedSides = new byte[]{0, 0, 0, 0, 0, 0};
      }
   }

   public void writeCustomNBT(NBTTagCompound nbttagcompound) {
      this.aspects.writeToNBT(nbttagcompound);
      byte[] sides = new byte[6];

      for (int a = 0; a < 6; a++) {
         sides[a] = (byte)(this.openSides[a] ? 1 : 0);
      }

      nbttagcompound.func_74773_a("open", sides);
      nbttagcompound.func_74773_a("choke", this.chokedSides);
   }

   public AspectList getAspects() {
      return this.aspects;
   }

   public void setAspects(AspectList aspects) {
   }

   public int addToContainer(Aspect tt, int am) {
      if (am != 1) {
         return am;
      } else if (this.aspects.visSize() < 8) {
         this.aspects.add(tt, am);
         this.func_70296_d();
         this.field_145850_b.func_147471_g(this.field_145851_c, this.field_145848_d, this.field_145849_e);
         return 0;
      } else {
         return am;
      }
   }

   public boolean takeFromContainer(Aspect tt, int am) {
      if (this.aspects.getAmount(tt) >= am) {
         this.aspects.remove(tt, am);
         this.func_70296_d();
         this.field_145850_b.func_147471_g(this.field_145851_c, this.field_145848_d, this.field_145849_e);
         return true;
      } else {
         return false;
      }
   }

   public boolean takeFromContainer(AspectList ot) {
      return false;
   }

   public boolean doesContainerContainAmount(Aspect tag, int amt) {
      return this.aspects.getAmount(tag) >= amt;
   }

   public boolean doesContainerContain(AspectList ot) {
      return false;
   }

   public int containerContains(Aspect tag) {
      return this.aspects.getAmount(tag);
   }

   public boolean doesContainerAccept(Aspect tag) {
      return true;
   }

   public boolean isConnectable(ForgeDirection face) {
      return this.openSides[face.ordinal()];
   }

   public boolean canInputFrom(ForgeDirection face) {
      return this.openSides[face.ordinal()];
   }

   public boolean canOutputTo(ForgeDirection face) {
      return this.openSides[face.ordinal()];
   }

   public void setSuction(Aspect aspect, int amount) {
   }

   public boolean renderExtendedTube() {
      return false;
   }

   public int getMinimumSuction() {
      return 0;
   }

   public Aspect getSuctionType(ForgeDirection loc) {
      return null;
   }

   public int getSuctionAmount(ForgeDirection loc) {
      return this.chokedSides[loc.ordinal()] == 2 ? 0 : (this.bellows > 0 && this.chokedSides[loc.ordinal()] != 1 ? this.bellows * 32 : 1);
   }

   public Aspect getEssentiaType(ForgeDirection loc) {
      return this.aspects.size() > 0 ? this.aspects.getAspects()[this.field_145850_b.field_73012_v.nextInt(this.aspects.getAspects().length)] : null;
   }

   public int getEssentiaAmount(ForgeDirection loc) {
      return this.aspects.visSize();
   }

   public int takeEssentia(Aspect aspect, int amount, ForgeDirection face) {
      if (!this.canOutputTo(face)) {
         return 0;
      } else {
         TileEntity te = null;
         IEssentiaTransport ic = null;
         int suction = 0;
         te = ThaumcraftApiHelper.getConnectableTile(this.field_145850_b, this.field_145851_c, this.field_145848_d, this.field_145849_e, face);
         if (te != null) {
            ic = (IEssentiaTransport)te;
            suction = ic.getSuctionAmount(face.getOpposite());
         }

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (this.canOutputTo(dir) && dir != face) {
               te = ThaumcraftApiHelper.getConnectableTile(this.field_145850_b, this.field_145851_c, this.field_145848_d, this.field_145849_e, dir);
               if (te != null) {
                  ic = (IEssentiaTransport)te;
                  int sa = ic.getSuctionAmount(dir.getOpposite());
                  Aspect su = ic.getSuctionType(dir.getOpposite());
                  if ((su == aspect || su == null) && suction < sa && this.getSuctionAmount(dir) < sa) {
                     return 0;
                  }
               }
            }
         }

         if (amount > this.aspects.getAmount(aspect)) {
            amount = this.aspects.getAmount(aspect);
         }

         return this.takeFromContainer(aspect, amount) ? amount : 0;
      }
   }

   public int addEssentia(Aspect aspect, int amount, ForgeDirection face) {
      return this.canInputFrom(face) ? amount - this.addToContainer(aspect, amount) : 0;
   }

   public void func_145845_h() {
      this.count++;
      if (this.bellows < 0 || this.count % 20 == 0) {
         this.getBellows();
      }

      if (!this.field_145850_b.field_72995_K && this.count % 5 == 0 && this.aspects.visSize() < 8) {
         this.fillBuffer();
      }
   }

   void fillBuffer() {
      TileEntity te = null;
      IEssentiaTransport ic = null;

      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         te = ThaumcraftApiHelper.getConnectableTile(this.field_145850_b, this.field_145851_c, this.field_145848_d, this.field_145849_e, dir);
         if (te != null) {
            ic = (IEssentiaTransport)te;
            if (ic.getEssentiaAmount(dir.getOpposite()) > 0
               && ic.getSuctionAmount(dir.getOpposite()) < this.getSuctionAmount(dir)
               && this.getSuctionAmount(dir) >= ic.getMinimumSuction()) {
               Aspect ta = ic.getEssentiaType(dir.getOpposite());
               this.addToContainer(ta, ic.takeEssentia(ta, 1, dir.getOpposite()));
               return;
            }
         }
      }
   }

   public void getBellows() {
      this.bellows = TileBellows.getBellows(this.field_145850_b, this.field_145851_c, this.field_145848_d, this.field_145849_e, ForgeDirection.VALID_DIRECTIONS);
   }

   public int onWandRightClick(World world, ItemStack wandstack, EntityPlayer player, int x, int y, int z, int side, int md) {
      MovingObjectPosition hit = RayTracer.retraceBlock(world, player, x, y, z);
      if (hit == null) {
         return 0;
      } else {
         if (hit.subHit >= 0 && hit.subHit < 6) {
            player.func_71038_i();
            if (player.func_70093_af()) {
               player.field_70170_p.func_72980_b(x + 0.5, y + 0.5, z + 0.5, "thaumcraft:squeek", 0.6F, 1.1F + world.field_73012_v.nextFloat() * 0.2F, false);
               if (!this.field_145850_b.field_72995_K) {
                  this.chokedSides[hit.subHit]++;
                  if (this.chokedSides[hit.subHit] > 2) {
                     this.chokedSides[hit.subHit] = 0;
                  }

                  this.func_70296_d();
                  world.func_147471_g(x, y, z);
               }
            } else {
               player.field_70170_p
                  .func_72980_b(x + 0.5, y + 0.5, z + 0.5, "thaumcraft:tool", 0.5F, 0.9F + player.field_70170_p.field_73012_v.nextFloat() * 0.2F, false);
               this.openSides[hit.subHit] = !this.openSides[hit.subHit];
               ForgeDirection dir = ForgeDirection.getOrientation(hit.subHit);
               TileEntity tile = this.field_145850_b
                  .func_147438_o(this.field_145851_c + dir.offsetX, this.field_145848_d + dir.offsetY, this.field_145849_e + dir.offsetZ);
               if (tile != null && tile instanceof TileTube) {
                  ((TileTube)tile).openSides[dir.getOpposite().ordinal()] = this.openSides[hit.subHit];
                  world.func_147471_g(this.field_145851_c + dir.offsetX, this.field_145848_d + dir.offsetY, this.field_145849_e + dir.offsetZ);
                  tile.func_70296_d();
               }

               if (tile != null && tile instanceof TileTubeBuffer) {
                  ((TileTubeBuffer)tile).openSides[dir.getOpposite().ordinal()] = this.openSides[hit.subHit];
                  world.func_147471_g(this.field_145851_c + dir.offsetX, this.field_145848_d + dir.offsetY, this.field_145849_e + dir.offsetZ);
                  tile.func_70296_d();
               }

               this.func_70296_d();
               world.func_147471_g(x, y, z);
            }
         }

         return 0;
      }
   }

   public ItemStack onWandRightClick(World world, ItemStack wandstack, EntityPlayer player) {
      return null;
   }

   public void onUsingWandTick(ItemStack wandstack, EntityPlayer player, int count) {
   }

   public void onWandStoppedUsing(ItemStack wandstack, World world, EntityPlayer player, int count) {
   }

   public MovingObjectPosition rayTrace(World world, Vec3 vec3d, Vec3 vec3d1, MovingObjectPosition fullblock) {
      return fullblock;
   }

   private boolean canConnectSide(int side) {
      ForgeDirection dir = ForgeDirection.getOrientation(side);
      TileEntity tile = this.field_145850_b
         .func_147438_o(this.field_145851_c + dir.offsetX, this.field_145848_d + dir.offsetY, this.field_145849_e + dir.offsetZ);
      return tile != null && tile instanceof IEssentiaTransport;
   }

   public void addTraceableCuboids(List<IndexedCuboid6> cuboids) {
      float min = 0.42F;
      float max = 0.58F;
      if (this.canConnectSide(0)) {
         cuboids.add(
            new IndexedCuboid6(
               0,
               new Cuboid6(
                  this.field_145851_c + min,
                  this.field_145848_d,
                  this.field_145849_e + min,
                  this.field_145851_c + max,
                  this.field_145848_d + 0.5,
                  this.field_145849_e + max
               )
            )
         );
      }

      if (this.canConnectSide(1)) {
         cuboids.add(
            new IndexedCuboid6(
               1,
               new Cuboid6(
                  this.field_145851_c + min,
                  this.field_145848_d + 0.5,
                  this.field_145849_e + min,
                  this.field_145851_c + max,
                  this.field_145848_d + 1,
                  this.field_145849_e + max
               )
            )
         );
      }

      if (this.canConnectSide(2)) {
         cuboids.add(
            new IndexedCuboid6(
               2,
               new Cuboid6(
                  this.field_145851_c + min,
                  this.field_145848_d + min,
                  this.field_145849_e,
                  this.field_145851_c + max,
                  this.field_145848_d + max,
                  this.field_145849_e + 0.5
               )
            )
         );
      }

      if (this.canConnectSide(3)) {
         cuboids.add(
            new IndexedCuboid6(
               3,
               new Cuboid6(
                  this.field_145851_c + min,
                  this.field_145848_d + min,
                  this.field_145849_e + 0.5,
                  this.field_145851_c + max,
                  this.field_145848_d + max,
                  this.field_145849_e + 1
               )
            )
         );
      }

      if (this.canConnectSide(4)) {
         cuboids.add(
            new IndexedCuboid6(
               4,
               new Cuboid6(
                  this.field_145851_c,
                  this.field_145848_d + min,
                  this.field_145849_e + min,
                  this.field_145851_c + 0.5,
                  this.field_145848_d + max,
                  this.field_145849_e + max
               )
            )
         );
      }

      if (this.canConnectSide(5)) {
         cuboids.add(
            new IndexedCuboid6(
               5,
               new Cuboid6(
                  this.field_145851_c + 0.5,
                  this.field_145848_d + min,
                  this.field_145849_e + min,
                  this.field_145851_c + 1,
                  this.field_145848_d + max,
                  this.field_145849_e + max
               )
            )
         );
      }

      cuboids.add(
         new IndexedCuboid6(
            6,
            new Cuboid6(
               this.field_145851_c + 0.25F,
               this.field_145848_d + 0.25F,
               this.field_145849_e + 0.25F,
               this.field_145851_c + 0.75F,
               this.field_145848_d + 0.75F,
               this.field_145849_e + 0.75F
            )
         )
      );
   }
}
