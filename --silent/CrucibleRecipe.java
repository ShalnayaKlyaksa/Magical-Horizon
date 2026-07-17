package thaumcraft.api.crafting;

import java.util.ArrayList;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

public class CrucibleRecipe {
   private ItemStack recipeOutput;
   public Object catalyst;
   public AspectList aspects;
   public String key;
   public int hash;

   public CrucibleRecipe(String researchKey, ItemStack result, Object cat, AspectList tags) {
      this.recipeOutput = result;
      this.aspects = tags;
      this.key = researchKey;
      this.catalyst = cat;
      if (cat instanceof String) {
         this.catalyst = OreDictionary.getOres((String)cat);
      }

      String hc = researchKey + result.toString();

      for (Aspect tag : tags.getAspects()) {
         hc = hc + tag.getTag() + tags.getAmount(tag);
      }

      if (cat instanceof ItemStack) {
         hc = hc + ((ItemStack)cat).toString();
      } else if (cat instanceof ArrayList && ((ArrayList)this.catalyst).size() > 0) {
         for (ItemStack is : (ArrayList)this.catalyst) {
            hc = hc + is.toString();
         }
      }

      this.hash = hc.hashCode();
   }

   public boolean matches(AspectList itags, ItemStack cat) {
      if (this.catalyst instanceof ItemStack && !ThaumcraftApiHelper.itemMatches((ItemStack)this.catalyst, cat, false)) {
         return false;
      } else {
         if (this.catalyst instanceof ArrayList && ((ArrayList)this.catalyst).size() > 0) {
            ItemStack[] ores = ((ArrayList)this.catalyst).toArray(new ItemStack[0]);
            if (!ThaumcraftApiHelper.containsMatch(false, new ItemStack[]{cat}, ores)) {
               return false;
            }
         }

         if (itags == null) {
            return false;
         } else {
            for (Aspect tag : this.aspects.getAspects()) {
               if (itags.getAmount(tag) < this.aspects.getAmount(tag)) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   public boolean catalystMatches(ItemStack cat) {
      if (this.catalyst instanceof ItemStack && ThaumcraftApiHelper.itemMatches((ItemStack)this.catalyst, cat, false)) {
         return true;
      } else {
         if (this.catalyst instanceof ArrayList && ((ArrayList)this.catalyst).size() > 0) {
            ItemStack[] ores = ((ArrayList)this.catalyst).toArray(new ItemStack[0]);
            if (ThaumcraftApiHelper.containsMatch(false, new ItemStack[]{cat}, ores)) {
               return true;
            }
         }

         return false;
      }
   }

   public AspectList removeMatching(AspectList itags) {
      AspectList temptags = new AspectList();
      temptags.aspects.putAll(itags.aspects);

      for (Aspect tag : this.aspects.getAspects()) {
         temptags.remove(tag, this.aspects.getAmount(tag));
      }

      return temptags;
   }

   public ItemStack getRecipeOutput() {
      return this.recipeOutput;
   }
}
