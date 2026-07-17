package thaumcraft.common.tiles;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.codechicken.lib.raytracer.RayTracer;

public class TileTubeValve extends TileTube {
   public boolean allowFlow = true;
   boolean wasPoweredLastTick = false;
   public float rotation = 0.0F;

   public void func_145845_h() {
      if (!this.field_145850_b.field_72995_K && this.count % 5 == 0) {
         boolean gettingPower = this.gettingPower();
         if (this.wasPoweredLastTick && !gettingPower && !this.allowFlow) {
            this.allowFlow = true;
            this.field_145850_b
               .func_72908_a(
                  this.field_145851_c + 0.5,
                  this.field_145848_d + 0.5,
                  this.field_145849_e + 0.5,
                  "thaumcraft:squeek",
                  0.7F,
                  0.9F + this.field_145850_b.field_73012_v.nextFloat() * 0.2F
               );
            this.field_145850_b.func_147471_g(this.field_145851_c, this.field_145848_d, this.field_145849_e);
            this.func_70296_d();
         }

         if (!this.wasPoweredLastTick && gettingPower && this.allowFlow) {
            this.allowFlow = false;
            this.field_145850_b
               .func_72908_a(
                  this.field_145851_c + 0.5,
                  this.field_145848_d + 0.5,
                  this.field_145849_e + 0.5,
                  "thaumcraft:squeek",
                  0.7F,
                  0.9F + this.field_145850_b.field_73012_v.nextFloat() * 0.2F
               );
            this.field_145850_b.func_147471_g(this.field_145851_c, this.field_145848_d, this.field_145849_e);
            this.func_70296_d();
         }

         this.wasPoweredLastTick = gettingPower;
      }

      if (this.field_145850_b.field_72995_K) {
         if (!this.allowFlow && this.rotation < 360.0F) {
            this.rotation += 20.0F;
         } else if (this.allowFlow && this.rotation > 0.0F) {
            this.rotation -= 20.0F;
         }
      }

      super.func_145845_h();
   }

   public int onWandRightClick(World world, ItemStack wandstack, EntityPlayer player, int x, int y, int z, int side, int md) {
      MovingObjectPosition hit = RayTracer.retraceBlock(world, player, x, y, z);
      if (hit == null) {
         return 0;
      } else {
         if (hit.subHit >= 0 && hit.subHit < 6) {
            player.field_70170_p
               .func_72980_b(x + 0.5, y + 0.5, z + 0.5, "thaumcraft:tool", 0.5F, 0.9F + player.field_70170_p.field_73012_v.nextFloat() * 0.2F, false);
            player.func_71038_i();
            this.func_70296_d();
            world.func_147471_g(x, y, z);
            this.openSides[hit.subHit] = !this.openSides[hit.subHit];
            ForgeDirection dir = ForgeDirection.getOrientation(hit.subHit);
            TileEntity tile = this.field_145850_b
               .func_147438_o(this.field_145851_c + dir.offsetX, this.field_145848_d + dir.offsetY, this.field_145849_e + dir.offsetZ);
            if (tile != null && tile instanceof TileTube) {
               ((TileTube)tile).openSides[dir.getOpposite().ordinal()] = this.openSides[hit.subHit];
               world.func_147471_g(this.field_145851_c + dir.offsetX, this.field_145848_d + dir.offsetY, this.field_145849_e + dir.offsetZ);
               tile.func_70296_d();
            }
         }

         if (hit.subHit == 6) {
            player.field_70170_p
               .func_72980_b(x + 0.5, y + 0.5, z + 0.5, "thaumcraft:tool", 0.5F, 0.9F + player.field_70170_p.field_73012_v.nextFloat() * 0.2F, false);
            player.func_71038_i();
            int a = this.facing.ordinal();
            this.func_70296_d();

            while (++a < 20) {
               if (!this.canConnectSide(ForgeDirection.getOrientation(a % 6).ordinal())) {
                  a %= 6;
                  this.facing = ForgeDirection.getOrientation(a);
                  world.func_147471_g(x, y, z);
                  break;
               }
            }
         }

         return 0;
      }
   }

   public void readCustomNBT(NBTTagCompound nbttagcompound) {
      super.readCustomNBT(nbttagcompound);
      this.allowFlow = nbttagcompound.func_74767_n("flow");
      this.wasPoweredLastTick = nbttagcompound.func_74767_n("hadpower");
   }

   public void writeCustomNBT(NBTTagCompound nbttagcompound) {
      super.writeCustomNBT(nbttagcompound);
      nbttagcompound.func_74757_a("flow", this.allowFlow);
      nbttagcompound.func_74757_a("hadpower", this.wasPoweredLastTick);
   }

   public boolean isConnectable(ForgeDirection face) {
      return face != this.facing && super.isConnectable(face);
   }

   public void setSuction(Aspect aspect, int amount) {
      if (this.allowFlow) {
         super.setSuction(aspect, amount);
      }
   }

   public boolean gettingPower() {
      return this.field_145850_b.func_72864_z(this.field_145851_c, this.field_145848_d, this.field_145849_e);
   }
}
