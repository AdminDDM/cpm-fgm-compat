package qa.fgmcpm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.CameraType;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.resources.Identifier;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.client.renderer.entity.state.*;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.model.Model;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wildfire.client.render.*;
import com.wildfire.common.entities.players.PlayerConfigHolder;
import com.wildfire.api.Gender;
import rolano.fgmcpm.client.TextureSize;
import rolano.fgmcpm.client.PixelBreast;
import java.lang.reflect.*;
import java.util.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class RenderQa {
    record Sample(float x,float y,float z,float u,float v,int color,int overlay,int light,float nx,float ny,float nz) {}
    public static void run(Minecraft mc) throws Exception {
        var player=mc.player;
        var state=(AvatarRenderState)mc.getEntityRenderDispatcher().extractEntity(player,0);
        state.showJacket=true;
        var renderer=(LivingEntityRenderer<?,?,?>)mc.getEntityRenderDispatcher().getRenderer(state);
        Field layers=LivingEntityRenderer.class.getDeclaredField("layers");
        layers.setAccessible(true);
        var layer=(GenderLayer<?,?>)((List<?>)layers.get(renderer)).stream().filter(GenderLayer.class::isInstance).findFirst().orElseThrow(()->new AssertionError("FGM render layer missing"));
        var holder=new PlayerConfigHolder(player.getUUID());
        holder.gender().update(Gender.FEMALE);
        var cfg=new GenderRenderState(holder,player,state,0);
        Method resize=GenderLayer.class.getDeclaredMethod("resizeBox",GenderRenderState.class,float.class);
        resize.setAccessible(true);
        resize.invoke(layer,cfg,0.5f);
        Method render=GenderLayer.class.getDeclaredMethod("renderBreast",HumanoidRenderState.class,GenderRenderState.class,PoseStack.class,SubmitNodeCollector.class,int.class,int.class,BreastSide.class);
        render.setAccessible(true);
        var base=capture(mc,state,cfg,layer,render,64,64,true,"base");
        assertThat(base.size()>0,"FGM actual model emits vertices");
        for (int[] dim:new int[][]{{128,128},{128,256},{256,128},{64,128},{128,64},{64,64}}) {
            var samples=capture(mc,state,cfg,layer,render,dim[0],dim[1],true,"same");
            compare(base,samples,64f/dim[0],64f/dim[1]);
            System.out.printf("FGMCPM-QA: UV_PIXELS_PASS %dx%d vertices=%d%n",dim[0],dim[1],samples.size());
        }
        var nonCpm=capture(mc,state,cfg,layer,render,128,256,false,"other");
        compare(base,nonCpm,1,1);
        System.out.printf("FGMCPM-QA: NON_CPM_UNCHANGED vertices=%d%n",nonCpm.size());
        state.showJacket=false;
        var noJacket=new GenderRenderState(holder,player,state,0);
        var noJacketBase=capture(mc,state,noJacket,layer,render,64,64,true,"nobase");
        var noJacket128=capture(mc,state,noJacket,layer,render,128,256,true,"no128");
        assertThat(noJacketBase.size()<base.size(),"jacket path rendered only when enabled");
        compare(noJacketBase,noJacket128,0.5f,0.25f);
        System.out.printf("FGMCPM-QA: NO_JACKET_PASS vertices=%d%n",noJacket128.size());
    }
    static List<Sample> capture(Minecraft mc, AvatarRenderState state, GenderRenderState cfg, GenderLayer<?,?> layer, Method render,int w,int h,boolean cpm,String path) throws Exception {
        Identifier id=Identifier.fromNamespaceAndPath(cpm?"cpm":"qa", "fgm_qa_"+path);
        TextureManager manager=mc.getTextureManager();
        try(NativeImage img=new NativeImage(w,h,true)) {
            img.fillRect(0,0,w,h,0xff6699cc);
            manager.registerProvider(id,new ExternalTextureProvider(TextureResources.from2dImage(()->"fgm qa synthetic texture",img)));
        }
        long d=TextureSize.of(id);
        assertThat((int)(d>>>32)==w && (int)d==h,"texture handle dimensions "+w+"x"+h+" got "+(int)(d>>>32)+"x"+(int)d);
        state.skin=PlayerSkin.insecure(new ClientAsset.ResourceTexture(id,id),null,null,PlayerModelType.WIDE);
        var samples=new ArrayList<Sample>();
        VertexConsumer consumer=new Capture(samples);
        InvocationHandler fn=(obj, method, args)->{
            if(method.getName().equals("order"))return obj;
            if(method.getName().equals("submitModel") && args.length==9){
                assertThat(args[0] instanceof PixelBreast,"actual BreastModel mixin applied");
                ((Model<?>)args[0]).renderToBuffer((PoseStack)args[2],consumer,(Integer)args[4],(Integer)args[5],(Integer)args[6]);
            }
            return null;
        };
        var collector=(SubmitNodeCollector)Proxy.newProxyInstance(RenderQa.class.getClassLoader(),new Class[]{SubmitNodeCollector.class},fn);
        for(BreastSide side:BreastSide.values())render.invoke(layer,state,cfg,new PoseStack(),collector,15728880,0,side);
        manager.release(id);
        return samples;
    }
    static void compare(List<Sample> base,List<Sample> target,float su,float sv){
        assertThat(base.size()==target.size(),"same vertex count");
        for(int i=0;i<base.size();i++){
            var a=base.get(i);var b=target.get(i);
            assertThat(Math.abs(a.u*su-b.u)<0.00001f && Math.abs(a.v*sv-b.v)<0.00001f,"UV at vertex "+i);
            assertThat(a.x==b.x && a.y==b.y && a.z==b.z && a.nx==b.nx && a.ny==b.ny && a.nz==b.nz && a.color==b.color && a.overlay==b.overlay && a.light==b.light,"geometry/light preserved "+i);
        }
    }
    static void assertThat(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    static final class Capture implements VertexConsumer{
       final List<Sample> samples;
       Capture(List<Sample> samples){this.samples=samples;}
       @Override public void addVertex(float x,float y,float z,int color,float u,float v,int overlay,int light,float nx,float ny,float nz){samples.add(new Sample(x,y,z,u,v,color,overlay,light,nx,ny,nz));}
       public VertexConsumer addVertex(float x,float y,float z){return this;}
       public VertexConsumer setColor(int r,int g,int b,int a){return this;}
       public VertexConsumer setColor(int color){return this;}
       public VertexConsumer setUv(float u,float v){return this;}
       public VertexConsumer setUv1(int u,int v){return this;}
       public VertexConsumer setUv2(int u,int v){return this;}
       public VertexConsumer setUv3(float u,float v){return this;}
       public VertexConsumer setNormal(float x,float y,float z){return this;}
       public VertexConsumer setLineWidth(float width){return this;}
    }
}
