package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import ru.magical_horizon.common.aspect.AspectRegistryManager;

final class EssentiaRenderHelper {
    private static final ResourceLocation TEX=ResourceLocation.fromNamespaceAndPath("minecraft","block/water_still");
    private EssentiaRenderHelper(){}
    static void cube(PoseStack pose,MultiBufferSource buffers,int light,ResourceLocation aspect,float min,float max,float y0,float y1,float alpha){
        int color=AspectRegistryManager.client().get(aspect).map(a->a.color()).orElse(0xFFFFFF);float r=((color>>16)&255)/255f,g=((color>>8)&255)/255f,b=(color&255)/255f;
        var sprite=Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(TEX);VertexConsumer v=buffers.getBuffer(RenderType.translucentMovingBlock());var m=pose.last().pose();var n=pose.last().normal();float u0=sprite.getU0(),u1=sprite.getU1(),v0=sprite.getV0(),v1=sprite.getV1();
        q(v,m,n,min,y1,min,u0,v0,r,g,b,alpha,light,0,1,0);q(v,m,n,max,y1,min,u1,v0,r,g,b,alpha,light,0,1,0);q(v,m,n,max,y1,max,u1,v1,r,g,b,alpha,light,0,1,0);q(v,m,n,min,y1,max,u0,v1,r,g,b,alpha,light,0,1,0);
        q(v,m,n,min,y0,max,u0,v1,r,g,b,alpha,light,0,0,1);q(v,m,n,max,y0,max,u1,v1,r,g,b,alpha,light,0,0,1);q(v,m,n,max,y1,max,u1,v0,r,g,b,alpha,light,0,0,1);q(v,m,n,min,y1,max,u0,v0,r,g,b,alpha,light,0,0,1);
        q(v,m,n,max,y0,min,u0,v1,r,g,b,alpha,light,0,0,-1);q(v,m,n,min,y0,min,u1,v1,r,g,b,alpha,light,0,0,-1);q(v,m,n,min,y1,min,u1,v0,r,g,b,alpha,light,0,0,-1);q(v,m,n,max,y1,min,u0,v0,r,g,b,alpha,light,0,0,-1);
        q(v,m,n,min,y0,min,u0,v1,r,g,b,alpha,light,-1,0,0);q(v,m,n,min,y0,max,u1,v1,r,g,b,alpha,light,-1,0,0);q(v,m,n,min,y1,max,u1,v0,r,g,b,alpha,light,-1,0,0);q(v,m,n,min,y1,min,u0,v0,r,g,b,alpha,light,-1,0,0);
        q(v,m,n,max,y0,max,u0,v1,r,g,b,alpha,light,1,0,0);q(v,m,n,max,y0,min,u1,v1,r,g,b,alpha,light,1,0,0);q(v,m,n,max,y1,min,u1,v0,r,g,b,alpha,light,1,0,0);q(v,m,n,max,y1,max,u0,v0,r,g,b,alpha,light,1,0,0);
    }
    private static void q(VertexConsumer v,org.joml.Matrix4f m,org.joml.Matrix3f n,float x,float y,float z,float u,float w,float r,float g,float b,float a,int light,float nx,float ny,float nz){v.vertex(m,x,y,z).color(r,g,b,a).uv(u,w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n,nx,ny,nz).endVertex();}
}
