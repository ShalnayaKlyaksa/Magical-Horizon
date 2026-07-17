package thaumcraft.client.renderers.block;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;
import thaumcraft.client.renderers.block.BlockMetalDeviceRenderer.1;
import thaumcraft.common.blocks.BlockMetalDevice;
import thaumcraft.common.config.ConfigBlocks;
import thaumcraft.common.tiles.TileAlembic;
import thaumcraft.common.tiles.TileBrainbox;
import thaumcraft.common.tiles.TileCrucible;
import thaumcraft.common.tiles.TileMagicWorkbenchCharger;
import thaumcraft.common.tiles.TileVisRelay;

public class BlockMetalDeviceRenderer extends BlockRenderer implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      if (metadata == 0 || metadata == 6) {
         block.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         renderer.func_147775_a(block);
         drawFaces(
            renderer,
            block,
            ((BlockMetalDevice)block).icon[2],
            ((BlockMetalDevice)block).icon[4],
            ((BlockMetalDevice)block).icon[3],
            ((BlockMetalDevice)block).icon[3],
            ((BlockMetalDevice)block).icon[3],
            ((BlockMetalDevice)block).icon[3],
            true
         );
      } else if (metadata == 1) {
         GL11.glTranslatef(-0.5F, 0.0F, -0.5F);
         TileEntityRendererDispatcher.field_147556_a.func_147549_a(new TileAlembic(), 0.0, 0.0, 0.0, 0.0F);
         GL11.glEnable(32826);
      } else if (metadata == 5) {
         GL11.glTranslatef(0.0F, -0.3F, 0.0F);
         block.func_149676_a(0.0F, 0.8125F, 0.0F, 1.0F, 1.0F, 1.0F);
         renderer.func_147775_a(block);
         drawFaces(renderer, block, ((BlockMetalDevice)block).icon[8], false);
         drawFaces(renderer, block, ((BlockMetalDevice)block).icon[9], false);
      } else if (metadata == 7) {
         block.func_149676_a(W4, W2, W4, W12, W14, W12);
         renderer.func_147775_a(block);
         drawFaces(
            renderer,
            block,
            ((BlockMetalDevice)block).icon[11],
            ((BlockMetalDevice)block).icon[11],
            ((BlockMetalDevice)block).icon[10],
            ((BlockMetalDevice)block).icon[10],
            ((BlockMetalDevice)block).icon[10],
            ((BlockMetalDevice)block).icon[10],
            true
         );
      } else if (metadata == 8) {
         block.func_149676_a(W4, W2, W4, W12, W14, W12);
         renderer.func_147775_a(block);
         drawFaces(
            renderer,
            block,
            ((BlockMetalDevice)block).icon[13],
            ((BlockMetalDevice)block).icon[13],
            ((BlockMetalDevice)block).icon[12],
            ((BlockMetalDevice)block).icon[12],
            ((BlockMetalDevice)block).icon[12],
            ((BlockMetalDevice)block).icon[12],
            true
         );
      } else if (metadata == 9) {
         block.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         renderer.func_147775_a(block);
         drawFaces(renderer, block, ((BlockMetalDevice)block).icon[16], true);
      } else if (metadata == 3) {
         block.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         renderer.func_147775_a(block);
         drawFaces(renderer, block, ((BlockMetalDevice)block).icon[22], true);
      } else if (metadata == 12) {
         block.func_149676_a(W3, W3, W3, W13, W13, W13);
         renderer.func_147775_a(block);
         drawFaces(renderer, block, ((BlockMetalDevice)block).icon[17], true);
      } else if (metadata == 13) {
         block.func_149676_a(W4, W2, W4, W12, W14, W12);
         renderer.func_147775_a(block);
         drawFaces(
            renderer,
            block,
            ((BlockMetalDevice)block).icon[19],
            ((BlockMetalDevice)block).icon[19],
            ((BlockMetalDevice)block).icon[18],
            ((BlockMetalDevice)block).icon[18],
            ((BlockMetalDevice)block).icon[18],
            ((BlockMetalDevice)block).icon[18],
            true
         );
      } else if (metadata == 14) {
         GL11.glPushMatrix();
         GL11.glScaled(1.5, 1.5, 1.5);
         GL11.glTranslatef(-0.5F, -0.25F, -0.5F);
         TileEntityRendererDispatcher.field_147556_a.func_147549_a(new TileVisRelay(), 0.0, 0.0, 0.0, 0.0F);
         GL11.glEnable(32826);
         GL11.glPopMatrix();
      } else if (metadata == 2) {
         GL11.glPushMatrix();
         GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
         TileEntityRendererDispatcher.field_147556_a.func_147549_a(new TileMagicWorkbenchCharger(), 0.0, 0.0, 0.0, 0.0F);
         GL11.glEnable(32826);
         GL11.glPopMatrix();
      }
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      int metadata = world.func_72805_g(x, y, z);
      if (metadata == 0) {
         block.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         renderer.func_147775_a(block);
         renderer.func_147784_q(block, x, y, z);
         IIcon innerSide = ((BlockMetalDevice)block).icon[5];
         IIcon bottom = ((BlockMetalDevice)block).icon[6];
         float f5 = 0.123F;
         TileEntity te = world.func_147438_o(x, y, z);
         if (te != null && te instanceof TileCrucible && ((TileCrucible)te).aspects.size() > 0) {
            setBrightness(world, x, y, z, block);
         }

         renderer.func_147764_f(block, x - 1.0F + f5, y, z, innerSide);
         renderer.func_147798_e(block, x + 1.0F - f5, y, z, innerSide);
         renderer.func_147734_d(block, x, y, z - 1.0F + f5, innerSide);
         renderer.func_147761_c(block, x, y, z + 1.0F - f5, innerSide);
         renderer.func_147806_b(block, x, y - 1.0F + 0.25F, z, bottom);
         renderer.func_147768_a(block, x, y + 1.0F - 0.75F, z, bottom);
      } else if (metadata == 5 || metadata == 6) {
         setBrightness(world, x, y, z, block);
         block.func_149676_a(0.0F, 0.8125F, 0.0F, 1.0F, 1.0F, 1.0F);
         renderer.func_147775_a(block);
         renderer.func_147784_q(block, x, y, z);
         renderer.func_147764_f(block, x - 1.002F + W3, y, z, block.func_149733_h(0));
         renderer.func_147798_e(block, x + 1.002F - W3, y, z, block.func_149733_h(0));
         renderer.func_147734_d(block, x, y, z - 1.002F + W3, block.func_149733_h(0));
         renderer.func_147761_c(block, x, y, z + 1.002F - W3, block.func_149733_h(0));
         renderer.func_147764_f(block, x - 1.002F + W9, y, z, block.func_149733_h(0));
         renderer.func_147798_e(block, x + 1.002F - W9, y, z, block.func_149733_h(0));
         renderer.func_147734_d(block, x, y, z - 1.002F + W9, block.func_149733_h(0));
         renderer.func_147761_c(block, x, y, z + 1.002F - W9, block.func_149733_h(0));
         if (metadata == 6) {
            block.func_149676_a(W1, W14, W1, W15, W15, W15);
            renderer.func_147775_a(block);
            renderer.field_147840_d = ((BlockMetalDevice)block).icon[9];
            renderer.func_147784_q(block, x, y, z);
         }
      } else if (metadata == 7 || metadata == 8 || metadata == 13) {
         block.func_149676_a(W4, W2, W4, W12, W14, W12);
         renderer.func_147775_a(block);
         renderer.func_147784_q(block, x, y, z);
      } else if (metadata == 3 || metadata == 9) {
         block.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         renderer.func_147775_a(block);
         renderer.func_147784_q(block, x, y, z);
      } else if (metadata == 12) {
         block.func_149676_a(W3, W3, W3, W13, W13, W13);
         renderer.func_147775_a(block);
         renderer.func_147784_q(block, x, y, z);
         TileEntity te = world.func_147438_o(x, y, z);
         if (te != null && te instanceof TileBrainbox) {
            switch (1.$SwitchMap$net$minecraftforge$common$util$ForgeDirection[((TileBrainbox)te).facing.ordinal()]) {
               case 1:
                  block.func_149676_a(W6, W13, W6, W10, 1.0F, W10);
                  renderer.func_147775_a(block);
                  renderer.func_147784_q(block, x, y, z);
                  break;
               case 2:
                  block.func_149676_a(W6, 0.0F, W6, W10, W3, W10);
                  renderer.func_147775_a(block);
                  renderer.func_147784_q(block, x, y, z);
                  break;
               case 3:
                  block.func_149676_a(W13, W6, W6, 1.0F, W10, W10);
                  renderer.func_147775_a(block);
                  renderer.func_147784_q(block, x, y, z);
                  break;
               case 4:
                  block.func_149676_a(0.0F, W6, W6, W3, W10, W10);
                  renderer.func_147775_a(block);
                  renderer.func_147784_q(block, x, y, z);
                  break;
               case 5:
                  block.func_149676_a(W6, W6, W13, W10, W10, 1.0F);
                  renderer.func_147775_a(block);
                  renderer.func_147784_q(block, x, y, z);
                  break;
               case 6:
                  block.func_149676_a(W6, W6, 0.0F, W10, W10, W3);
                  renderer.func_147775_a(block);
                  renderer.func_147784_q(block, x, y, z);
            }
         }
      }

      renderer.func_147771_a();
      block.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      renderer.func_147775_a(block);
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return ConfigBlocks.blockMetalDeviceRI;
   }
}
