package ru.magical_horizon.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.menu.AlchemyFurnaceMenu;

public final class AlchemyFurnaceScreen extends AbstractContainerScreen<AlchemyFurnaceMenu> {
    private static final ResourceLocation TEXTURE=MagicalHorizon.id("textures/gui/gui_alchemyfurnace.png");
    public AlchemyFurnaceScreen(AlchemyFurnaceMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=176;imageHeight=166;}
    @Override protected void renderBg(GuiGraphics graphics,float partial,int mouseX,int mouseY){
        RenderSystem.setShaderColor(1,1,1,1);graphics.blit(TEXTURE,leftPos,topPos,0,0,imageWidth,imageHeight,256,256);
        if(menu.burn()>0){int h=menu.burnMax()<=0?0:menu.burn()*13/menu.burnMax();graphics.blit(TEXTURE,leftPos+56,topPos+36+12-h,176,12-h,14,h+1,256,256);}
        int cook=menu.cookMax()<=0?0:menu.cook()*24/menu.cookMax();graphics.blit(TEXTURE,leftPos+79,topPos+34,176,14,Math.min(24,cook+1),17,256,256);
        int stored=Math.min(48,menu.stored()*48/50);graphics.blit(TEXTURE,leftPos+111,topPos+65-stored,200,48-stored,10,stored,256,256);
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partial){renderBackground(graphics);super.render(graphics,mouseX,mouseY,partial);renderTooltip(graphics,mouseX,mouseY);}
}
