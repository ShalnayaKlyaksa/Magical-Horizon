package thaumcraft.common.tiles;

public class TileArcaneWorkbench extends TileMagicWorkbench {
   public boolean canUpdate() {
      return true;
   }

   public void func_145845_h() {
      super.func_145845_h();
   }

   public String func_145825_b() {
      return "container.arcaneworkbench";
   }
}
